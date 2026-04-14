package com.cwg.billsnpay.dto.service;

import com.cwg.billsnpay.dto.domain.BillDto;
import com.cwg.billsnpay.dto.domain.BillItemDto;
import com.cwg.billsnpay.dto.domain.ChargeDto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.util.List;

/**
 * @Author Josiah Adetayo
 * @Email j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * @Created November 11/18/2016 2:04 AM
 */
@Data
@Builder
@AllArgsConstructor
public class CustomBillDto implements java.io.Serializable {

    private static final long serialVersionUID = 8941749024134552821L;

    /**
     * The properties for the bill and every other related items
     */

    private List<ChargeDto> chargeDto;
    private BillDto billDto;
    private List<BillItemDto> billItemDto;
    private boolean serviceBill;
    private float minimumPercentageForFirstInstallment;
    private boolean smsNotificationEnabled;
    private int notificationOffset;
    //user to align all the charges together with the items
    private List<CustomBillItemDto> customBillItemDtos;

    public CustomBillDto() {
        billDto = new BillDto();
    }


    @Override
    public String toString() {
        return "CustomBillDto{" +
                "chargeDto=" + chargeDto +
                ", billDto=" + billDto +
                ", billItemDto=" + billItemDto +
                ", minimumPercentageForFirstInstallment=" + minimumPercentageForFirstInstallment +
                ", smsNotificationEnabled=" + smsNotificationEnabled +
                ", notificationOffset=" + notificationOffset +
                ", customBillItemDtos=" + customBillItemDtos +
                '}';
    }

}
