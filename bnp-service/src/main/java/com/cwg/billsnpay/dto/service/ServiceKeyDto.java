package com.cwg.billsnpay.dto.service;

import lombok.Builder;
import lombok.Data;

import java.io.Serializable;

/**
 * @author : Chukwudum Ekwueme
 * @email *: chidumekekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @date **: 9/13/17 12:19 PM
 * -------------------------------------------------------------
 */

@Data
@Builder
public class ServiceKeyDto implements Serializable{

    private String key;

    private String clientId;

    @Override
    public String toString() {
        return "ServiceKeyDto{" +
                "key='" + key + '\'' +
                ", clientId='" + clientId + '\'' +
                '}';
    }
}
