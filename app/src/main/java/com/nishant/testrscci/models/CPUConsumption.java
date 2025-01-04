package com.nishant.testrscci.models;

import java.util.concurrent.TimeUnit;

public class CPUConsumption {

    private long startTime;

    private long endTime;

    private double elapsedTimeInMillis;

    public void startTimer() {
        startTime = System.nanoTime();
    }

    public void endTimer() {
        endTime = System.nanoTime();
    }

    public double getElapsedTimeInMillis() {
        elapsedTimeInMillis = TimeUnit.MILLISECONDS.convert((endTime - startTime), TimeUnit.NANOSECONDS);
        return elapsedTimeInMillis;
    }

    @Override
    public String toString() {
        return "Elapsed time: %s ms.".formatted(elapsedTimeInMillis);
    }
}
