package com.cwg.billsnpay.dto.service;

import lombok.Builder;
import lombok.Data;

import java.io.Serializable;

/**
 * @author .: Chukwudum Ekwueme
 * @email ..: chidumekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @created : 12 01,2016 8:55 AM
 */

@Data
@Builder
public class PaymentTransactionStatusDto implements Serializable {

    private boolean isSuccessful;

    private String description;

}
