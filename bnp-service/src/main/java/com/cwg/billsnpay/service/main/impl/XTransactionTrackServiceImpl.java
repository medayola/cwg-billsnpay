package com.cwg.billsnpay.service.main.impl;

import com.cwg.billsnpay.domain.SwitchBillPayment;
import com.cwg.billsnpay.domain.SwitchPaymentResponseTrackJob;
import com.cwg.billsnpay.domain.xtras.AppConstant;
import com.cwg.billsnpay.service.gen.SwitchBillPaymentService;
import com.cwg.billsnpay.service.gen.SwitchPaymentResponseTrackJobService;
import com.cwg.billsnpay.service.main.XTransactionTrackService;
import com.cwg.billsnpay.service.main.XUserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import javax.inject.Inject;
import java.time.ZonedDateTime;
import java.util.Optional;

/**
 * @author .: Chukwudum Ekwueme
 * @email ..: chidumekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @created : 6/12/17 5:11 PM
 */

@Service
public class XTransactionTrackServiceImpl implements XTransactionTrackService {

    private static Logger LOGGER = LoggerFactory.getLogger(XTransactionTrackServiceImpl.class);


    @Inject
    private SwitchBillPaymentService switchBillPaymentService;

    @Inject
    private XUserService xUserService;

    @Inject
    private SwitchPaymentResponseTrackJobService switchPaymentResponseTrackJobService;

    @Override
    public Optional<SwitchPaymentResponseTrackJob>
    createSwitchPaymentTracker(String switchBillPaymentId) {

        LOGGER.debug("about to add a tracker for {} ", switchBillPaymentId);

        Optional<SwitchBillPayment> switchBillPayment =
                switchBillPaymentService.findByID(switchBillPaymentId);

        if(!switchBillPayment.isPresent()){
            return Optional.empty();
        }


        LOGGER.debug("about saving tracker information");
        SwitchPaymentResponseTrackJob saved = switchPaymentResponseTrackJobService
                .saveNew(SwitchPaymentResponseTrackJob.builder()
                        .switchBillPayment(switchBillPayment.get())
                        .status(AppConstant.NEW_ENTITY)
                        .retryCount(0)
                        //happen thirty minutes in the future
                        .triggerTime(ZonedDateTime.now().plusMinutes(5))
                        .build(),
                        xUserService.getSystemAsCurrentLoggedInUser());

        LOGGER.debug("finished saving tracker");
        return Optional.of(saved);
    }
}
