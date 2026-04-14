package com.cwg.billsnpay.dto.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

/**
 * added manually
 * @author : Chukwudum Ekwueme
 * @email *: chidumekekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @date **: Jan 24, 2017 3:03:49 AM
 * -------------------------------------------------------------
 */
@Data
@Builder
@AllArgsConstructor
public class SettlementStatusDto implements java.io.Serializable {


    private String id;
    private String name;


    @Override
    public String toString() {
        return "SettlementStatusDto{" +
                "name='" + name + '\'' +
                '}';
    }
}


