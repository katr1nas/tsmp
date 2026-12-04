package org.example.lab3.domain;

import java.util.ArrayList;
import java.util.List;

/** Rolling-window OLS: beta is re-estimated on the last {@code window} observations. */
public class RollingHedge implements HedgeEstimator {
    private final int window;
    private final List<double[]> buf = new ArrayList<>();

    public RollingHedge(int window) { this.window = window; }

    @Override
    public void fit(double[] a, double[] b) {
        buf.clear();
        for (int i = Math.max(0, a.length - window); i < a.length; i++) buf.add(new double[]{a[i], b[i]});
    }

    @Override
    public Observation update(double a, double b) {
        int n = buf.size();
        double[] aa = new double[n], bb = new double[n];
        for (int i = 0; i < n; i++) { aa[i] = buf.get(i)[0]; bb[i] = buf.get(i)[1]; }
        double[] ab = Ols.fit(aa, bb, 0, n);
        double spread = a - ab[0] - ab[1] * b;
        buf.add(new double[]{a, b});
        if (buf.size() > window) buf.remove(0);
        return new Observation(spread, Math.max(ab[2], 1e-9), ab[1]);
    }

    @Override
    public String name() { return "Rolling OLS(" + window + ")"; }
}
