package com.app.base.notificationmanager.route;

import com.app.base.notificationmanager.exception.CallBackServiceOfflineException;
import com.app.base.notificationmanager.route.processor.AbstractRouteBuilder;
import com.app.base.notificationmanager.route.processor.CallBackServiceProcessor;
import com.app.base.notificationmanager.util.MessagingConstant;
import com.cwg.billsnpay.dto.api.CallBackRequestWrapperDto;
import org.apache.camel.LoggingLevel;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import javax.inject.Inject;

/**
 * @author : Chukwudum Ekwueme
 * @email *: chidumekekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @date **: 9/12/17 4:52 PM
 * -------------------------------------------------------------
 */
@Component
public class ServiceCallbackRouteBuilder extends AbstractRouteBuilder {

    private final String SEDA_SAVE_CALL_BACK_REQUEST = "seda:save.service.call.back.request";

    @Inject
    private CallBackServiceProcessor callBackServiceProcessor;

    private static Logger LOGGER = LoggerFactory.getLogger(ServiceCallbackRouteBuilder.class);

    @Override
    public void configure() throws Exception {


        onException(CallBackServiceOfflineException.class)
                .handled(true)
                .maximumRedeliveries(1)
                .process(exchange -> {
                   CallBackRequestWrapperDto callBackRequestWrapperDto = (CallBackRequestWrapperDto)
                                    exchange.getIn().getHeader(CallBackServiceProcessor.ORIGINAL_CALL_BACK_REQUEST);

                   LOGGER.error("call back offline error, will requeue call to server ");
                   exchange.getIn().setBody(callBackRequestWrapperDto);
                   exchange.getOut().setBody(callBackRequestWrapperDto);
                })
                .to(SERVICE_CALL_BACK_QUEUE);


        from(MessagingConstant.DIRECT_SERVICE_CALL_BACK_END_POINT)
                .routeId("com.app.base.service.callback")
                    .wireTap(SEDA_SAVE_CALL_BACK_REQUEST)
                        .log(LoggingLevel.DEBUG,"###############################finished queuing call back request###############################")
                        .end();




        from(SEDA_SAVE_CALL_BACK_REQUEST)
                .routeId("com.app.base.service.save.service.to.queue")
                .log(LoggingLevel.DEBUG, "################## Sending service call back to queue ############################")
                .to(SERVICE_CALL_BACK_QUEUE);


        from(SERVICE_CALL_BACK_QUEUE)
                .log(LoggingLevel.DEBUG, "############### about performing service call back ###########################################")
                    .routeId("com.app.base.service.perform.service.callback")
                        .process(callBackServiceProcessor);

    }
}
