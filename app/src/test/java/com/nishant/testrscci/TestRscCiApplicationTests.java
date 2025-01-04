package com.nishant.testrscci;

import com.nishant.testrscci.models.APIResponse;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;
import reactor.util.function.Tuple2;

import java.io.File;
import java.io.IOException;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import static com.nishant.testrscci.TestConstants.*;
import static com.nishant.testrscci.helper.FileHelper.writeToFile;
import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest(classes = TestRscCiApplication.class)
class TestRscCiApplicationTests {

    private final WebClient webClient = WebClient.builder().build();;

    private int statisticalSignificanceCount = 20;

    private final double criticalValue = 1.96;

    private static Integer pId;

    @BeforeAll
    public static void setupClass() throws IOException {
        String pIdPath = "/tmp/pId";
        Path path = Path.of(pIdPath);
        File file = new File(pIdPath);
        file.getParentFile().mkdirs();
        pId = Integer.valueOf(Files.readString(path));
    }

    @Test
    public void testConsumeCPU() throws IOException {
        String commitNumberDI = "-1";
        String commitNumberEM = "-2";
        List<Double> measurementsDI = new ArrayList<>();
        List<Double> measurementsEM = new ArrayList<>();
        URI uri;
        Double currCpuEm;
        Double prevCpuEm;
        ResponseEntity<APIResponse> responseEM;
        uri = URI.create("http://localhost:7100/cpu");
        responseEM = webClient.get()
                .uri(uri)
                .retrieve()
                .toEntity(APIResponse.class)
                .block();

        prevCpuEm = responseEM.getBody().getMeasurement();

        for (int i = 0; i < statisticalSignificanceCount; i += 1) {
            // Hit DI API
            uri = URI.create("http://localhost:8100/cpu");
            ResponseEntity<APIResponse> response = webClient.get()
                    .uri(uri)
                    .retrieve()
                    .toEntity(APIResponse.class)
                    .block();

            // Post validations
            assert response != null;
            assertEquals(HttpStatus.OK, response.getStatusCode());
            commitNumberDI = response.getBody().getCommitNumber();
            measurementsDI.add(response.getBody().getMeasurement());

            // Hit EM API
            uri = URI.create("http://localhost:7100/cpu");
            responseEM = webClient.get()
                    .uri(uri)
                    .retrieve()
                    .toEntity(APIResponse.class)
                    .block();

            assert responseEM != null;
            assertEquals(HttpStatus.OK, responseEM.getStatusCode());
            commitNumberEM = responseEM.getBody().getCommitNumber();
            assert commitNumberDI.equals(commitNumberEM);
            currCpuEm = responseEM.getBody().getMeasurement() * 1_000;
            // System.out.println(currCpuEm - prevCpuEm);
            measurementsEM.add(currCpuEm - prevCpuEm);
            prevCpuEm = currCpuEm;
        }

        Result resultDI = getResult(measurementsDI);
        System.out.println("### DI");
        System.out.printf("CPU time Mean: %f ms.\n", resultDI.avgElapsedTime());
        System.out.printf("CPU time S.D.: %f ms.\n", resultDI.stdDev());
        System.out.printf("CPU time CI half range: %f ms.\n", resultDI.confidenceIntervalHalfRange());

        Result resultEM = getResult(measurementsEM);
        if (measurementsDI.size() < 1_000) {
            System.out.println(measurementsDI);
        } else {
            int n = measurementsDI.size();
            System.out.println("DI first: " + measurementsDI.get(0));
            System.out.println("DI second: " + measurementsDI.get(0));
            System.out.println("DI -2: " + measurementsDI.get(n - 2));
            System.out.println("DI -1: " + measurementsDI.get(n - 1));
        }
        if (measurementsEM.size() < 1_000) {
            System.out.println(measurementsEM);
        } else {
            int n = measurementsEM.size();
            System.out.println("EM first: " + measurementsEM.get(0));
            System.out.println("EM second: " + measurementsEM.get(0));
            System.out.println("EM -2: " + measurementsEM.get(n - 2));
            System.out.println("EM -1: " + measurementsEM.get(n - 1));
        }

        System.out.println("### EM");
        System.out.printf("CPU time Mean: %f ms.\n", resultEM.avgElapsedTime());
        System.out.printf("CPU time S.D.: %f ms.\n", resultEM.stdDev());
        System.out.printf("CPU time CI half range: %f ms.\n", resultEM.confidenceIntervalHalfRange());

        System.out.println("DI writing to: " + FILE_LOC.formatted(DI_HOME_DIR, commitNumberDI, "cpu", "mean"));
        System.out.println("EM writing to: " + FILE_LOC.formatted(EM_HOME_DIR, commitNumberEM, "cpu", "mean"));

        // DI storage
        writeToFile(FILE_LOC.formatted(DI_HOME_DIR, commitNumberDI, "cpu", "mean"),
                SAVE_FORMAT.formatted(resultDI.avgElapsedTime(), "s"));
        writeToFile(FILE_LOC.formatted(DI_HOME_DIR, commitNumberDI, "cpu", "sd"),
                SAVE_FORMAT.formatted(resultDI.stdDev(), "s"));
        writeToFile(FILE_LOC.formatted(DI_HOME_DIR, commitNumberDI, "cpu", "ci"),
                SAVE_FORMAT.formatted(resultDI.confidenceIntervalHalfRange(), ""));

        // EM storage
        writeToFile(FILE_LOC.formatted(EM_HOME_DIR, commitNumberDI, "cpu", "mean"),
                SAVE_FORMAT.formatted(resultEM.avgElapsedTime(), "ms"));
        writeToFile(FILE_LOC.formatted(EM_HOME_DIR, commitNumberDI, "cpu", "sd"),
                SAVE_FORMAT.formatted(resultEM.stdDev(), "ms"));
        writeToFile(FILE_LOC.formatted(EM_HOME_DIR, commitNumberDI, "cpu", "ci"),
                SAVE_FORMAT.formatted(resultEM.confidenceIntervalHalfRange(), "ms"));
    }

    private Result getResult(List<Double> measurementsDI) {
        Double coefficientOfVariation;
        Double confidenceIntervalHalfRange;
        Double avgElapsedTime = 0.0;
        Double stdDev = 0.0;

        for (Double measurement: measurementsDI) {
            avgElapsedTime += measurement;
        }
        avgElapsedTime = avgElapsedTime / (statisticalSignificanceCount * 1.0);

        for (Double measurement: measurementsDI) {
            stdDev += Math.pow(measurement - avgElapsedTime, 2);
        }

        stdDev = Math.sqrt(stdDev / (statisticalSignificanceCount * 1.0));
        confidenceIntervalHalfRange = criticalValue * stdDev;
        coefficientOfVariation = ((stdDev * 100.0)/ avgElapsedTime);
        Result result = new Result(avgElapsedTime, stdDev, coefficientOfVariation, confidenceIntervalHalfRange);
        return result;
    }

    public record Result(Double avgElapsedTime,
                          Double stdDev,
                          Double coefficientOfVariation,
                          Double confidenceIntervalHalfRange) {}

    @Test
    public void testConsumeMemory() throws IOException {
        String commitNumberEM = "-1";
        String commitNumberDI = "-2";
        List<Double> measurementsDI = new ArrayList<>();
        List<Double> measurementsEM = new ArrayList<>();
        URI uri;
        Double initialMemoryEm;
        ResponseEntity<APIResponse> responseEMInitial;
        uri = URI.create("http://localhost:7100/memory");
        responseEMInitial = webClient.get()
                .uri(uri)
                .retrieve()
                .toEntity(APIResponse.class)
                .block();
        initialMemoryEm = responseEMInitial.getBody().getMeasurement();
        System.out.println("Initial Memory EM: " + initialMemoryEm);
        int multiplier = 10;
        statisticalSignificanceCount *= multiplier;

        for (int i = 0; i < statisticalSignificanceCount; i += 1) {

            // Hit DI API
            uri = URI.create("http://localhost:8100/memory");
            ResponseEntity<APIResponse> responseDI = webClient.get()
                    .uri(uri)
                    .retrieve()
                    .toEntity(APIResponse.class).block();
            // Post validations
            assert responseDI != null;
            assertEquals(HttpStatus.OK, responseDI.getStatusCode());
            commitNumberDI = responseDI.getBody().getCommitNumber();
            measurementsDI.add(responseDI.getBody().getMeasurement());

            // Hit EM API
            URI uriEm = URI.create("http://localhost:7100/memory");
            ResponseEntity<APIResponse> responseEM = webClient.get()
                    .uri(uriEm)
                    .retrieve()
                    .toEntity(APIResponse.class)
                    .block();

                assert responseEM != null;
                assertEquals(HttpStatus.OK, responseEM.getStatusCode());
                commitNumberEM = responseEM.getBody().getCommitNumber();
                // System.out.println(commitNumberDI);
                // System.out.println(commitNumberEM);
                Double currMemoryEm = responseEM.getBody().getMeasurement();
                // System.out.println(currMemoryEm);
                measurementsEM.add(currMemoryEm);
        }

        assert commitNumberDI.equals(commitNumberEM);
        Result resultDI = getResult(measurementsDI);
        System.out.println("### DI");
        System.out.printf("Memory time Mean: %f MB.\n", resultDI.avgElapsedTime());
        System.out.printf("Memory time S.D.: %f MB.\n", resultDI.stdDev());
        System.out.printf("Memory time CI half range: %f MB.\n", resultDI.confidenceIntervalHalfRange());

        Result resultEM = getResult(measurementsEM);
//        System.out.println(measurementsDI);
//        System.out.println(measurementsEM);
        System.out.println("### EM");
        System.out.printf("Memory time Mean: %f. MB\n", resultEM.avgElapsedTime());
        System.out.printf("Memory time S.D.: %f. MB\n", resultEM.stdDev());
        System.out.printf("Memory time CI half range: %f MB.\n", resultEM.confidenceIntervalHalfRange());

        if (measurementsDI.size() < 1_000) {
            System.out.println(measurementsDI);
        } else {
            int n = measurementsDI.size();
            System.out.println("DI first: " + measurementsDI.get(0));
            System.out.println("DI second: " + measurementsDI.get(0));
            System.out.println("DI -2: " + measurementsDI.get(n - 2));
            System.out.println("DI -1: " + measurementsDI.get(n - 1));
        }
        if (measurementsEM.size() < 1_000) {
            System.out.println(measurementsEM);
        } else {
            int n = measurementsEM.size();
            System.out.println("EM first: " + measurementsEM.get(0));
            System.out.println("EM second: " + measurementsEM.get(0));
            System.out.println("EM -2: " + measurementsEM.get(n - 2));
            System.out.println("EM -1: " + measurementsEM.get(n - 1));
        }

        System.out.println("DI writing to: " + FILE_LOC.formatted(DI_HOME_DIR, commitNumberDI, "memory", "mean"));
        System.out.println("EM writing to: " + FILE_LOC.formatted(EM_HOME_DIR, commitNumberEM, "memory", "mean"));

        // DI storage
        writeToFile(FILE_LOC.formatted(DI_HOME_DIR, commitNumberDI, "memory", "mean"),
                SAVE_FORMAT.formatted(resultDI.avgElapsedTime(), "MB"));
        writeToFile(FILE_LOC.formatted(DI_HOME_DIR, commitNumberDI, "memory", "sd"),
                SAVE_FORMAT.formatted(resultDI.stdDev(), "MB"));
        writeToFile(FILE_LOC.formatted(DI_HOME_DIR, commitNumberDI, "memory", "ci"),
                SAVE_FORMAT.formatted(resultDI.confidenceIntervalHalfRange(), "MB"));

        // EM storage
        writeToFile(FILE_LOC.formatted(EM_HOME_DIR, commitNumberDI, "memory", "mean"),
                SAVE_FORMAT.formatted(resultEM.avgElapsedTime(), " MB"));
        writeToFile(FILE_LOC.formatted(EM_HOME_DIR, commitNumberDI, "memory", "sd"),
                SAVE_FORMAT.formatted(resultEM.stdDev(), "MB"));
        writeToFile(FILE_LOC.formatted(EM_HOME_DIR, commitNumberDI, "memory", "ci"),
                SAVE_FORMAT.formatted(resultEM.confidenceIntervalHalfRange(), "MB"));

        statisticalSignificanceCount /= multiplier;
    }

    @Test
    public void testConsumeDisk() throws IOException {
        AtomicReference<String> commitNumberEM = new AtomicReference<>("-1");
        AtomicReference<String> commitNumberDI = new AtomicReference<>("-2");
        List<Double> measurementsDI = new ArrayList<>();
        List<Double> measurementsEM = new ArrayList<>();
        URI uri;
        double multiplier = 0.5;
        statisticalSignificanceCount *= multiplier;

        for (int i = 0; i < statisticalSignificanceCount; i += 1) {
            Thread diThread = new Thread() {
                @Override
                public void run() {
                    try {
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                    // Hit DI API
                    URI uri = URI.create("http://localhost:8100/disk");
                    ResponseEntity<APIResponse> responseDI = webClient.get()
                            .uri(uri)
                            .retrieve()
                            .toEntity(APIResponse.class).block();
                    // Post validations
                    assert responseDI != null;
                    assertEquals(HttpStatus.OK, responseDI.getStatusCode());
                    commitNumberDI.set(responseDI.getBody().getCommitNumber());
                    measurementsDI.add(responseDI.getBody().getMeasurement());
                }
            };

            Thread emThread = new Thread() {
                @Override
                public void run() {
                    try {
                        this.sleep(1_000);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                    // Hit EM API
                    URI uriEm = URI.create("http://localhost:7100/disk");
                    ResponseEntity<APIResponse> responseEM = webClient.get()
                            .uri(uriEm)
                            .retrieve()
                            .toEntity(APIResponse.class)
                            .block();
                    assert responseEM != null;
                    assertEquals(HttpStatus.OK, responseEM.getStatusCode());
                    commitNumberEM.set(responseEM.getBody().getCommitNumber());
                    // System.out.println(commitNumberDI);
                    // System.out.println(commitNumberEM);
                    Double currDiskEm = responseEM.getBody().getMeasurement();
                    // System.out.println(currDiskEm);
                    measurementsEM.add(currDiskEm);
                }
            };
            try {
                diThread.start();
                emThread.start();
                diThread.join();
                emThread.join();
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }

        assert commitNumberDI.get().equals(commitNumberEM.get());
        Result resultDI = getResult(measurementsDI);
        System.out.println("### DI");
        System.out.printf("Disk time Mean: %f MB/s.\n", resultDI.avgElapsedTime());
        System.out.printf("Disk time S.D.: %f MB/s.\n", resultDI.stdDev());
        System.out.printf("Disk time CI half range: %f MB/s.\n", resultDI.confidenceIntervalHalfRange());

        Result resultEM = getResult(measurementsEM);
//        System.out.println(measurementsDI);
//        System.out.println(measurementsEM);
        System.out.println("### EM");
        System.out.printf("Disk time Mean: %f. MB/s\n", resultEM.avgElapsedTime());
        System.out.printf("Disk time S.D.: %f. MB/s\n", resultEM.stdDev());
        System.out.printf("Disk time CI half range: %f MB/s.\n", resultEM.confidenceIntervalHalfRange());

        if (measurementsDI.size() < 1_000) {
            System.out.println(measurementsDI);
        } else {
            int n = measurementsDI.size();
            System.out.println("DI first: " + measurementsDI.get(0));
            System.out.println("DI second: " + measurementsDI.get(0));
            System.out.println("DI -2: " + measurementsDI.get(n - 2));
            System.out.println("DI -1: " + measurementsDI.get(n - 1));
        }
        if (measurementsEM.size() < 1_000) {
            System.out.println(measurementsEM);
        } else {
            int n = measurementsEM.size();
            System.out.println("EM first: " + measurementsEM.get(0));
            System.out.println("EM second: " + measurementsEM.get(0));
            System.out.println("EM -2: " + measurementsEM.get(n - 2));
            System.out.println("EM -1: " + measurementsEM.get(n - 1));
        }

        System.out.println("DI writing to: " + FILE_LOC.formatted(DI_HOME_DIR, commitNumberDI, "disk", "mean"));
        System.out.println("EM writing to: " + FILE_LOC.formatted(EM_HOME_DIR, commitNumberEM, "disk", "mean"));

        // DI storage
        writeToFile(FILE_LOC.formatted(DI_HOME_DIR, commitNumberDI, "disk", "mean"),
                SAVE_FORMAT.formatted(resultDI.avgElapsedTime(), "MB/s"));
        writeToFile(FILE_LOC.formatted(DI_HOME_DIR, commitNumberDI, "disk", "sd"),
                SAVE_FORMAT.formatted(resultDI.stdDev(), "MB/s"));
        writeToFile(FILE_LOC.formatted(DI_HOME_DIR, commitNumberDI, "disk", "ci"),
                SAVE_FORMAT.formatted(resultDI.confidenceIntervalHalfRange(), "MB/s"));

        // EM storage
        writeToFile(FILE_LOC.formatted(EM_HOME_DIR, commitNumberEM, "disk", "mean"),
                SAVE_FORMAT.formatted(resultEM.avgElapsedTime(), " MB/s"));
        writeToFile(FILE_LOC.formatted(EM_HOME_DIR, commitNumberEM, "disk", "sd"),
                SAVE_FORMAT.formatted(resultEM.stdDev(), "MB/s"));
        writeToFile(FILE_LOC.formatted(EM_HOME_DIR, commitNumberEM, "disk", "ci"),
                SAVE_FORMAT.formatted(resultEM.confidenceIntervalHalfRange(), "MB/s"));

        statisticalSignificanceCount /= multiplier;
    }

    @Test
    public void testConsumeNetwork() throws IOException {
        AtomicReference<String> commitNumberEM = new AtomicReference<>("-1");
        AtomicReference<String> commitNumberDI = new AtomicReference<>("-2");
        List<Double> measurementsDI = new ArrayList<>();
        List<Double> measurementsEM = new ArrayList<>();
        URI uri;
        double multiplier = 0.25;
        statisticalSignificanceCount *= multiplier;

        for (int i = 0; i < statisticalSignificanceCount; i += 1) {
            Thread diThread = new Thread() {
                @Override
                public void run() {
                    try {
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                    // Hit DI API
                    URI uri = URI.create("http://localhost:8100/network");
                    ResponseEntity<APIResponse> responseDI = webClient.get()
                            .uri(uri)
                            .retrieve()
                            .toEntity(APIResponse.class).block();
                    // Post validations
                    assert responseDI != null;
                    assertEquals(HttpStatus.OK, responseDI.getStatusCode());
                    commitNumberDI.set(responseDI.getBody().getCommitNumber());
                    measurementsDI.add(responseDI.getBody().getMeasurement());
                }
            };

            Thread emThread = new Thread() {
                @Override
                public void run() {
                    try {
                        this.sleep(1_000);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                    // Hit EM API
                    URI uriEm = URI.create("http://localhost:7100/network");
                    ResponseEntity<APIResponse> responseEM = webClient.get()
                            .uri(uriEm)
                            .retrieve()
                            .toEntity(APIResponse.class)
                            .block();
                    assert responseEM != null;
                    assertEquals(HttpStatus.OK, responseEM.getStatusCode());
                    commitNumberEM.set(responseEM.getBody().getCommitNumber());
                    // System.out.println(commitNumberDI);
                    // System.out.println(commitNumberEM);
                    Double currNetworkEm = responseEM.getBody().getMeasurement();
                    // System.out.println(currNetworkEm);
                    measurementsEM.add(currNetworkEm);
                }
            };
            try {
                diThread.start();
                emThread.start();
                diThread.join();
                emThread.join();
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }

        assert commitNumberDI.get().equals(commitNumberEM.get());
        Result resultDI = getResult(measurementsDI);
        System.out.println("### DI");
        System.out.printf("Network time Mean: %f MB/s.\n", resultDI.avgElapsedTime());
        System.out.printf("Network time S.D.: %f MB/s.\n", resultDI.stdDev());
        System.out.printf("Network time CI half range: %f MB/s.\n", resultDI.confidenceIntervalHalfRange());

        Result resultEM = getResult(measurementsEM);
//        System.out.println(measurementsDI);
//        System.out.println(measurementsEM);
        System.out.println("### EM");
        System.out.printf("Network time Mean: %f. MB/s\n", resultEM.avgElapsedTime());
        System.out.printf("Network time S.D.: %f. MB/s\n", resultEM.stdDev());
        System.out.printf("Network time CI half range: %f MB/s.\n", resultEM.confidenceIntervalHalfRange());

        if (measurementsDI.size() < 1_000) {
            System.out.println(measurementsDI);
        } else {
            int n = measurementsDI.size();
            System.out.println("DI first: " + measurementsDI.get(0));
            System.out.println("DI second: " + measurementsDI.get(0));
            System.out.println("DI -2: " + measurementsDI.get(n - 2));
            System.out.println("DI -1: " + measurementsDI.get(n - 1));
        }
        if (measurementsEM.size() < 1_000) {
            System.out.println(measurementsEM);
        } else {
            int n = measurementsEM.size();
            System.out.println("EM first: " + measurementsEM.get(0));
            System.out.println("EM second: " + measurementsEM.get(0));
            System.out.println("EM -2: " + measurementsEM.get(n - 2));
            System.out.println("EM -1: " + measurementsEM.get(n - 1));
        }

        System.out.println("DI writing to: " + FILE_LOC.formatted(DI_HOME_DIR, commitNumberDI, "network", "mean"));
        System.out.println("EM writing to: " + FILE_LOC.formatted(EM_HOME_DIR, commitNumberEM, "network", "mean"));

        // DI storage
        writeToFile(FILE_LOC.formatted(DI_HOME_DIR, commitNumberDI, "network", "mean"),
                SAVE_FORMAT.formatted(resultDI.avgElapsedTime(), "MB/s"));
        writeToFile(FILE_LOC.formatted(DI_HOME_DIR, commitNumberDI, "network", "sd"),
                SAVE_FORMAT.formatted(resultDI.stdDev(), "MB/s"));
        writeToFile(FILE_LOC.formatted(DI_HOME_DIR, commitNumberDI, "network", "ci"),
                SAVE_FORMAT.formatted(resultDI.confidenceIntervalHalfRange(), "MB/s"));

        // EM storage
        writeToFile(FILE_LOC.formatted(EM_HOME_DIR, commitNumberEM, "network", "mean"),
                SAVE_FORMAT.formatted(resultEM.avgElapsedTime(), " MB/s"));
        writeToFile(FILE_LOC.formatted(EM_HOME_DIR, commitNumberEM, "network", "sd"),
                SAVE_FORMAT.formatted(resultEM.stdDev(), "MB/s"));
        writeToFile(FILE_LOC.formatted(EM_HOME_DIR, commitNumberEM, "network", "ci"),
                SAVE_FORMAT.formatted(resultEM.confidenceIntervalHalfRange(), "MB/s"));

        statisticalSignificanceCount /= multiplier;
    }
}

