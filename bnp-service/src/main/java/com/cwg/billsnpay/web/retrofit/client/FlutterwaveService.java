package com.cwg.billsnpay.web.retrofit.client;

import com.cwg.billsnpay.web.retrofit.client.dto.FlutterwaveRequeryV2Request;
import com.cwg.billsnpay.web.retrofit.client.dto.FlutterwaveRequeryV2Response;
import com.cwg.billsnpay.web.retrofit.client.dto.FlwV2Data;
import com.cwg.billsnpay.web.retrofit.client.httpclient.MessageProcessor;
import com.cwg.billsnpay.web.retrofit.client.httpclient.WebServiceResponse;
import com.google.gson.Gson;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.inject.Inject;

/**
 * @author : Chukwudum Ekwueme
 * @email *: chidumekekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @date **: 11/16/17 9:21 AM
 * -------------------------------------------------------------
 */

@Component
public class FlutterwaveService {

    private static Logger LOGGER = LoggerFactory.getLogger(FlutterwaveService.class);

    @Value("${rave.pay.base.url}")
    private String baseUrl;

    @Value("${rave.pay.client.secret}")
    private String flutterwaveSecretKey;

    private static final String FAILED = "02";

    @Inject
    private MessageProcessor messageProcessor;

    @Inject
    private Gson gson;


    public FlutterwaveRequeryV2Response requeryTransaction(String transactionReference){

        FlutterwaveRequeryV2Request objectRequest = FlutterwaveRequeryV2Request.builder()
                .SECKEY(flutterwaveSecretKey)
                .txref(transactionReference)
                .lastAttempt("1")
                .build();

        String request = gson.toJson(objectRequest);
        LOGGER.debug("request to be sent {} ", request);

        try{

            WebServiceResponse response = messageProcessor.callRestService(request,
                    baseUrl + FlutterwaveClient.GET_TRAN_STATUS_API_V2);

            if(response != null && response.getResponseMessage() != null){

               if(response.getResponseMessage().contains("[]")){

                   LOGGER.error("transaction was not successful");

                   FlutterwaveRequeryV2Response flutterwaveRequeryResponse = new FlutterwaveRequeryV2Response();
                   FlwV2Data data = new FlwV2Data();
                   data.setChargecode(FAILED);
                   flutterwaveRequeryResponse.setData(data);
                   return flutterwaveRequeryResponse;


               }else{

                   return gson.fromJson(response.getResponseMessage(),
                           FlutterwaveRequeryV2Response.class);

               }


            }



        }catch (Exception e){

            LOGGER.error(e.getMessage());
        }

         FlutterwaveRequeryV2Response flutterwaveRequeryResponse = new FlutterwaveRequeryV2Response();
        FlwV2Data data = new FlwV2Data();
        data.setChargecode(InterswitchService.ERROR_NO_RESPONSE);
        //flwMeta.setChargeResponse(InterswitchService.ERROR_NO_RESPONSE);
        flutterwaveRequeryResponse.setData(data);
        return flutterwaveRequeryResponse;
    }
/*

    public FlutterwaveRequeryV2Response requeryTransaction(String transactionReference){

        FlutterwaveClient client = ClientGenerator.createService(FlutterwaveClient.class, baseUrl);

        Call<FlutterwaveRequeryV2Response> requeryResponseCall =
                client.requeryTransaction(FlutterwaveRequeryV2Request.builder()
                        .SECKEY(flutterwaveSecretKey)
                        .txref(transactionReference)
                        .lastAttempt("1")
                        .build());

        try{

            Response<FlutterwaveRequeryV2Response> flutterwaveRequeryResponseResponse =
                    requeryResponseCall.execute();

            if(flutterwaveRequeryResponseResponse != null){

                if(flutterwaveRequeryResponseResponse.isSuccessful()){

                    LOGGER.debug("{} ", flutterwaveRequeryResponseResponse.message());
                    LOGGER.debug("flutterwave returned response response {}" , flutterwaveRequeryResponseResponse.body());

                    return flutterwaveRequeryResponseResponse.body();

                }else{


                    LOGGER.error("response not sucesssful");
                    LOGGER.error("error message {} " , flutterwaveRequeryResponseResponse.message());
                }
            }

        }catch (IOException e){

            e.printStackTrace();
            LOGGER.error(e.getMessage());
        }


        FlutterwaveRequeryV2Response flutterwaveRequeryResponse = new FlutterwaveRequeryV2Response();
        FlwV2Data data = new FlwV2Data();
        data.setChargecode(InterswitchService.ERROR_NO_RESPONSE);
        //flwMeta.setChargeResponse(InterswitchService.ERROR_NO_RESPONSE);
        flutterwaveRequeryResponse.setData(data);
        return flutterwaveRequeryResponse;

    }
*/
}
