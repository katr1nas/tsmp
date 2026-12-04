package org.example.lab3.domain;

/** Result of one estimator step: spread, its scale (std) and the current hedge ratio. */
public record Observation(double spread, double scale, double beta) {}
