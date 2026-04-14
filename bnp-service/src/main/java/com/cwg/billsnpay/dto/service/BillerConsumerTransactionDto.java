package com.cwg.billsnpay.dto.service;

import com.cwg.billsnpay.dto.domain.BillTransactionDto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * @Author Josiah Adetayo
 * @Email j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * @Created December 12/7/2016 3:26 PM
 */
@Data
@Builder
@AllArgsConstructor
public class BillerConsumerTransactionDto implements Serializable {

    private static final long serialVersionUID = 894174833334552821L;

    private List<BillTransactionDto> paidBillTransactionDto;
    private List<BillTransactionDto> pendingBillTransactionDto;
    private List<BillTransactionDto> partialPaidBillTransactionDto;
    private List<BillTransactionDto> offlinePaidBillTransactionDto;

    public BillerConsumerTransactionDto() {
    }

    @Override
    public String toString() {
        return "BillerConsumerTransactionDto{" +
                "paidBillTransactionDto=" + paidBillTransactionDto +
                ", pendingBillTransactionDto=" + pendingBillTransactionDto +
                ", partialPaidBillTransactionDto=" + partialPaidBillTransactionDto +
                ", offlinePaidBillTransactionDto=" + offlinePaidBillTransactionDto +
                '}';
    }
}
