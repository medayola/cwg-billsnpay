package com.cwg.billsnpay.dto.service;

import lombok.Builder;
import lombok.Data;

import java.io.Serializable;

/**
 * @author .: Chukwudum Ekwueme
 * @email ..: chidumekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @created : 01 25,2017 2:45 PM
 */
@Data
@Builder
public class GenericServiceResponseDto implements Serializable{

    private String responseDescription;

    private boolean isSuccessful;

    @Override
    public String toString() {
        return "GenericServiceResponseDto{" +
                "responseDescription='" + responseDescription + '\'' +
                ", isSuccessful=" + isSuccessful +
                '}';
    }
}
