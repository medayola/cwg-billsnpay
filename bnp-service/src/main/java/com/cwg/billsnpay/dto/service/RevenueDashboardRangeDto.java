package com.cwg.billsnpay.dto.service;

import lombok.Builder;
import lombok.Data;

import java.io.Serializable;
import java.time.ZonedDateTime;

/**
 * @author : Chukwudum Ekwueme
 * @email *: chidumekekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @date **: 3/1/18 12:31 PM
 * -------------------------------------------------------------
 */

@Data
@Builder
public class RevenueDashboardRangeDto implements Serializable {

    private ZonedDateTime startDate;

    private ZonedDateTime endDate;

    @Override
    public String toString() {
        return "RevenueDashboardRangeDto{" +
                "startDate=" + startDate +
                ", endDate=" + endDate +
                '}';
    }
}
