package org.example.lab3;

import org.example.lab3.command.*;
import org.example.lab3.controller.CommandExecutor;
import org.example.lab3.domain.ExperimentSession;
import org.example.lab3.domain.RunRecord;
import org.example.lab3.observer.BestRunTracker;
import org.example.lab3.observer.ConsoleRunListener;

import java.util.List;

public class Main {
    public static void main(String[] args) {
        ExperimentSession session = new ExperimentSession(7);
        CommandExecutor ex = new CommandExecutor();
        BestRunTracker tracker = new BestRunTracker();
        session.addListener(new ConsoleRunListener());
        session.addListener(tracker);

        System.out.println("=== 1. Queue: sweep entry_z with the Kalman estimator ===");
        for (double z : new double[]{2.0, 1.5, 2.5}) {
            ex.addCommand(new SetParameterCommand(session, "entry_z", z));
            ex.addCommand(new RunExperimentCommand(session, "entry " + z));
        }
        System.out.println("pending: " + ex.pending());
        ex.executeAll();
        print(session);

        System.out.println("\n=== 2. Undo the last two commands (run + parameter) ===");
        ex.undoLast();
        ex.undoLast();
        print(session);
        System.out.println("entry_z is back to " + session.getParameter("entry_z"));

        System.out.println("\n=== 3. MacroCommand: change estimator and run as ONE step ===");
        ex.addCommand(new MacroCommand("rolling benchmark", List.of(
                new SetEstimatorCommand(session, "rolling"),
                new RunExperimentCommand(session, "rolling bench"))));
        ex.executeAll();
        print(session);

        System.out.println("\n=== 4. Failing macro is rolled back atomically ===");
        int before = session.getRuns().size();
        ex.addCommand(new MacroCommand("bad macro", List.of(
                new SetEstimatorCommand(session, "static"),
                new SetParameterCommand(session, "entry_z", -1.0))));
        try {
            ex.executeAll();
        } catch (IllegalArgumentException e) {
            System.out.println("  error: " + e.getMessage());
        }
        System.out.println("estimator after rollback: " + session.getEstimator() + " (expected rolling)");
        System.out.println("history size: " + ex.historySize() + ", runs unchanged: " + (before == session.getRuns().size()));

        System.out.println("\nBest run seen by observer: " + tracker.best().label()
                + " (Sharpe " + String.format("%.2f", tracker.best().result().sharpe()) + ")");

        System.out.println("\n=== 5. ClearResultsCommand + undo ===");
        ex.addCommand(new ClearResultsCommand(session));
        ex.executeAll();
        System.out.println("runs after clear: " + session.getRuns().size());
        ex.undoLast();
        System.out.println("runs after undo:  " + session.getRuns().size());
    }

    private static void print(ExperimentSession s) {
        System.out.printf("%-16s %-14s %8s %7s %9s%n", "label", "estimator", "Sharpe", "trades", "PnL");
        for (RunRecord r : s.getRuns())
            System.out.printf("%-16s %-14s %8.2f %7d %9.4f%n", r.label(), r.estimator(),
                    r.result().sharpe(), r.result().trades(), r.result().totalPnl());
    }
}
