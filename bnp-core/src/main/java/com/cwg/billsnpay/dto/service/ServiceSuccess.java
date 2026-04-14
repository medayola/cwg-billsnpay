package com.cwg.billsnpay.dto.service;

import lombok.Data;

/**
 * @author : Clement Nosariemen Ojo
 * @email *: clement.ojo@live.com, clement.ojo@cwlgroup.com
 * @date **: November 16, 2016  21:05 PM
 * -------------------------------------------------------------
 */
@Data
public class ServiceSuccess {

    private String code = "";
    private String message = "";

    public ServiceSuccess() {
    }

    public ServiceSuccess(String code, String message) {
        if (code == null) code = "0";
        this.code = code;
        this.message = message;
    }
}
