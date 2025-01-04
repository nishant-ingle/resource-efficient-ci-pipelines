package com.nishant.testrscci.models;

public class APIResponse {
    private final String commitNumber;
    private final Double measurement;

    public String getCommitNumber() {
        return commitNumber;
    }

    public Double getMeasurement() {
        return measurement;
    }

    public APIResponse(String commitNumber, Double measurement) {
        this.commitNumber = commitNumber;
        this.measurement = measurement;
    }
}
