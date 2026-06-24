package com.mlops.model;

/**
 * Represents a single evaluation metric event recorded for a model.
 * Used to track performance over time and detect concept drift.
 */
public class EvaluationMetric {

    private String id;            // Unique metric event ID (UUID)
    private long timestamp;       // Epoch time (ms) when metric was captured
    private double accuracyScore; // The accuracy/F1 score recorded during the evaluation run

    public EvaluationMetric() {}

    public EvaluationMetric(String id, long timestamp, double accuracyScore) {
        this.id = id;
        this.timestamp = timestamp;
        this.accuracyScore = accuracyScore;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }

    public double getAccuracyScore() { return accuracyScore; }
    public void setAccuracyScore(double accuracyScore) { this.accuracyScore = accuracyScore; }
}
