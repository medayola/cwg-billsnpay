package com.cwg.billsnpay.web.retrofit.client;

import com.cwg.billsnpay.web.retrofit.client.dto.NibbsRequeryTranResponse;
import com.cwg.billsnpay.web.retrofit.client.dto.NibssGetTransactionStatusResponse;
import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Path;
import retrofit2.http.Query;

/**
 * @Author Josiah Adetayo
 * @Email j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * @Created January 1/14/2017 8:57 AM
 */
public interface NibssClient {
    String GET_TRAN_STATUS = "{url}";

    String GET_REQUERY_TRAN = "/api/v1/failedTrans";

    @GET(GET_TRAN_STATUS)
    Call<NibssGetTransactionStatusResponse> getTransactionStatus(@Path("url") String getTransactionStatusUrl,
                                                                 @Query("transaction_Id") String transactionId,
                                                                 @Query("nibssRef")String transactionReference,
                                                                 @Query("clientId") String clientId,
                                                                 @Query("hash") String hash);

    @GET(GET_REQUERY_TRAN)
    Call<NibbsRequeryTranResponse> requeryTransactionStatus(@Query("transactionId")String transactionId,
                                                            @Query("clientId") String clientId,
                                                            @Query("hash") String hash);
}
