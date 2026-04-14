package com.app.base.notificationmanager.route.processor;

import com.cwg.billsnpay.service.gen.OfflineServiceNotificationJobService;
import org.apache.camel.Exchange;
import org.apache.camel.Processor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import javax.inject.Inject;


/**
 * @author : Chukwudum Ekwueme
 * @email *: chidumekekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @date **: 11/17/17 10:48 AM
 * -------------------------------------------------------------
 */

@Component
public class BillerServiceOfflineNotificationProcessor  implements Processor {

    private static Logger LOGGER = LoggerFactory.getLogger(BillerServiceOfflineNotificationProcessor.class);

    @Inject
    private OfflineServiceNotificationJobService offlineServiceNotificationJobService;

    @Override
    public void process(Exchange exchange) throws Exception {

        LOGGER.debug("about to get all services that are currently offline");
        exchange.getOut().setBody(offlineServiceNotificationJobService.getRepository()
                .findAll());

        LOGGER.debug("sending all lists for processing");

    }
}
