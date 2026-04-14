package com.cwg.billsnpay.web.retrofit.client;

import com.cwg.billsnpay.web.retrofit.client.dto.InterSwitchGetTranStatusResponse;
import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.Path;
import retrofit2.http.Query;

/**
 * @author .: Chukwudum Ekwueme
 * @email ..: chidumekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @created : 09 20,2016 12:36 PM
 */
public interface InterswitchClient {


    String GET_TRAN_STATUS = "{url}/api/v1/gettransaction.json";

    @GET(GET_TRAN_STATUS)
    Call<InterSwitchGetTranStatusResponse> getTransactionStatus(@Path("url") String getTransactionStatusUrl,
                                                                @Query("productid") String productId,
                                                                @Query("transactionreference")String transactionReference,
                                                                @Query("amount") String amount,
                                                                @Header("hash") String hash);


}
