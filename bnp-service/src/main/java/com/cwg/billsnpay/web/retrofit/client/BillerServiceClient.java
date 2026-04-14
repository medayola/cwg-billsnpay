package com.cwg.billsnpay.web.retrofit.client;

import com.cwg.billsnpay.dto.api.*;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.POST;
import retrofit2.http.Url;

/**
 * @author .: Chukwudum Ekwueme
 * @email ..: chidumekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @created : 6/8/17 2:15 PM
 */
public interface BillerServiceClient {


    @POST
    Call<GetUserInfoResponse> getUserInfo(@Url String url ,@Body GetUserInfoRequest getUserInfoRequest);


    @POST
    Call<Object> sendServiceCallBack(@Url String url, @Body CallBackRequest callBackRequest);


    @POST
    Call<ApiResponse> getServiceStatus(@Url String url, @Body GenericServiceRequestDto genericServiceRequestDto);


    @POST
    Call<ApiResponse> toggleServiceStatus(@Url String url, @Body GenericServiceRequestDto genericServiceRequestDto);


}
