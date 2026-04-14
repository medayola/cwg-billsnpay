package com.cwg.billsnpay.service.main;

import com.cwg.billsnpay.domain.SwitchPaymentResponseTrackJob;

import java.util.Optional;

/**
 * @author .: Chukwudum Ekwueme
 * @email ..: chidumekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @created : 6/12/17 3:59 PM
 */
public interface XTransactionTrackService {

    Optional<SwitchPaymentResponseTrackJob> createSwitchPaymentTracker(String switchBillPaymentId);

}
