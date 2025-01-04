package com.nishant.testrscci.beans;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class InputBeans {

    @Value("${commit_number}")
    private String commitNumber;

    @Value("${cpu}")  // Access property named 'cpu' from application.yml
    private Integer cpu;

    @Value("${memory}")  // Access property named 'memory' from application.yml
    private Integer memory;

    @Value("${disk}")
    private Integer disk;

    @Value("${network}")
    private Integer network;

    public Integer getCpu() {
        return cpu;
    }

    public Integer getMemory() {
        return memory;
    }

    public Integer getDisk() {
        return disk;
    }

    public Integer getNetwork() {
        return network;
    }

    public String getCommitNumber() {
        return commitNumber;
    }
}
