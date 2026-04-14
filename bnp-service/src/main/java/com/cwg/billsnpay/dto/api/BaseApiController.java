package com.cwg.billsnpay.dto.api;

import java.util.ArrayList;

/**
 * @author .: Chukwudum Ekwueme
 * @email ..: chidumekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @created : 03 14,2017 10:55 AM
 */
public abstract class BaseApiController {

    public static final String BASE_PATH = "/api/billsnpay/app";
    public static final String USER_DETAILS_PATH = "/user-details";

    protected ApiResponse createResponseObject(String requestedCommand){

        ApiResponse apiResponse = new ApiResponse();

        apiResponse.setRequestSuccessful(true);

        apiResponse.setRequestedCommand(requestedCommand);

        ArrayList<ApiError> apiErrors = new ArrayList<>();

        ArrayList<ApiWarning> apiWarnings = new ArrayList<>();



        apiResponse.setApiErrors(ApiErrors.builder().errorCount(apiErrors.size())
                .apiErrorList(apiErrors)
                .build());
        apiResponse.setApiWarnings(ApiWarnings.builder().warningCount(apiWarnings.size())
                .apiWarningList(apiWarnings)
                .build());


        return apiResponse;
    }


}
