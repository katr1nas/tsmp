package org.example.lab3.observer;

import org.example.lab3.domain.RunRecord;

public class BestRunTracker implements RunListener {
    private RunRecord best;

    @Override
    public void onRunFinished(RunRecord r) {
        if (best == null || r.result().sharpe() > best.result().sharpe()) best = r;
    }

    public RunRecord best() { return best; }
}
