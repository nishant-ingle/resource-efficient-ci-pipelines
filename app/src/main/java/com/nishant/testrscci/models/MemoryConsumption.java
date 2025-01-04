package com.nishant.testrscci.models;

/**
 * Model class to represent memory consumption.
 */
public class MemoryConsumption {

    /**
     * JVM runtime object.
     */
    Runtime runtime = Runtime.getRuntime();

    /**
     * Get consumed memory in MB.
     */
    public double getConsumedMemory() {
        // Divisor to convert bytes to megabytes.
        double divisor = 1_000_000;
        return (double) (runtime.totalMemory() - runtime.freeMemory()) / divisor;
    }

    @Override
    public String toString() {
        return String.format("Consumed memory: %sMiB\n", getConsumedMemory());
    }
}
