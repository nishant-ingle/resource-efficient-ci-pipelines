package com.nishant.testrscci.model;

import java.io.Serializable;

public class ProcessDetails implements Serializable {
    Integer pId;

    public ProcessDetails(Integer pId) {
        this.pId = pId;
    }
}
