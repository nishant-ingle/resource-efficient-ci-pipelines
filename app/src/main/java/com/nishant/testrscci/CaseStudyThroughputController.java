package com.nishant.testrscci;

import com.nishant.testrscci.beans.InputBeans;
import com.nishant.testrscci.casestudy.Evaluator;
import com.nishant.testrscci.models.APIResponse;
import com.nishant.testrscci.models.CPUConsumption;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;

@RestController
@Slf4j
public class CaseStudyThroughputController {

    private static final Logger LOG = LoggerFactory.getLogger(CaseStudyThroughputController.class);

    public static final String HOME_DIR = System.getProperty("user.home") + "/Uni Wue/Practical/res/direct instrumentation";

    public static final String FILE_LOC = "%s/%s/%s";

    public static final String SAVE_FORMAT = "%s %s\n";

    @Autowired
    private InputBeans inputBeans;

    @Autowired
    Evaluator evaluator;

    @GetMapping("/throughput")
    public ResponseEntity<String> consumeCPU() throws IOException {
        evaluator.throughputOps();
        return ResponseEntity.ok().body("Done");
    }
}
