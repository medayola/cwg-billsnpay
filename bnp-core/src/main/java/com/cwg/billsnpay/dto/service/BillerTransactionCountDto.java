package com.cwg.billsnpay.dto.service;

import lombok.Builder;
import lombok.Data;

import java.io.Serializable;

/**
 * @author : Chukwudum Ekwueme
 * @email *: chidumekekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @date **: 3/5/18 4:51 PM
 * -------------------------------------------------------------
 */

@Data
@Builder
public class BillerTransactionCountDto implements Serializable {

    private long transactionCount;

    private String billerName;


    public BillerTransactionCountDto(long transactionCount, String billerName){
        this.transactionCount = transactionCount;
        this.billerName = billerName;
    }

}
