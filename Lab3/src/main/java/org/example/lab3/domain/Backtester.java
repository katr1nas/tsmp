package org.example.lab3.domain;

import org.example.lab3.domain.state.FlatState;
import org.example.lab3.domain.state.PositionState;

/** Z-score mean-reversion backtest: fit on first 60 %, trade the remaining 40 %. */
public class Backtester {
    private final double entryZ, exitZ, stopZ, cost;

    public Backtester(double entryZ, double exitZ, double stopZ, double cost) {
        this.entryZ = entryZ; this.exitZ = exitZ; this.stopZ = stopZ; this.cost = cost;
    }

    public BacktestResult run(HedgeEstimator est, SyntheticPairSource.Pair pair) {
        int n = pair.a().length, split = (int) (n * 0.6);
        double[] ta = java.util.Arrays.copyOfRange(pair.a(), 0, split);
        double[] tb = java.util.Arrays.copyOfRange(pair.b(), 0, split);
        est.fit(ta, tb);

        PositionState state = FlatState.INSTANCE;
        int trades = 0;
        double prevBeta = Double.NaN, total = 0, sum = 0, sumSq = 0;
        int steps = 0;
        for (int i = split; i < n; i++) {
            Observation o = est.update(pair.a()[i], pair.b()[i]);
            double pnl = 0;
            if (state.position() != 0 && i > split) {
                pnl = state.position() * ((pair.a()[i] - pair.a()[i - 1]) - prevBeta * (pair.b()[i] - pair.b()[i - 1]));
            }
            double z = o.spread() / o.scale();
            PositionState nextState = state.next(z, entryZ, exitZ, stopZ);
            int target = nextState.position(), pos = state.position();
            if (target != pos) {
                pnl -= cost * Math.abs(target - pos);
                if (target != 0) trades++;
                state = nextState;
            }
            prevBeta = o.beta();
            total += pnl; sum += pnl; sumSq += pnl * pnl; steps++;
        }
        double mean = sum / steps, var = sumSq / steps - mean * mean;
        double sharpe = var > 1e-18 ? mean / Math.sqrt(var) * Math.sqrt(252) : 0.0;
        return new BacktestResult(sharpe, trades, total);
    }
}
