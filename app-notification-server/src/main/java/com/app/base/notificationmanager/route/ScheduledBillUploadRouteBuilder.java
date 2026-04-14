package com.app.base.notificationmanager.route;

import com.app.base.notificationmanager.route.processor.AbstractRouteBuilder;
import com.app.base.notificationmanager.route.processor.ScheduledDonationProcessor;
import com.app.base.notificationmanager.route.processor.UploadScheduledBillsProcessor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.inject.Inject;

/**
 * @author .: Chukwudum Ekwueme
 * @email ..: chidumekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @created : 02 21,2017 12:28 PM
 */

@Component
public class ScheduledBillUploadRouteBuilder extends AbstractRouteBuilder {

    private static Logger LOGGER = LoggerFactory.getLogger(ScheduledBillUploadRouteBuilder.class);

    @Value("${cron.scheduled.bill.uploader}")
    private String scheduledBillUploaderCron;

    @Inject
    private ScheduledDonationProcessor scheduledDonationProcessor;

    @Inject
    private UploadScheduledBillsProcessor uploadScheduledBillsProcessor;

    @Override
    public void configure() throws Exception {

        from("quartz2://billsnpay/autoScheduledUpload?cron=" + scheduledBillUploaderCron)
                .routeId("auto.scheduled.bill.uploader")
                    .process(uploadScheduledBillsProcessor);

        from("quartz2://billsnpay/autoDonationScheduler?cron=" + scheduledBillUploaderCron)
        .routeId("scheduled.processor.route")
                .process(scheduledDonationProcessor);
    }
}
