package com.cwg.billsnpay.web.retrofit.client;

import com.cwg.billsnpay.web.retrofit.client.dto.FlutterwaveRequeryV2Request;
import com.cwg.billsnpay.web.retrofit.client.dto.FlutterwaveRequeryV2Response;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.POST;

/**
 * @author : Chukwudum Ekwueme
 * @email *: chidumekekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @date **: 11/16/17 9:21 AM
 * -------------------------------------------------------------
 */

public interface FlutterwaveClient {


   // http://flw-pms-dev.eu-west-1.elasticbeanstalk.com/flwv3-pug/getpaidx/api/xrequery


    String GET_TRAN_STATUS_API_V2 = "/flwv3-pug/getpaidx/api/xrequery";

    /**
    @POST(GET_TRAN_STATUS_API)
    Call<FlutterwaveRequeryResponse> requeryTransaction(@Body FlutterwaveRequeryRequest flutterwaveRequeryRequest);
     **/

    @POST(GET_TRAN_STATUS_API_V2)
    Call<FlutterwaveRequeryV2Response>
    requeryTransaction(@Body FlutterwaveRequeryV2Request flutterwaveRequeryV2Request);



}
