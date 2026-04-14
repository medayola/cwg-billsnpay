package com.cwg.billsnpay.dto.service;

import lombok.Builder;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.LinkedHashMap;

/**
 * @author : Chukwudum Ekwueme
 * @email *: chidumekekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @date **: 3/1/18 12:31 PM
 * -------------------------------------------------------------
 */
@Data
@Builder
public class RevenueDashboardDto implements Serializable {

    private int totalNumberOfBillers;

    private int totalBillsSentOut;

    private BigDecimal totalDonationsMade;

    private BigDecimal totalRevenueMade;

    private int totalNumberOfBillsPaid;

    private String topBiller;

    private LinkedHashMap<String, BigDecimal> graphData;

    private String graphTitle;

}
