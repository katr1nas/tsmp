# Laboratory Work №3: Behavioral Design Patterns (Command, Observer, State)

**Student:** Barladean Serghei, FAF-241 (UTM)
**Course:** TMPS, Java 21
**Base project:** [adaptive-hedge-ratio](https://github.com/katr1nas/adaptive-hedge-ratio), a pairs-trading backtester that compares hedge-ratio estimators (static OLS, Kalman filter, rolling OLS).

## Objectives
- Study behavioral design patterns.
- Implement behavioral patterns in the project: **Command**, **Observer**, **State** (Strategy is also present in the base design).
- Show how the pattern decouples the object that requests an action from the object that performs it.

## Introduction
Behavioral patterns describe how objects communicate and distribute responsibility. **Command** turns a request into an object. Because the request is an object, it can be put in a queue, kept in a history, undone, or combined with other requests.

In the research project this fits naturally: running experiments means "change a parameter, run a backtest, compare". With Command these steps become objects, so an experiment sweep can be queued, a wrong step undone, and a group of steps executed as one.

## Project Structure
```
src/main/java/org/example/lab3/
├── Main.java
├── command/
│   ├── Command.java               (interface: description, execute, undo)
│   ├── SetParameterCommand.java
│   ├── SetEstimatorCommand.java
│   ├── RunExperimentCommand.java
│   ├── ClearResultsCommand.java
│   └── MacroCommand.java
├── controller/
│   └── CommandExecutor.java       (Invoker: queue + history)
├── observer/
│   ├── RunListener.java           (Observer interface)
│   ├── ConsoleRunListener.java
│   └── BestRunTracker.java
└── domain/
    ├── ExperimentSession.java     (Receiver)
    ├── HedgeEstimator.java, StaticHedge.java, KalmanHedge.java, RollingHedge.java, Ols.java
    ├── state/  PositionState.java, FlatState.java, LongState.java, ShortState.java
    ├── Backtester.java, BacktestResult.java, RunRecord.java, Observation.java
    └── SyntheticPairSource.java
```

## UML Diagrams
### Command
![Command](diagrams/uml_command.png)

### Observer
![Observer](diagrams/uml_observer.png)

### State
![State](diagrams/uml_state.png)

## Implementation & Explanation

### Roles of the pattern
| Role | Class | Responsibility |
|---|---|---|
| Command | `Command` | contract: `description()`, `execute()`, `undo()` |
| Concrete commands | `SetParameterCommand`, `SetEstimatorCommand`, `RunExperimentCommand`, `ClearResultsCommand`, `MacroCommand` | each one wraps one request and knows how to reverse it |
| Receiver | `ExperimentSession` | does the real work: stores parameters, runs the backtest, stores results |
| Invoker | `CommandExecutor` | queues commands, executes them, keeps history, undoes the last one |
| Client | `Main` | creates commands and hands them to the executor |

The Receiver is a role, not a separate pattern. The commands contain no trading logic; they only call the session.

### Command interface
```java
public interface Command {
    String description();
    void execute();
    void undo();
}
```

### Concrete command with undo
`SetParameterCommand` remembers the old value, but only after the change succeeded. If validation throws, nothing was changed and nothing is remembered.
```java
public void execute() {
    Double old = session.getParameter(key);
    session.setParameter(key, value);   // may throw
    previous = old;
}
public void undo() { session.unsetParameter(key, previous); }
```
`RunExperimentCommand` undoes itself by removing its own `RunRecord`. `ClearResultsCommand` takes a snapshot of the results before clearing and restores it on undo.

### MacroCommand (atomic group)
It executes its steps in order. If one throws, the steps already done are undone in reverse order and the exception is rethrown, so a macro is all-or-nothing.
```java
catch (RuntimeException e) {
    for (int i = done.size() - 1; i >= 0; i--) done.get(i).undo();
    throw e;
}
```

### CommandExecutor (Invoker)
```java
public void addCommand(Command c) { queue.addLast(c); }
public boolean execute() { ... c.execute(); history.push(c); ... }
public boolean undoLast() { ... c.undo(); ... }
```
A command that throws is not added to the history, so `undoLast()` never reverts something that did not happen.

### Why Command here
- **Queueing:** the whole parameter sweep is prepared first (`pending() == 6`) and run later with `executeAll()`.
- **Undo:** a parameter or a run can be reverted without the caller knowing how.
- **Open/Closed:** a new action (for example "export results") is a new class; `CommandExecutor` does not change.
- **Decoupling:** `Main` and the executor never call the backtester directly.

## Pattern 2: Observer
**Problem:** other parts of the program must react when an experiment finishes (print it, track the best one) without `ExperimentSession` knowing about them.

**Solution:** `ExperimentSession` (the subject) keeps a list of `RunListener` and notifies each one at the end of `run()`.
```java
public interface RunListener { void onRunFinished(RunRecord record); }

runs.add(rec);
for (RunListener l : listeners) l.onRunFinished(rec);
```
- `ConsoleRunListener` prints a line for every finished run.
- `BestRunTracker` keeps the run with the highest Sharpe.
- A new listener (for example, writing to a file) is a new class; the session does not change.

Note: undoing a run removes it from the results but does not notify listeners, so `BestRunTracker` keeps the best value it has seen.

## Pattern 3: State
**Problem:** the position logic (flat, long, short) was an `if` chain with an `int pos` inside `Backtester`.

**Solution:** each position is a class that knows its own transitions.
```java
public interface PositionState {
    int position();
    PositionState next(double z, double entryZ, double exitZ, double stopZ);
}
```
| State | Rule |
|---|---|
| `FlatState` | `z > entry` goes to `ShortState`; `z < -entry` goes to `LongState`; otherwise stays |
| `LongState` / `ShortState` | `abs(z) < exit` (take profit) or `abs(z) > stop` (stop loss) goes to `FlatState`; otherwise stays |

`Backtester` only asks `state.next(...)` and compares the new position with the old one to count trades and costs. The states are stateless, so each one is a singleton constant. After this refactoring the results are identical to the `if`-based version.

## Strategy (present in the base design)
`HedgeEstimator` is the common interface for `StaticHedge`, `KalmanHedge` and `RollingHedge`. `Backtester` works with any of them, and `ExperimentSession` picks one by name. This is the Strategy pattern, but it is not the focus of this lab.

## Usage
Requires JDK 21. No external dependencies.
```bash
mkdir out
javac -d out $(find src -name '*.java')
java -cp out org.example.lab3.Main
```

## Results
Output of the program (synthetic pair, seed 7):
```
=== 1. Queue: sweep entry_z with the Kalman estimator ===
pending: 6
     [observer] finished 'entry 2.0': Sharpe 0.97, trades 26
     [observer] finished 'entry 1.5': Sharpe 1.05, trades 43
     [observer] finished 'entry 2.5': Sharpe 0.46, trades 10
label            estimator        Sharpe  trades       PnL
entry 2.0        Kalman             0.97      26    0.3030
entry 1.5        Kalman             1.05      43    0.4040
entry 2.5        Kalman             0.46      10    0.0891

=== 2. Undo the last two commands (run + parameter) ===
entry_z is back to 1.5

=== 3. MacroCommand: change estimator and run as ONE step ===
rolling bench    Rolling OLS(60)     1.78      33    0.6784

=== 4. Failing macro is rolled back atomically ===
  error: entry_z must be >= 0, got -1.0
estimator after rollback: rolling (expected rolling)
history size: 5, runs unchanged: true

Best run seen by observer: rolling bench (Sharpe 1.78)

=== 5. ClearResultsCommand + undo ===
runs after clear: 0
runs after undo:  3
```
The Sharpe values come from a single synthetic pair, so differences between settings are illustrative, not a statistical result. The point of the lab is the pattern mechanics: queue, undo, atomic macro, error rollback.

## Conclusion
Command, Observer and State solve three different problems: Command separates "what to do" from "who does it and when". In this project the experiment workflow became a set of small objects that can be queued, reversed and grouped. The main design points are: undo state is saved only after a successful execute, failed commands never enter the history, and macros roll back atomically. Adding new actions does not require changing the invoker. Observer lets new reactions to a finished run be added without touching the session, and State replaces the position `if` chain with classes that own their transitions.
