package org.example.lab3.domain;

import java.util.Random;

/** Synthetic log-price pair with a slowly drifting hedge ratio and mean-reverting (AR1) noise. */
public class SyntheticPairSource {
    public record Pair(double[] a, double[] b) {}

    public Pair generate(long seed, int n) {
        Random r = new Random(seed);
        double[] a = new double[n], b = new double[n];
        double lb = 4.0, beta = 1.0, eps = 0;
        for (int i = 0; i < n; i++) {
            lb += 0.01 * r.nextGaussian();
            beta += 0.002 * r.nextGaussian();
            eps = 0.9 * eps + 0.01 * r.nextGaussian();
            b[i] = lb;
            a[i] = 0.5 + beta * lb + eps;
        }
        return new Pair(a, b);
    }
}
