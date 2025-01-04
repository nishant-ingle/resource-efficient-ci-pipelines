package com.nishant.testrscci.casestudy;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import com.nishant.testrscci.models.CPUConsumption;
import com.nishant.testrscci.models.MemoryConsumption;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.stereotype.Component;

import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

import static com.nishant.testrscci.constants.TestConstants.*;
import static com.nishant.testrscci.helper.FileHelper.writeToFile;

@Component
public class Evaluator {
    public static int statisticalSignificanceCount = 1_000;

    private static Result getResult(List<Double> measurementsDI) {
        Double coefficientOfVariation;
        Double criticalValue = 1.96;
        Double confidenceIntervalHalfRange;
        Double avgElapsedTime = 0.0;
        Double stdDev = 0.0;
        int n = measurementsDI.size();

        for (Double measurement: measurementsDI) {
            avgElapsedTime += measurement;
        }
        avgElapsedTime = avgElapsedTime / (n * 1.0);

        for (Double measurement: measurementsDI) {
            stdDev += Math.pow(measurement - avgElapsedTime, 2);
        }

        stdDev = Math.sqrt(stdDev / (n * 1.0));
        confidenceIntervalHalfRange = criticalValue * stdDev;
        coefficientOfVariation = ((stdDev * 100.0)/ avgElapsedTime);
        Result result = new Result(avgElapsedTime, stdDev, coefficientOfVariation, confidenceIntervalHalfRange);
        return result;
    }

    private int throughputCalc() throws FileNotFoundException {
        GsonBuilder builder = new GsonBuilder();
        builder.setPrettyPrinting();
        Gson gson = builder.create();

        long start = System.currentTimeMillis();
        long end = start + 60_000;
        int i = 0;
        int hash = 0;

        while (System.currentTimeMillis() < end) {
            String dummy_data_path = DUMMY_DATA_DIR + "dummy_data.json";
            FileReader reader = new FileReader(dummy_data_path);
            Type dataListType = new TypeToken<List<DataEntryRecord>>() {}.getType();
            hash += gson.fromJson(reader, dataListType).hashCode();
            hash %= 7;

            i += 1;
        }

        System.out.println("i: " + i);
        System.out.println("Hash:  " + hash);
        return i;
    }

    public void throughputOps() throws IOException {
        String releaseNumDir = "2.0 d/";
        List<Double> vals = new ArrayList<>();
        int throughPutStatCount = 20;

        for (int i = 0; i < throughPutStatCount; i += 1) {
            double num = throughputCalc();
            vals.add(num);
        }
        System.out.println(vals);

        Result result = getResult(vals);

        // store vals
        System.out.println("CS writing to: " + (CS_HOME_DIR + releaseNumDir));
        writeToFile(CS_HOME_DIR + releaseNumDir + "avg", SAVE_FORMAT.formatted(result.avgElapsedTime(), "files/min"));
        writeToFile(CS_HOME_DIR + releaseNumDir + "sd", SAVE_FORMAT.formatted(result.stdDev(), "files/min"));
        writeToFile(CS_HOME_DIR + releaseNumDir + "ci", SAVE_FORMAT.formatted(result.confidenceIntervalHalfRange(), ""));
    }

    public static void main(String[] args) throws IOException {
        Evaluator evaluator = new Evaluator();
        evaluator.throughputOps();
//        evaluator.resourceUsageCalc();
    }

    private static void resourceUsageCalc() throws FileNotFoundException {
        GsonBuilder builder = new GsonBuilder();
        builder.setPrettyPrinting();
        Gson gson = builder.create();
        List<Double> memoryValues = new LinkedList<>();
        List<Double> cpuValues = new LinkedList<>();

        for (int j = 0; j < statisticalSignificanceCount; j += 1) {
            System.gc();
            CPUConsumption cpuConsumption = new CPUConsumption();
            MemoryConsumption memoryConsumption = new MemoryConsumption();
            double initial = memoryConsumption.getConsumedMemory();
            cpuConsumption.startTimer();

            String dummy_data_path = DUMMY_DATA_DIR + "dummy_data.json";
            FileReader reader = new FileReader(dummy_data_path);
            Type dataListType = new TypeToken<List<DataEntryRecord>>() {}.getType();
            gson.fromJson(reader, dataListType);
            cpuConsumption.endTimer();
            double currMem = (memoryConsumption.getConsumedMemory());
            memoryValues.add(currMem - initial);
            cpuValues.add(cpuConsumption.getElapsedTimeInMillis());
        }
        System.out.println(cpuValues.size());
        System.out.println(memoryValues.size());
        var memRes = getResult(memoryValues);
        System.out.println("#Memory (MB)");
        System.out.println(memRes);

        var cpuRes = getResult(cpuValues);
        System.out.println("#CPU (ms)");
        System.out.println(cpuRes);
//        System.out.println(cpuValues);
//        System.out.println(memoryValues);
    }

}

@Data
@NoArgsConstructor
@AllArgsConstructor
class DataEntryRecord {
    public Integer id;
    public String name;
    public Double price;
    public String category;
    public Boolean inStock;
}

record Result(Double avgElapsedTime,
                     Double stdDev,
                     Double coefficientOfVariation,
                     Double confidenceIntervalHalfRange) {
    @Override
    public String toString() {
        return "[%s, %s]".formatted(avgElapsedTime, confidenceIntervalHalfRange);
    }
}