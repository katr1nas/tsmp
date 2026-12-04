package org.example.lab3.domain;

import org.example.lab3.observer.RunListener;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * RECEIVER of the Command pattern: it knows how to actually do the work
 * (change a parameter, run a backtest, drop results). Commands only call it.
 */
public class ExperimentSession {
    public static final String ENTRY_Z = "entry_z", EXIT_Z = "exit_z", STOP_Z = "stop_z", COST = "cost";
    private final Map<String, Double> params = new LinkedHashMap<>();
    private final List<RunRecord> runs = new ArrayList<>();
    private final SyntheticPairSource.Pair pair;
    private final List<RunListener> listeners = new ArrayList<>();
    private String estimator = "kalman";

    public ExperimentSession(long seed) {
        params.put(ENTRY_Z, 2.0);
        params.put(EXIT_Z, 0.5);
        params.put(STOP_Z, 4.0);
        params.put(COST, 0.0005);
        pair = new SyntheticPairSource().generate(seed, 1500);
    }

    public void addListener(RunListener l) { listeners.add(l); }

    public Double getParameter(String key) { return params.get(key); }

    public void setParameter(String key, double value) {
        if (!params.containsKey(key)) throw new IllegalArgumentException("Unknown parameter: " + key);
        if (value < 0) throw new IllegalArgumentException(key + " must be >= 0, got " + value);
        params.put(key, value);
    }

    public void unsetParameter(String key, Double previous) { params.put(key, previous); }

    public String getEstimator() { return estimator; }

    public void setEstimator(String name) {
        if (!List.of("static", "kalman", "rolling").contains(name))
            throw new IllegalArgumentException("Unknown estimator: " + name);
        this.estimator = name;
    }

    public RunRecord run(String label) {
        HedgeEstimator est = switch (estimator) {
            case "static" -> new StaticHedge();
            case "rolling" -> new RollingHedge(60);
            default -> new KalmanHedge();
        };
        Backtester bt = new Backtester(params.get(ENTRY_Z), params.get(EXIT_Z), params.get(STOP_Z), params.get(COST));
        RunRecord rec = new RunRecord(label, est.name(), params.get(ENTRY_Z), bt.run(est, pair));
        runs.add(rec);
        for (RunListener l : listeners) l.onRunFinished(rec);
        return rec;
    }

    public void removeRun(RunRecord r) { runs.remove(r); }

    public List<RunRecord> snapshotRuns() { return new ArrayList<>(runs); }

    public void clearRuns() { runs.clear(); }

    public void restoreRuns(List<RunRecord> saved) { runs.clear(); runs.addAll(saved); }

    public List<RunRecord> getRuns() { return List.copyOf(runs); }
}
