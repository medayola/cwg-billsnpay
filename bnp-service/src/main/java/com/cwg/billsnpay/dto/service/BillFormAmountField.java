package com.cwg.billsnpay.dto.service;

import lombok.Builder;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * @author : Chukwudum Ekwueme
 * @email *: chidumekekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @date **: 9/22/17 10:56 AM
 * -------------------------------------------------------------
 */

@Data
@Builder
public class BillFormAmountField implements Serializable{

    private String key;

    private BigDecimal amount;

    private boolean variableAmount;

    private String label;

}
