package com.cwg.billsnpay.web.api;

import com.cwg.billsnpay.domain.BillTransaction;
import com.cwg.billsnpay.domain.xtras.AppUtil;
import com.cwg.billsnpay.dto.api.ApiError;
import com.cwg.billsnpay.dto.api.ApiResponse;
import com.cwg.billsnpay.dto.api.BaseApiController;
import com.cwg.billsnpay.dto.service.ServiceCallBackRequestDto;
import com.cwg.billsnpay.exception.ServiceTransactionCallBackException;
import com.cwg.billsnpay.service.gen.BillTransactionService;
import com.cwg.billsnpay.service.gen.ServiceService;
import com.cwg.billsnpay.service.main.XUserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import javax.inject.Inject;
import javax.validation.Valid;

/**
 * @author : Chukwudum Ekwueme
 * @email *: chidumekekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @date **: 11/13/17 11:10 AM
 * -------------------------------------------------------------
 */
@RestController
@RequestMapping("/api/service")
public class ServiceTransactionCallBackContoller extends BaseApiController {

    private static Logger LOGGER = LoggerFactory.getLogger(ServiceTransactionCallBackContoller.class);

    @Inject
    private BillTransactionService billTransactionService;

    @Inject
    private ServiceService serviceService;

    @Inject
    private XUserService xUserService;




    @RequestMapping(method = RequestMethod.POST, value = "/callback")
    public ApiResponse
    logServiceCallBackStatus(@RequestBody @Valid ServiceCallBackRequestDto serviceCallBackRequestDto){


        LOGGER.debug("about to process call back for the request {} ", serviceCallBackRequestDto.toString());
        boolean isSuccessful = false;


        ApiResponse apiResponse = createResponseObject("/callback");

        try{

            //in case of a transaction resend a new tran was generated and appended to the original tran ref, split tran ref

            String[] transactionReferenceSplit = serviceCallBackRequestDto.getTransactionReference().split(":");
            serviceCallBackRequestDto.setTransactionReference(transactionReferenceSplit[0]);

            //first find the transaction by the transaction reference
            LOGGER.debug("before finding bill reference {} ", serviceCallBackRequestDto.getTransactionReference());
            BillTransaction foundBillTransaction =
                    billTransactionService.getRepository()
                            .findBillTransactionByBillReference(serviceCallBackRequestDto.getTransactionReference())
                            .orElseThrow(() ->
                                    new ServiceTransactionCallBackException("Transaction reference '"
                                            +serviceCallBackRequestDto.getTransactionReference()+"' does not exist") );

            LOGGER.debug("after finding bill reference");
            //verify that bill is actually a service call and response has not been received from middleware
            if(foundBillTransaction.getExternalServiceRequestFlag() == null ||
                    !foundBillTransaction.getExternalServiceRequestFlag()){

                LOGGER.error("bill was not logged as an external bill reference transaction");

                throw new ServiceTransactionCallBackException("Invalid Transaction Reference");
            }

            //verify the hash
            //generate hash
            // sha 512(client id |amount| transactionref| client secret)

            LOGGER.debug("about finding bill service");
            com.cwg.billsnpay.domain.Service foundService =  serviceService.getRepository()
                    .findServiceByBill(foundBillTransaction.getBill()).orElseThrow(() ->
                            new ServiceTransactionCallBackException("Invalid Bill reference"));
            //

            //find
            //switchBillPaymentService.getRepository().findSwitchTransactionByBillRef(foundBillTransaction.getBillReference());


            //TODO: fix add amount
            String rawStringNoHash = foundService.getServiceClientID() + serviceCallBackRequestDto.getTransactionReference() +
                    foundService.getServerGeneratedKey();

            String calculatedHash = AppUtil.computeHash(rawStringNoHash);

           /* if(!calculatedHash.equalsIgnoreCase(serviceCallBackRequestDto.getRequestHash())){

                throw new ServiceTransactionCallBackException("Invalid transaction hash");
            }*/




            //update transaction with the current
            foundBillTransaction.setExternalServiceResponseStatus(serviceCallBackRequestDto.getTransactionStatus());
            foundBillTransaction.setExternalServiceResponseMessage(serviceCallBackRequestDto.getStatusMessage());

            try{

                LOGGER.debug("about updating transaction status");
                billTransactionService
                        .saveUpdate(foundBillTransaction, xUserService.getSystemAsCurrentLoggedInUser());

                LOGGER.debug("finished updating transaction status");
                isSuccessful = true;
                apiResponse.setRequestSuccessful(isSuccessful);

                apiResponse.setStatusCode(200);

            }catch (Exception e){
                LOGGER.error(e.getMessage());
                throw new ServiceTransactionCallBackException("unable to process call back at the moment");
            }

            LOGGER.debug("finished processing callback request");

        }catch (Exception e){


            LOGGER.error(e.getMessage());
            apiResponse.setRequestSuccessful(isSuccessful);
            apiResponse.setStatusCode(400);
            apiResponse.getApiErrors().addError(ApiError.builder()
                    .userMessage(e.getMessage())
                    .developerMessage(e.getMessage())
                    .errorCode("999")
                    .moreInfo("service call back was not successfully received")
                    .build());

        }

        apiResponse.setRequestSuccessful(isSuccessful);

        return apiResponse;

    }
}
