package org.example.lab3.domain;

/** Baseline: one OLS regression on the training window, beta never changes. */
public class StaticHedge implements HedgeEstimator {
    private double alpha, beta, sigma = 1e-9;

    @Override
    public void fit(double[] a, double[] b) {
        double[] ab = Ols.fit(a, b, 0, a.length);
        alpha = ab[0];
        beta = ab[1];
        sigma = Math.max(ab[2], 1e-9);
    }

    @Override
    public Observation update(double a, double b) {
        return new Observation(a - alpha - beta * b, sigma, beta);
    }

    @Override
    public String name() { return "Static OLS"; }
}
