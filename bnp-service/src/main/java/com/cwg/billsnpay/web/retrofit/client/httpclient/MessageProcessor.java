package com.cwg.billsnpay.web.retrofit.client.httpclient;


import com.cwg.billsnpay.exception.ConnectionIOException;
import lombok.extern.slf4j.Slf4j;
import org.apache.http.HttpEntity;
import org.apache.http.HttpResponse;
import org.apache.http.client.HttpClient;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.HttpClientBuilder;
import org.apache.http.util.EntityUtils;
import org.springframework.stereotype.Service;

/**
 *
 * @author Clement Nosariemen Ojo
 * @email clement.ojo@live.com, clement.ojo@cwlgroup.com
 */
@Service
@Slf4j
public final class MessageProcessor {

    private MessageProcessor() {
    }




    public WebServiceResponse callRestService(String body, String url) throws Exception {

        WebServiceResponse httpResponse = new WebServiceResponse();

        StringEntity stringEntity = new StringEntity(body, "UTF-8");
        stringEntity.setChunked(false);

        // Request parameters and other properties.
        HttpPost httpPost = new HttpPost(url);
        httpPost.setEntity(stringEntity);

        httpPost.addHeader("Content-Type", "application/json");


        try{

            // Execute and get the response.
            HttpClient httpClient = HttpClientBuilder.create().build();

            HttpResponse response = httpClient.execute(httpPost);
            HttpEntity entity = response.getEntity();

            int statusCode = response.getStatusLine().getStatusCode();
            log.debug("executed HTTP request with response code : " + statusCode);


            httpResponse.setResponseCode(statusCode);

            String strResponse;

            if (entity != null) {
                strResponse = EntityUtils.toString(entity);
                httpResponse.setResponseMessage(strResponse);

                log.debug("response \n\n :  {}",
                        strResponse);

                return httpResponse;

            }else{

                log.debug("response is null");


                return httpResponse;
            }
        }catch (Exception e){

            log.error("could not process request error received is{} ",e.getMessage());
            throw new ConnectionIOException(e.getMessage());

        }
    }

}