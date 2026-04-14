package com.cwg.billsnpay.dto.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.io.Serializable;

/**
 * @author : Chukwudum Ekwueme
 * @email *: chidumekekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @date **: 9/6/17 3:08 PM
 * -------------------------------------------------------------
 */

@Data
@Builder
@AllArgsConstructor
public class SysRevenueTypeDto implements Serializable {

    private String id;

    private String name;

    private String description;

    private Character status;

    @Override
    public String toString() {
        return "SysRevenueTypeDto{" +
                "id='" + id + '\'' +
                ", name='" + name + '\'' +
                ", description='" + description + '\'' +
                ", status='" + status + '\'' +
                '}';
    }
}
