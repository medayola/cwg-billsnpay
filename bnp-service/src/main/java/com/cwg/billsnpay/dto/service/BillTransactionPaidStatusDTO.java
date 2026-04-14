package com.cwg.billsnpay.dto.service;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.util.List;

/**
 * Created by abdulrauf on 11/14/17.
 */
@Data
@Builder
@AllArgsConstructor
public class BillTransactionPaidStatusDTO {

    private BillerConsumerTransactionDto billerConsumerTransactionDto;



}
