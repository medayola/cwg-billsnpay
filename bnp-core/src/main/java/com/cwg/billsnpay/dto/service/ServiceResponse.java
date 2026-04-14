package com.cwg.billsnpay.dto.service;

import lombok.Data;

/**
 * @author : Clement Nosariemen Ojo
 * @email *: clement.ojo@live.com, clement.ojo@cwlgroup.com
 * @date **: November 16, 2016  21:05 PM
 * -------------------------------------------------------------
 */
@Data
public class ServiceResponse {

    private boolean requestSuccessful = false;
    private ServiceSuccess serviceSuccess;// = new ApiSuccess();
    private double executionTime = 0;
    private ServiceErrors serviceErrors;
    private ServiceWarnings serviceWarnings;

    private Object responseData;
}
