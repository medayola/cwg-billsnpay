package com.app.base.notificationmanager.route;

import com.app.base.notificationmanager.route.processor.AbstractRouteBuilder;
import com.app.base.notificationmanager.route.processor.SentNotificationProcessor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import javax.inject.Inject;

/**
 * @author .: Chukwudum Ekwueme
 * @email ..: chidumekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @created : 02 09,2017 3:38 PM
 */
@Component
public class NotificationLoggerRoute extends AbstractRouteBuilder {

    private static Logger LOGGER = LoggerFactory.getLogger(NotificationLoggerRoute.class);

    public static String SEDA_SAVE_SENT_NOTIFICAITON = "seda:save.sent.notification";

    @Inject
    private SentNotificationProcessor sentNotificationProcessor;

    @Override
    public void configure() throws Exception {

        from(SEDA_SAVE_SENT_NOTIFICAITON)
                .process(sentNotificationProcessor);
    }
}
