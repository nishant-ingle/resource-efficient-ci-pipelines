package com.nishant.testrscci;

import com.google.common.hash.HashCode;
import com.google.common.hash.Hashing;
import com.nishant.testrscci.beans.InputBeans;
import com.nishant.testrscci.models.*;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.*;
import java.net.URL;
import java.nio.charset.Charset;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

import static com.nishant.testrscci.helper.FileHelper.writeToFile;

@SpringBootApplication(exclude = {org.springframework.boot.autoconfigure.gson.GsonAutoConfiguration.class})
@RestController
@Slf4j
public class TestRscCiApplication {

    private static final Logger LOG = LoggerFactory.getLogger(TestRscCiApplication.class);

    public static final String HOME_DIR = System.getProperty("user.home") + "/Uni Wue/Practical/res/direct instrumentation";

    public static final String FILE_LOC = "%s/%s/%s";

    public static final String SAVE_FORMAT = "%s %s\n";

    @Autowired
    private InputBeans inputBeans;

    private static HashCode generateHash(int iterations) {
        String password = "4v3rys3kur3p455w0rd32bdfka3892";
        var murmur3 = Hashing.murmur3_128().newHasher();

        for (int i = iterations; i > 0; i--) {
            murmur3.putString(password, Charset.defaultCharset());
        }

        return murmur3.hash();
    }

    @GetMapping("/cpu")
    public ResponseEntity<APIResponse> consumeCPU() throws IOException {
        CPUConsumption cpuConsumption = new CPUConsumption();

        cpuConsumption.startTimer();

        var hashcode = generateHash(inputBeans.getCpu());
        cpuConsumption.endTimer();
        System.out.println(hashcode);
        System.out.println(cpuConsumption);

        return new ResponseEntity<>(new APIResponse(inputBeans.getCommitNumber(),
                                                    cpuConsumption.getElapsedTimeInMillis()),
                                    HttpStatus.OK);
    }

    private List<byte[]> createLargeArrays() throws InterruptedException {
        List<byte[]> largeArrays = new ArrayList<>();

        for (int i = 0; i < 1000; i++) {
            byte[] largeArray = new byte[inputBeans.getMemory()];
            largeArrays.add(largeArray);
        }

        return largeArrays;
    }

    @GetMapping("/memory")
    public ResponseEntity<APIResponse> consumeMemory() throws InterruptedException, IOException {
        MemoryConsumption consumption = new MemoryConsumption();

        // Measure Initial Memory
        System.gc();
        System.out.println(consumption);
        List<byte[]> tempArrays = createLargeArrays();
        System.out.println(tempArrays.size());
        // Measure Final Memory
        System.out.println(consumption);
        System.gc();

        return new ResponseEntity<>(new APIResponse(inputBeans.getCommitNumber(),
                consumption.getConsumedMemory()),
                HttpStatus.OK);
    }

    @GetMapping("/disk")
    public ResponseEntity<APIResponse> consumeDisk() throws IOException {
        DiskConsumption diskConsumption = new DiskConsumption();
        String tmpString = "8fh1!@#$%&";
        long fileLimit = 20_000_000;
        StringBuilder tmpStringBuilder = new StringBuilder(tmpString);
        tmpStringBuilder.append(tmpString.repeat(5_000_000));
        diskConsumption.setFileSize(fileLimit / (1000.0 * 1000.0));

        String filePath = "/tmp/output.txt"; // Specify the file path
        int currStart = 0;
        char[] tmpStringChars = tmpStringBuilder.toString().toCharArray();

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))) {
            diskConsumption.startTimer();
            while (true) {
                // Write in block of KBs.
                writer.write(tmpStringChars, currStart, 1000);
                currStart += 1000;

                // Delay every 10 MB
                if (currStart % 10_000 == 0) {
                    Thread.sleep(inputBeans.getDisk());
                }

                if (currStart >= fileLimit) {
                    System.out.println("Done with disk write");
                    break;
                }
            }
            diskConsumption.endTimer();
        } catch (Exception e) {
            System.out.println(e);
        }

        System.out.println(diskConsumption);

        return new ResponseEntity<>(new APIResponse(inputBeans.getCommitNumber(),
                                                    diskConsumption.getWriteSpeed()),
                                    HttpStatus.OK);
    }

    @GetMapping("/network")
    public ResponseEntity<APIResponse> consumeNetwork() {
        NetworkConsumption networkConsumption = new NetworkConsumption();
        String fileUrl = "https://releases.ubuntu.com/22.04.4/ubuntu-22.04.4-desktop-amd64.iso";
        String filePath = "/tmp/ubuntu-22-amd64.iso";

        try {
            networkConsumption.startTimer();

            try (BufferedInputStream in = new BufferedInputStream(new URL(fileUrl).openStream());
                 FileOutputStream fileOutputStream = new FileOutputStream(filePath)) {

                byte[] dataBuffer = new byte[1024];
                int bytesRead;
                int count = 0;

                while ((bytesRead = in.read(dataBuffer, 0, 1000)) != -1) {
                    fileOutputStream.write(dataBuffer, 0, bytesRead);
                    count += 1;
                    if (count % 1_000 == 0) {
                        Thread.sleep(inputBeans.getNetwork());
                    }

                    // Restrict download size to 50 MB.
                    if (count >= 50_000) {
                        break;
                    }
                }

                networkConsumption.endTimer();
                networkConsumption.setFileSize(Files.size(Paths.get(filePath)) / 1_000_000.0);

                System.out.println(networkConsumption);

            } catch (IOException e) {
                System.err.println("Error while downloading the ISO file: " + e.getMessage());
            }

        } catch (Exception e) {
            System.out.println(e);
        }

        return new ResponseEntity<>(new APIResponse(inputBeans.getCommitNumber(), networkConsumption.getDownloadSpeed()),
                                    HttpStatus.OK);
    }

    public static void main(String[] args) throws IOException {
        SpringApplication.run(TestRscCiApplication.class, args);
        String pId = System.getProperty("PID");
        LOG.info("PID: {}", pId);

        writeToFile("/tmp/pId", pId);
    }
}
