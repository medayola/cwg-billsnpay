package com.cwg.billsnpay.dto.api;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.io.Serializable;

/**
 * @author : Chukwudum Ekwueme
 * @email *: chidumekekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @date **: 9/12/17 4:14 PM
 * -------------------------------------------------------------
 */
@Data
@Builder
@AllArgsConstructor
public class CallBackRequestWrapperDto implements Serializable{

    private CallBackRequest callBackRequest;

    private String serviceId;

    public CallBackRequestWrapperDto(){

    }

    @Override
    public String toString() {
        return "CallBackRequestWrapperDto{" +
                "callBackRequest=" + callBackRequest +
                ", serviceId='" + serviceId + '\'' +
                '}';
    }
}
