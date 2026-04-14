/**
 * added manually
 *
 * @author : Chukwudum Ekwueme
 * @email *: chidumekekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @date **: 9/6/17 2:59 PM
 * -------------------------------------------------------------
 */


package com.cwg.billsnpay.dto.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.ZonedDateTime;

@Data
@Builder
@AllArgsConstructor
public class CustomBillCommissionSetupDto implements Serializable {


    private String id;

    private BigDecimal commissionPercentage;

    private BigDecimal maxRevenueCap;

    private String billId;

    private String currencyId;

    private boolean active;

    private ZonedDateTime dateActivated;

    private ZonedDateTime dateDeactivated;

    private String deactivatedBy;

    private String activatedBy;

    private Character status;

    @Override
    public String toString() {
        return "CustomBillCommissionSetupDto{" +
                "commissionPercentage=" + commissionPercentage +
                ", maxRevenueCap=" + maxRevenueCap +
                ", billId='" + billId + '\'' +
                ", currencyId='" + currencyId + '\'' +
                ", active=" + active +
                ", dateActivated=" + dateActivated +
                ", dateDeactivated=" + dateDeactivated +
                ", deactivatedBy='" + deactivatedBy + '\'' +
                ", activatedBy='" + activatedBy + '\'' +
                ", status=" + status +
                '}';
    }
}
