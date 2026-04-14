package com.app.base.notificationmanager.route.processor.mail;

import com.app.base.notificationmanager.util.MessagingConstant;
import com.cwg.billsnpay.dto.domain.SentNotificationDto;
import org.apache.camel.Exchange;
import org.apache.camel.Processor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * @author .: Chukwudum Ekwueme
 * @email ..: chidumekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @created : 02 09,2017 3:15 PM
 */

@Component
public class PreEmailSendProcessor implements Processor {

    private Logger LOGGER = LoggerFactory.getLogger(PreEmailSendProcessor.class);

    @Override
    public void process(Exchange exchange) throws Exception {
        SentNotificationDto sentNotificationDto =
                (SentNotificationDto) exchange.getIn().getHeader(MessagingConstant.HEADER_SENT_NOTIFICATION_OBJECT);

        if(sentNotificationDto != null){
            LOGGER.debug("updating the sent notification object that is going to be sent");

            String body = exchange.getIn().getBody(String.class);
            sentNotificationDto.setMessage(body);
            exchange.getOut().setBody(body);

            LOGGER.debug("updating the header with the newly saved object");

            exchange.getOut().setHeader(MessagingConstant.HEADER_SENT_NOTIFICATION_OBJECT, sentNotificationDto);
        }

    }
}
