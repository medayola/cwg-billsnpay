package com.app.base.notificationmanager.route.processor.notification;

import com.cwg.billsnpay.domain.NotificationJob;
import com.cwg.billsnpay.dto.domain.NotificationJobDto;
import com.cwg.billsnpay.service.gen.NotificationJobService;
import org.apache.camel.Body;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import javax.inject.Inject;

/**
 * @author .: Chukwudum Ekwueme
 * @email ..: chidumekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @created : 11 23,2016 12:52 PM
 */

@Component
public class PreNotificationConsumeBean {

    private static Logger LOGGER = LoggerFactory.getLogger(PreNotificationConsumeBean.class);

    @Inject
    private NotificationJobService notificationJobService;

    public NotificationJobDto getJob(@Body NotificationJob job){
        LOGGER.debug("im really pissed this is the job : {}", job);

        return notificationJobService.entity2DTO(job);
       // return job;
    }
}
