package org.example.lab3.domain;

/** Small helper: ordinary least squares a = alpha + beta*b on a[from, to). Returns {alpha, beta, residualStd}. */
final class Ols {
    private Ols() {}

    static double[] fit(double[] a, double[] b, int from, int to) {
        int n = to - from;
        double ma = 0, mb = 0;
        for (int i = from; i < to; i++) { ma += a[i]; mb += b[i]; }
        ma /= n; mb /= n;
        double cov = 0, var = 0;
        for (int i = from; i < to; i++) {
            cov += (a[i] - ma) * (b[i] - mb);
            var += (b[i] - mb) * (b[i] - mb);
        }
        double beta = var == 0 ? 0 : cov / var;
        double alpha = ma - beta * mb;
        double ss = 0;
        for (int i = from; i < to; i++) {
            double r = a[i] - alpha - beta * b[i];
            ss += r * r;
        }
        return new double[]{alpha, beta, Math.sqrt(ss / n)};
    }
}
