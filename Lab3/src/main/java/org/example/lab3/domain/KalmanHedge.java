package org.example.lab3.domain;

/** Kalman filter with state [alpha, beta] as a random walk; the innovation is the spread. */
public class KalmanHedge implements HedgeEstimator {
    private final double processNoise;
    private final double obsNoise;
    private final double[] x = new double[2];
    private final double[][] p = {{1, 0}, {0, 1}};

    public KalmanHedge(double processNoise, double obsNoise) {
        this.processNoise = processNoise;
        this.obsNoise = obsNoise;
    }

    public KalmanHedge() { this(1e-6, 5e-4); }

    @Override
    public void fit(double[] a, double[] b) {
        double[] ab = Ols.fit(a, b, 0, a.length);
        x[0] = ab[0];
        x[1] = ab[1];
        p[0][0] = 1e-2; p[0][1] = 0; p[1][0] = 0; p[1][1] = 1e-2;
    }

    @Override
    public Observation update(double a, double b) {
        p[0][0] += processNoise;
        p[1][1] += processNoise;
        double[] h = {1.0, b};
        double e = a - (x[0] + x[1] * b);
        double ph0 = p[0][0] * h[0] + p[0][1] * h[1];
        double ph1 = p[1][0] * h[0] + p[1][1] * h[1];
        double s = h[0] * ph0 + h[1] * ph1 + obsNoise;
        double k0 = ph0 / s, k1 = ph1 / s;
        x[0] += k0 * e;
        x[1] += k1 * e;
        double n00 = p[0][0] - k0 * ph0, n01 = p[0][1] - k0 * ph1;
        double n10 = p[1][0] - k1 * ph0, n11 = p[1][1] - k1 * ph1;
        p[0][0] = n00; p[0][1] = n01; p[1][0] = n10; p[1][1] = n11;
        return new Observation(e, Math.sqrt(s), x[1]);
    }

    @Override
    public String name() { return "Kalman"; }
}
