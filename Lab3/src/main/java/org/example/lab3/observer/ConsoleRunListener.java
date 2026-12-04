package org.example.lab3.observer;

import org.example.lab3.domain.RunRecord;

public class ConsoleRunListener implements RunListener {
    @Override
    public void onRunFinished(RunRecord r) {
        System.out.printf("     [observer] finished '%s': Sharpe %.2f, trades %d%n",
                r.label(), r.result().sharpe(), r.result().trades());
    }
}
