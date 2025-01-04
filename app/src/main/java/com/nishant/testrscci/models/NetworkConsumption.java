package com.nishant.testrscci.models;

import java.util.concurrent.TimeUnit;

public class NetworkConsumption {

    private double fileSizeInMB;

    private long startTime;

    private long endTime;

    private double downloadSpeed;

    public void startTimer() {
        startTime = System.nanoTime();
    }

    public void endTimer() {
        endTime = System.nanoTime();
    }

    public void setFileSize(double fileSizeInMB) {
        this.fileSizeInMB = fileSizeInMB;
    }

    public double getDownloadSpeed() {
        return downloadSpeed;
    }

    @Override
    public String toString() {
        double elapsedTimeInMillis = TimeUnit.MILLISECONDS.convert((endTime - startTime), TimeUnit.NANOSECONDS);
        downloadSpeed = (fileSizeInMB * 1_000) / elapsedTimeInMillis;
        return "Download speed: %sMB/s.".formatted(downloadSpeed);
    }
}
