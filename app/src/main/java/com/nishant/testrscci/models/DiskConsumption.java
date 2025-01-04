package com.nishant.testrscci.models;

import lombok.Getter;

public class DiskConsumption {

    private double fileSizeInMB;

    @Getter
    private long startTime;

    private long endTime;

    @Getter
    private double writeSpeed;

    public void startTimer() {
        startTime = System.nanoTime();
    }

    public void endTimer() {
        endTime = System.nanoTime();
    }

    public void setFileSize(double fileSizeInMB) {
        this.fileSizeInMB = fileSizeInMB;
    }

    @Override
    public String toString() {
        double timeElapsedInSeconds = (endTime - startTime) / 1_000_000_000;
        writeSpeed = fileSizeInMB / timeElapsedInSeconds;
        System.out.println("Time elapsed: %s s.".formatted(timeElapsedInSeconds));

        return "Write speed: %sMB/s.".formatted(writeSpeed);
    }
}
