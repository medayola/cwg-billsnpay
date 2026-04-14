package com.cwg.billsnpay.dto.service;

import lombok.Builder;
import lombok.Data;

import java.io.Serializable;

/**
 * @author .: Chukwudum Ekwueme
 * @email ..: chidumekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @created : 5/17/17 12:17 PM
 */
@Builder
@Data
public class FormattedAddress implements Serializable {

    private String addressLine1;

    private String addressLine2;

    private String addressLine3;

    @Override
    public String toString() {
        return addressLine1 + " " + addressLine2 +" " +  addressLine3;
    }
}
