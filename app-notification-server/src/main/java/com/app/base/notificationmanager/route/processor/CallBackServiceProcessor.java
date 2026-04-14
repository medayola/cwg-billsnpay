package com.app.base.notificationmanager.route.processor;

import com.app.base.notificationmanager.exception.CallBackServiceOfflineException;
import com.app.base.notificationmanager.exception.InvalidServiceException;
import com.cwg.billsnpay.domain.Service;
import com.cwg.billsnpay.dto.api.CallBackRequestWrapperDto;
import com.cwg.billsnpay.dto.api.CallBackResponse;
import com.cwg.billsnpay.service.gen.ServiceService;
import com.cwg.billsnpay.service.main.XBillerServiceService;
import org.apache.camel.Exchange;
import org.apache.camel.Processor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import javax.inject.Inject;
import java.util.Optional;

/**
 * @author : Chukwudum Ekwueme
 * @email *: chidumekekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @date **: 9/12/17 5:04 PM
 * -------------------------------------------------------------
 */

@Component
public class CallBackServiceProcessor implements Processor {

    private static Logger LOGGER = LoggerFactory.getLogger(CallBackServiceProcessor.class);

    @Inject
    private XBillerServiceService xBillerServiceService;

    @Inject
    private ServiceService serviceService;

    public final static String ORIGINAL_CALL_BACK_REQUEST = "original.callback.request";


    @Override
    public void process(Exchange exchange) throws Exception {

        LOGGER.debug("about sending call back to registered call back api");

        CallBackRequestWrapperDto callBackRequestWrapperDto =
                exchange.getIn().getBody(CallBackRequestWrapperDto.class);

        exchange.getIn().setHeader(ORIGINAL_CALL_BACK_REQUEST, callBackRequestWrapperDto);
        exchange.getOut().setHeader(ORIGINAL_CALL_BACK_REQUEST, callBackRequestWrapperDto);

        LOGGER.debug("found request {} ", callBackRequestWrapperDto);

        LOGGER.debug("find the call back service");

        Service foundService = serviceService.findByID(callBackRequestWrapperDto.getServiceId()).orElseThrow(() -> new
                InvalidServiceException("Invalid service exception"));

            Optional<CallBackResponse> callBackResponseOptional = xBillerServiceService
                    .sendCallBack(callBackRequestWrapperDto.getCallBackRequest(), foundService);

            if(callBackResponseOptional.isPresent()){

                LOGGER.debug("successfully sent call back ");
            }else{

                throw new CallBackServiceOfflineException("call back service is unavailable");
            }





    }
}
