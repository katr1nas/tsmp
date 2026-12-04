# TMPS Labs: Design Patterns on a Pairs-Trading Backtester

**Student:** Barladean Serghei, FAF-241 (UTM), Software Engineering
**Course:** TMPS (Design Patterns)
**Base project:** [adaptive-hedge-ratio](https://github.com/katr1nas/adaptive-hedge-ratio): a pairs-trading backtester that compares hedge-ratio estimators (static OLS, Kalman filter, rolling OLS).

| Lab | Topic | Patterns | Language |
|---|---|---|---|
| Lab0 | SOLID | SRP, OCP, DIP | Python |
| Lab1 | Creational | Factory Method, Builder, Singleton | Python |
| Lab2 | Structural | Adapter, Decorator, Facade | Python |
| Lab3 | Behavioral | Command, Observer, State (+ Strategy in the base design) | Java 21 |

---

## Lab2: Structural Patterns (Python)

Diagrams are in [`Lab2/diagrams`](Lab2/diagrams). Green boxes are classes added in Lab2.

### Adapter
A third-party RLS model and a third-party price feed have incompatible interfaces. `ThirdPartyEstimatorAdapter` and `ThirdPartyFeedAdapter` wrap them (composition) and expose the project's own `HedgeEstimator` and `DataSource` contracts. The backtester does not know the code is foreign.

![Adapter](Lab2/diagrams/uml_adapter.png)

### Decorator
`LoggingEstimator` and `WarmupEstimator` wrap any `HedgeEstimator` and add behavior (periodic logging, a warm-up period without trades). `CooldownStrategy` wraps any `SignalStrategy` and blocks new entries for N steps after a position is closed. Decorators can be stacked.

![Decorator, estimators](Lab2/diagrams/uml_decorator_estimator.png)

![Decorator, strategies](Lab2/diagrams/uml_decorator_strategy.png)

### Facade
`HedgeLabFacade` gives `main.py` a few simple calls (`run_pair`, `compare`, `compare_baselines`, `compare_extended`, `wins`) and hides the Director, Builder, factories, registry and configuration.

![Facade](Lab2/diagrams/uml_facade.png)

Example result (mean Sharpe, synthetic data): Kalman 0.20, Kalman + Warmup 0.14, Kalman + Warmup + Cooldown 0.09. Wrapping the estimator in decorators reduces the number of trades (17.4, 15.8, 13.0) and, on this data, the Sharpe ratio.

Run: `python main.py all` (arguments: `adapter`, `decorator`, `facade`, `all`).

---

## Lab3: Behavioral Patterns (Java)

Full report: [`Lab3/README.md`](Lab3/README.md). Diagrams are in [`Lab3/diagrams`](Lab3/diagrams).

### Command
Experiment actions (set a parameter, choose an estimator, run, clear results) are objects with `execute()` and `undo()`. `CommandExecutor` (Invoker) keeps a queue and a history, `ExperimentSession` is the Receiver, `MacroCommand` groups commands atomically.

![Command](Lab3/diagrams/uml_command.png)

### Observer
`ExperimentSession` notifies `RunListener` subscribers when a run finishes. `ConsoleRunListener` prints the result, `BestRunTracker` keeps the best Sharpe.

![Observer](Lab3/diagrams/uml_observer.png)

### State
The position of the strategy is a state object: `FlatState`, `LongState`, `ShortState`. Each state decides its own transition from the z-score, replacing an `if` chain in `Backtester`.

![State](Lab3/diagrams/uml_state.png)

Run (JDK 21, no dependencies):
```bash
cd Lab3
mkdir out
javac -d out $(find src -name '*.java')
java -cp out org.example.lab3.Main
```

---

## Repository layout
```
Lab2/            Python code (Adapter, Decorator, Facade) and diagrams/
Lab3/            Java code (Command, Observer, State), README.md and diagrams/
README.md
```
