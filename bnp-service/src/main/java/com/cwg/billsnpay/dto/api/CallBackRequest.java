package com.cwg.billsnpay.dto.api;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * @author .: Chukwudum Ekwueme
 * @email ..: chidumekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @created : 6/8/17 1:28 PM
 */

@Data
@Builder
@AllArgsConstructor
public class CallBackRequest implements Serializable {

    private CallBackRequest(){

    }
    //reference to transaction on billsnpay
    private String transactionReference;

    private BigDecimal amountPaid;

    private String hash;

    private String customerUserId;

    private String transactionDate;

    private String email;

    private String phoneNumber;

    private String clientId;


    @Override
    public String toString() {
        return "CallBackRequest{" +
                "transactionReference='" + transactionReference + '\'' +
                ", amountPaid=" + amountPaid +
                ", hash='" + hash + '\'' +
                ", customerUserId='" + customerUserId + '\'' +
                ", transactionDate='" + transactionDate + '\'' +
                ", email='" + email + '\'' +
                ", phoneNumber='" + phoneNumber + '\'' +
                '}';
    }
}
