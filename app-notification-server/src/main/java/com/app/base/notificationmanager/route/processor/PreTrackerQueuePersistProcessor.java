package com.app.base.notificationmanager.route.processor;

import com.cwg.billsnpay.domain.SwitchPaymentResponseTrackJob;
import com.cwg.billsnpay.dto.domain.SwitchPaymentResponseTrackJobDto;
import com.cwg.billsnpay.service.gen.SwitchPaymentResponseTrackJobService;
import com.cwg.billsnpay.service.main.XUserService;
import org.apache.camel.Exchange;
import org.apache.camel.Processor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import javax.inject.Inject;
import javax.transaction.Transactional;
import java.util.Optional;

/**
 * @author .: Chukwudum Ekwueme
        * @email ..: chidumekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
* @created : 6/13/17 9:45 AM
        */

@Component
@Transactional
public class PreTrackerQueuePersistProcessor implements Processor {

    private static Logger LOGGER = LoggerFactory.getLogger(PreTrackerQueuePersistProcessor.class);

    @Inject
    private SwitchPaymentResponseTrackJobService switchPaymentResponseTrackJobService;

    @Inject
    private XUserService xUserService;

    @Override
    public void process(Exchange exchange) throws Exception {

        LOGGER.debug("updating the found track job dto to P");
        SwitchPaymentResponseTrackJobDto
                trackJobDto = exchange.getIn()
                .getBody(SwitchPaymentResponseTrackJobDto.class);

       Optional<SwitchPaymentResponseTrackJob> found =
               switchPaymentResponseTrackJobService.findByID(trackJobDto.getId());

        if(found.isPresent()){
            //update the status to processing
            found.get().setStatus('P');
            switchPaymentResponseTrackJobService
                    .saveUpdate(found.get(), xUserService.getSystemAsCurrentLoggedInUser());

            LOGGER.debug("status updated successfully");
        }

        trackJobDto.setStatus('P');
        exchange.getIn().setBody(trackJobDto);

    }
}
