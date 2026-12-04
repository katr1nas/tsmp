package org.example.lab3.domain;

/** One finished experiment stored by the session. */
public record RunRecord(String label, String estimator, double entryZ, BacktestResult result) {}
