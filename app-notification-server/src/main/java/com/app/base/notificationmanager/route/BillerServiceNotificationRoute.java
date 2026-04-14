package com.app.base.notificationmanager.route;

import com.app.base.notificationmanager.route.processor.AbstractRouteBuilder;
import com.app.base.notificationmanager.route.processor.BillerServiceOfflineNotificationProcessor;
import com.app.base.notificationmanager.route.processor.OfflineServiceNotificationVerificationProcessor;
import org.springframework.stereotype.Component;

import javax.inject.Inject;

/**
 * @author : Chukwudum Ekwueme
 * @email *: chidumekekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @date **: 11/17/17 10:47 AM
 * -------------------------------------------------------------
 */

@Component
public class BillerServiceNotificationRoute extends AbstractRouteBuilder {


    @Inject
    private BillerServiceOfflineNotificationProcessor billerServiceOfflineNotificationProcessor;

    @Inject
    private OfflineServiceNotificationVerificationProcessor offlineServiceNotificationVerificationProcessor;

    @Override
    public void configure() throws Exception {

        from("quartz2://com.app.base/offline.service.jobs?cron=0+0/9+*+*+*+?")
                .routeId("com.app.base.offline.service")
                    .process(billerServiceOfflineNotificationProcessor)
                        .split(body())
                            .process(offlineServiceNotificationVerificationProcessor);

    }
}
