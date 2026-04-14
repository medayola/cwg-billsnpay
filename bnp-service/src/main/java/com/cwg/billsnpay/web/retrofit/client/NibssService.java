package com.cwg.billsnpay.web.retrofit.client;

import com.cwg.billsnpay.domain.xtras.AppUtil;
import com.cwg.billsnpay.web.retrofit.client.dto.NibbsRequeryTranResponse;
import com.cwg.billsnpay.web.retrofit.client.dto.NibssGetTransactionStatusResponse;
import com.cwg.billsnpay.web.retrofit.client.util.ClientGenerator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import retrofit2.Call;
import retrofit2.Response;

import java.io.IOException;

/**
 * @Author Josiah Adetayo
 * @Email j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * @Created January 1/14/2017 8:53 AM
 */
@Component
public class NibssService {

    private static Logger LOGGER = LoggerFactory.getLogger(NibssService.class);

    public static String ERROR_NO_RESPONSE = "99999999999999999999999";


    @Value("${nibss.client.id}")
    private String nibssClientId;

    @Value("${nibss.client.secret}")
    private String nibssClientSecret;

    @Value("${nibss.get.transaction.status.base.url}")
    private String baseUrl;

    @Value("${nibss.get.transaction.status.api.url}")
    private String getTransactionUrl;

    public NibbsRequeryTranResponse requerTran(String transactionId){

        /**
         * MessageDigestGenerator
         .computeHash(switchBillPayment1.getSwitchTransactionId() + nibssRef
         + nibssClientId  + nibssClientSecret)
         */

        NibssClient client = ClientGenerator.createService(NibssClient.class, baseUrl);

        String hash = AppUtil.computeHash(transactionId + nibssClientId  + nibssClientSecret);

        Call<NibbsRequeryTranResponse> call =
                client.requeryTransactionStatus(transactionId,nibssClientId,hash);

        try{

            Response<NibbsRequeryTranResponse> response =  call.execute();

            if(response != null){

                if(response.isSuccessful()){

                    return response.body();

                }else{

                    LOGGER.error("error message {} " , response.message());
                }

            }

        }catch (Exception e){

            e.printStackTrace();
            LOGGER.error(e.getMessage());
        }

        NibbsRequeryTranResponse response = new NibbsRequeryTranResponse();

        response.setResponseCode(ERROR_NO_RESPONSE);
        return response;
    }

    public NibssGetTransactionStatusResponse getNibssTranStatus(String transactionId,
                                                                     String transactionReference,
                                                                     String clientId, String hash){

        NibssClient client = ClientGenerator.createService(NibssClient.class, baseUrl+"api/");

        Call<NibssGetTransactionStatusResponse> transactionStatusCall =
                client.getTransactionStatus(getTransactionUrl,transactionId, transactionReference, clientId, hash);

        LOGGER.debug("finished transaction status api call");

        try{

            Response<NibssGetTransactionStatusResponse> response = transactionStatusCall.execute();

            if(response != null){

                if(response.isSuccessful()){

                    return response.body();

                }else{

                    LOGGER.error("error message {} " , response.message());
                }
            }

        }catch (IOException e){

            LOGGER.error(e.getMessage());
        }

        NibssGetTransactionStatusResponse response = new NibssGetTransactionStatusResponse();

        response.setResponseCode(ERROR_NO_RESPONSE);
        return response;
    }
}
