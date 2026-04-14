package com.cwg.billsnpay.service.main;

import com.cwg.billsnpay.domain.Biller;
import com.cwg.billsnpay.domain.Service;
import com.cwg.billsnpay.dto.api.CallBackRequest;
import com.cwg.billsnpay.dto.api.CallBackResponse;
import com.cwg.billsnpay.dto.api.GetUserInfoResponse;
import com.cwg.billsnpay.dto.domain.ServicePredefinedInputDto;
import com.cwg.billsnpay.dto.service.ServiceUiItem;
import com.cwg.billsnpay.exception.BillerServiceOfflineException;
import com.cwg.billsnpay.exception.IncompleteServiceDefinitionException;
import com.cwg.billsnpay.exception.ModelNotFoundException;
import com.cwg.billsnpay.exception.ServiceRemoteOperationException;
import com.cwg.billsnpay.security.domain.XCurrentAppUserDto;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;


/**
 *@author .: Chukwudum Ekwueme
  @email ..: chidumekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
  @created : 5/30/17 2:02 PM
  **/



public interface XBillerServiceService {

    List<Service> findServiceByBiller(Biller biller);

    ServiceUiItem convertServiceToUIItem(Service service);

    List<ServiceUiItem> convertServiceListToUiItems(List<Service> services);

    Optional<GetUserInfoResponse> getServiceUserInfo(Service service, String customerUserId);

    void addCallBackMessageToQueue(CallBackRequest callBackRequest , Service service);

    Optional<CallBackResponse> sendCallBack(CallBackRequest callBackRequest, Service service);

    boolean toogleService(Service service) throws ServiceRemoteOperationException;

    boolean getServiceStatus(Service service) throws ServiceRemoteOperationException, BillerServiceOfflineException;

    Optional<Service> createAdhocService(Biller biller,
                                         String serviceName,
                                         String serviceDescription,
                                         String fileName,
                                         String fileType,
                                         BigDecimal maximumAmount,
                                         BigDecimal minimumAmount,
                                         String serviceIdentifierName,
                                         String callbackUrl,
                                         String validationUrl,
                                         String serviceInputSchemeId,
                                         List<ServicePredefinedInputDto> predefinedInputList,
                                         boolean isCallBackRequired,
                                         XCurrentAppUserDto xCurrentAppUserDto)
            throws ModelNotFoundException, IncompleteServiceDefinitionException;


    Optional<Service> generateServiceKey(Service service);
}
