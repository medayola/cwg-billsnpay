package com.cwg.billsnpay.dto.service;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * @author : Clement Nosariemen Ojo
 * @email *: clement.ojo@live.com, clement.ojo@cwlgroup.com
 * @date **: November 16, 2016  21:05 PM
 * -------------------------------------------------------------
 */
@Data
public class ServiceErrors {

    private int errorCount;
    private List<ServiceError> serviceErrorList = new ArrayList<>();

    public ServiceErrors() {
    }

    public ServiceErrors(int errorCount, List<ServiceError> serviceErrorList) {
        this.errorCount = errorCount;
        this.serviceErrorList = serviceErrorList;
    }
}
