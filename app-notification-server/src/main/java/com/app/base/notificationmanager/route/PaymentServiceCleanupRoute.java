package com.app.base.notificationmanager.route;

import com.app.base.notificationmanager.route.processor.AbstractRouteBuilder;
import com.app.base.notificationmanager.route.processor.PaymentTrackerProcessor;
import com.app.base.notificationmanager.route.processor.PreTrackerQueuePersistProcessor;
import com.app.base.notificationmanager.route.processor.SwitchPaymentTriggerGetProcessor;
import com.cwg.billsnpay.domain.SwitchBillPayment;
import com.cwg.billsnpay.domain.SwitchPaymentResponseTrackJob;
import com.cwg.billsnpay.service.gen.SwitchBillPaymentService;
import com.cwg.billsnpay.service.main.XTransactionTrackService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import javax.inject.Inject;
import java.util.Optional;

/**
 * @author .: Chukwudum Ekwueme
 * @email ..: chidumekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @created : 6/12/17 5:34 PM
 *
 * this route is used to clean up all the common payment methods,
 * like receipt not being generated due to network problems or some such like services
 */

@Component
public class PaymentServiceCleanupRoute extends AbstractRouteBuilder {

    private static Logger LOGGER = LoggerFactory.getLogger(PaymentServiceCleanupRoute.class);

    protected String PAYMENT_TRACKER_JOB = "rabbitmq://" + rabbitmqHost + ":" + rabbitPort +
            "/payment.tracker.job" + QUEUE_APPENDER;

    private static String MANUAL_TRACKER_CREATOR = "seda:com.app.base.manual.tracker.creator";


    @Inject
    private SwitchBillPaymentService switchBillPaymentService;

    @Inject
    private SwitchPaymentTriggerGetProcessor switchPaymentTriggerGetProcessor;

    @Inject
    private PreTrackerQueuePersistProcessor preTrackerQueuePersistProcessor;

    @Inject
    private PaymentTrackerProcessor paymentTrackerProcessor;


    @Inject
    private XTransactionTrackService xTransactionTrackService;


    @Override
    public void configure() throws Exception {

        from("quartz2://billsnpay/paymentTrackerCron?cron=0+0/2+*+*+*+?")
                .routeId("payment-tracker-cron")
                    .process(switchPaymentTriggerGetProcessor)
                        .split(body())
                            .process(preTrackerQueuePersistProcessor)
                            .to(PAYMENT_TRACKER_JOB);


        from("netty4:tcp://localhost:9698?textline=true")
                .routeId("manual.tracker.creator")
                .wireTap(MANUAL_TRACKER_CREATOR)
                .end();

        from(MANUAL_TRACKER_CREATOR).process(exchange -> {

            String switchPaymentId = exchange.getIn().getBody(String.class);
            LOGGER.debug("found message body is : {} ", switchPaymentId );
            Optional<SwitchBillPayment> found = switchBillPaymentService.findByID(switchPaymentId);

            if(found.isPresent()){
                LOGGER.debug("valid payment will create a tracker");
                Optional<SwitchPaymentResponseTrackJob> tracker =
                        xTransactionTrackService.createSwitchPaymentTracker(found.get().getId());

                if(tracker.isPresent()){
                    LOGGER.debug("successfully created tracker");
                }else{
                    LOGGER.debug("unable to create tracker");
                }

            }else {

                LOGGER.error("invalid payment id");
            }

        });



       from(PAYMENT_TRACKER_JOB)
                .process(paymentTrackerProcessor);
    }
}
