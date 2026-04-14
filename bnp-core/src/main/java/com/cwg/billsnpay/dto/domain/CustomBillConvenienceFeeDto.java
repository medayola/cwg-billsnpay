package com.cwg.billsnpay.dto.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.ZonedDateTime;

/**
 * @author : Chukwudum Ekwueme
 * @email *: chidumekekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @date **: 9/6/17 3:03 PM
 * -------------------------------------------------------------
 */
@Data
@Builder
@AllArgsConstructor
public class CustomBillConvenienceFeeDto implements Serializable {

    private String id;

    private BigDecimal convenienceAmount;

    private String billId;

    private String currencyId;

    private boolean active;

    private ZonedDateTime dateActivated;

    private ZonedDateTime dateDeactivated;

    private String deactivatedBy;

    private String activatedBy;

    private Character status;
}
