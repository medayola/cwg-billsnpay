package com.app.base.notificationmanager.route.processor;

import com.app.base.notificationmanager.util.MessagingConstant;
import com.cwg.billsnpay.domain.Biller;
import com.cwg.billsnpay.domain.SentNotification;
import com.cwg.billsnpay.domain.xtras.AppConstant;
import com.cwg.billsnpay.dto.domain.SentNotificationDto;
import com.cwg.billsnpay.service.gen.BillerService;
import com.cwg.billsnpay.service.gen.SentNotificationService;
import com.cwg.billsnpay.service.main.XUserService;
import org.apache.camel.Exchange;
import org.apache.camel.Processor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import javax.inject.Inject;
import java.time.ZonedDateTime;
import java.util.Optional;

/**
 * @author .: Chukwudum Ekwueme
 * @email ..: chidumekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @created : 02 09,2017 3:29 PM
 */
@Component
public class SentNotificationProcessor implements Processor {

    private static Logger LOGGER = LoggerFactory.getLogger(SentNotificationProcessor.class);

    @Inject
    private BillerService billerService;

    @Inject
    private XUserService xUserService;

    @Inject
    private SentNotificationService sentNotificationService;

    @Override
    public void process(Exchange exchange) throws Exception {

        SentNotificationDto sentNotificationDto = (SentNotificationDto)exchange.getIn().getHeader(MessagingConstant.HEADER_SENT_NOTIFICATION_OBJECT);

        if(sentNotificationDto != null){
            LOGGER.debug("about to save the sent notification {} ", sentNotificationDto);


            Optional<Biller> biller = billerService.findByID(sentNotificationDto.getBillerId());

            if(biller.isPresent()){

                LOGGER.debug("adding to the sent notification logs now");

                SentNotification sentNotification =

                        SentNotification.builder().statusDescription("Sent")
                                .timeSent(ZonedDateTime.now())
                                .biller(biller.get())
                                .message(sentNotificationDto.getMessage())
                                .messageType(sentNotificationDto.getMessageType())
                                .notificationPurpose(sentNotificationDto.getNotificationPurpose())
                                .notificationStatus("SUCCESS")
                                .recipientAddress(sentNotificationDto.getRecipientAddress())
                                .status(AppConstant.NEW_ENTITY).build();

                sentNotificationService.saveNew(sentNotification,xUserService.getSystemAsCurrentLoggedInUser() );

                LOGGER.debug("finished saving sent notification");
            }

        }

    }
}
