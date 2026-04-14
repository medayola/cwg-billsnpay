package com.cwg.billsnpay.dto.service;

import com.cwg.billsnpay.web.retrofit.client.BillerServiceClient;
import lombok.Builder;
import lombok.Data;

import java.io.Serializable;

/**
 * @author .: Chukwudum Ekwueme
 * @email ..: chidumekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @created : 6/9/17 12:25 PM
 */

@Data
@Builder
public class BillerClientServiceWrapper implements Serializable {

    private BillerServiceClient billerServiceClient;

    private String path;

    private String baseUrl;
}
