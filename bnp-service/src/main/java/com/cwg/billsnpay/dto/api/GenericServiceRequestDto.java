package com.cwg.billsnpay.dto.api;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.io.Serializable;

/**
 * @author : Chukwudum Ekwueme
 * @email *: chidumekekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @date **: 11/16/17 9:37 AM
 * -------------------------------------------------------------
 */

@Builder
@Data
@AllArgsConstructor
public class GenericServiceRequestDto implements Serializable {

    private String clientId;

    private String hash;


    @Override
    public String toString() {
        return "GenericServiceRequestDto{" +
                "clientId='" + clientId + '\'' +
                ", hash='" + hash + '\'' +
                '}';
    }
}
