package org.example.lab3.domain;

/** Common contract of all hedge-ratio estimators (static OLS, Kalman, rolling OLS). */
public interface HedgeEstimator {
    void fit(double[] a, double[] b);

    Observation update(double a, double b);

    String name();
}
