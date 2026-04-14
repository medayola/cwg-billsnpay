package com.app.base.notificationmanager.route.processor;

import com.cwg.billsnpay.domain.SwitchPaymentResponseTrackJob;
import com.cwg.billsnpay.dto.domain.SwitchPaymentResponseTrackJobDto;
import com.cwg.billsnpay.service.gen.SwitchPaymentResponseTrackJobService;
import org.apache.camel.Exchange;
import org.apache.camel.Processor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;

import javax.inject.Inject;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * @author .: Chukwudum Ekwueme
 * @email ..: chidumekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @created : 6/12/17 5:46 PM
 */

@Component
public class SwitchPaymentTriggerGetProcessor  implements Processor{

    private static Logger LOGGER = LoggerFactory.getLogger(SwitchPaymentTriggerGetProcessor.class);

    private static int PAGE_SIZE = 100;

    @Inject
    private SwitchPaymentResponseTrackJobService switchPaymentResponseTrackJobService;

    @Override
    public void process(Exchange exchange) throws Exception {

       // LOGGER.debug("about to get all the payment triggers currently in the system");
        List<SwitchPaymentResponseTrackJobDto> switchPaymentResponseTrackJobs
                = new ArrayList<>();

        //LOGGER.debug("about to process the payment job tracker");

        int pageNumber = 0;

        while (true){

            Page<SwitchPaymentResponseTrackJob> foundPage = switchPaymentResponseTrackJobService.getRepository()
                    .findAllDueTriggers(ZonedDateTime.now(),
                            new PageRequest(pageNumber, PAGE_SIZE));

            if(foundPage.getTotalElements() > 0){
              //  LOGGER.debug("found a total of {} ", foundPage.getTotalElements());
                switchPaymentResponseTrackJobs.addAll(switchPaymentResponseTrackJobService
                        .entities2DTOs(foundPage.getContent()));
            }else break;

            if(!foundPage.hasNext()){
                break;
            }

        }

        exchange.getIn().setBody(switchPaymentResponseTrackJobs);
    }
}
