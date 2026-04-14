package com.cwg.billsnpay.service.main.impl;

import com.cwg.billsnpay.domain.*;
import com.cwg.billsnpay.domain.xtras.AppConstant;
import com.cwg.billsnpay.domain.xtras.AppUtil;
import com.cwg.billsnpay.domain.xtras.ID;
import com.cwg.billsnpay.dto.api.*;
import com.cwg.billsnpay.dto.domain.BillDto;
import com.cwg.billsnpay.dto.domain.BillItemDto;
import com.cwg.billsnpay.dto.domain.ServicePredefinedInputDto;
import com.cwg.billsnpay.dto.service.BillerClientServiceWrapper;
import com.cwg.billsnpay.dto.service.CustomBillDto;
import com.cwg.billsnpay.dto.service.ServiceUiItem;
import com.cwg.billsnpay.exception.BillerServiceOfflineException;
import com.cwg.billsnpay.exception.IncompleteServiceDefinitionException;
import com.cwg.billsnpay.exception.ModelNotFoundException;
import com.cwg.billsnpay.exception.ServiceRemoteOperationException;
import com.cwg.billsnpay.security.domain.XCurrentAppUserDto;
import com.cwg.billsnpay.service.gen.*;
import com.cwg.billsnpay.service.main.XBillService;
import com.cwg.billsnpay.service.main.XBillerServiceService;
import com.cwg.billsnpay.service.main.XOfflineServiceNotificationJobService;
import com.cwg.billsnpay.service.main.XUserService;
import com.cwg.billsnpay.web.retrofit.client.BillerServiceClient;
import com.cwg.billsnpay.web.retrofit.client.util.ClientGenerator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestTemplate;
import retrofit2.Call;
import retrofit2.Response;

import javax.inject.Inject;
import java.math.BigDecimal;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;


/**
  @author .: Chukwudum Ekwueme
  @email ..: chidumekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
  @created : 5/30/17 2:05 PM

*/

@Transactional
@org.springframework.stereotype.Service
public class XBillerServiceServiceImpl implements XBillerServiceService {

    private static Logger LOGGER = LoggerFactory.getLogger(XBillerServiceServiceImpl.class);

    @Inject
    private ServiceService serviceService;

    @Inject
    private ServiceTypeService serviceTypeService;

    @Inject
    private AppFilePathService appFilePathService;

    @Inject
    private XBillService xBillService;

    @Inject
    private XOfflineServiceNotificationJobService xOfflineServiceNotificationJobService;

    @Inject
    private XUserService xUserService;

    @Value("${notification.server.url}")
    private String notificationServerUrl;

    private RestTemplate restTemplate;

    public XBillerServiceServiceImpl(RestTemplateBuilder restTemplateBuilder) {
        this.restTemplate = restTemplateBuilder.build();

    }


    @Override
    public List<Service> findServiceByBiller(Biller biller) {

        LOGGER.debug("about to find all services created by the biller {} ", biller.getId());
        return serviceService.getRepository().findByBillerId(biller);
    }

    @Override
    public ServiceUiItem convertServiceToUIItem(Service service){

        return ServiceUiItem.builder()
                .description((StringUtils.isEmpty(service.getDescription()))? service.getName() : service.getDescription())
                .icon(service.getAppFilePath().getBillerImagePath())
                .name(service.getName())
                .displayWidget(true)
                .id(service.getId())
                .widgetType(ServiceUiItem.UI_WIDGET_TYPE_SERVICE)
                .build();
    }
    @Override
    public List<ServiceUiItem> convertServiceListToUiItems(List<Service> services) {
        LOGGER.debug("about to convert service list to ui widget");

        List<ServiceUiItem> items = new ArrayList<>();
        int count = 0;
        for(Service service : services){

            if(count == 3){
                count = 0;

                items.add(ServiceUiItem.builder()
                        .widgetType(ServiceUiItem.UI_WIDGET_TYPE_PARTITION)
                        .displayWidget(false)
                        .build());
            }else{
                count ++;
            }

            items.add(convertServiceToUIItem(service));

        }
        return services.stream().map(this::convertServiceToUIItem).collect(Collectors.toList());
    }

    @Override
    public Optional<Service> generateServiceKey(Service service) {

        LOGGER.debug("generating service key parameters for service {} ", service.getId());

        String keySampleSpace = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789!@#$%^&*()_+";



        String serviceId = AppConstant.SERVICE_ID_PREFIX + ID.generateRandomCharacters(32, keySampleSpace);
        String serviceKey = AppConstant.SERVICE_SECRET_PREFIX + ID.generateRandomCharacters(32, keySampleSpace);

        LOGGER.debug("generated keys are {} , {} ", serviceId, serviceKey);

        service.setServerGeneratedKey(serviceKey);
        service.setServiceClientID(serviceId);

        try {

            LOGGER.debug("about to update service with new values");

            Service updated  = serviceService.saveUpdate(service, xUserService.getSystemAsCurrentLoggedInUser());


            LOGGER.debug("finished updating service with new keys");

            return  Optional.of(updated);

        }catch (Exception e){

            LOGGER.error(e.getMessage());
        }


        return Optional.empty();
    }

    @Override
    public Optional<Service> createAdhocService(Biller biller,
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
            throws ModelNotFoundException, IncompleteServiceDefinitionException{

        LOGGER.debug("about to create adhoc service");


        return createNewService(biller,
                AppConstant.ServiceType.ADHOC,
                serviceName,
                serviceDescription,
                "",
                fileName,
                fileType,
                null,
                null,
                maximumAmount,
                minimumAmount,
                serviceIdentifierName,
                null,
                callbackUrl,
                validationUrl,
                isCallBackRequired,
                null,
                serviceInputSchemeId,
                predefinedInputList,
                xCurrentAppUserDto);

    }

    @Inject
    private ServiceInputSchemeService serviceInputSchemeService;


    private Optional<Service> createNewService(Biller biller,
                                               String serviceTypeId,
                                               String serviceName,
                                               String serviceDescription,
                                               String usageTimeMeasurement,
                                               String fileName,
                                               String fileType,
                                               BigDecimal unitAmount,
                                               String unitDynamicJsonItems,
                                               BigDecimal maximumAmount,
                                               BigDecimal minimumAmount,
                                               String serviceIdentifierName,
                                               Bill linkedBill,
                                               String callbackUrl,
                                               String validationUrl,
                                               boolean isCallBackRequired,
                                               List<BillItemDto> items,
                                               String serviceInputSchemeId,
                                               List<ServicePredefinedInputDto> servicePredefinedInputDtoList,
                                               XCurrentAppUserDto xCurrentAppUserDto)
    throws ModelNotFoundException, IncompleteServiceDefinitionException{

        LOGGER.debug("about to create a new service for the biller {} ", biller.getName());


        ServiceInputScheme serviceInputScheme =
                serviceInputSchemeService.findByID(serviceInputSchemeId)
                        .orElseThrow(() -> new ModelNotFoundException("Invalid service input scheme selected"));

        LOGGER.debug("about validating input parameter type");
        //if it is fixed then user must provide at least one type of amount
        if(serviceInputScheme.getId().equals(AppConstant.SERVICE_INPUT_SCHEME.FIXED)){

            if(servicePredefinedInputDtoList == null){

                throw new IncompleteServiceDefinitionException("Invalid service definition, must specify at least one predefined input");

            }
            else if(servicePredefinedInputDtoList.size() < 1){

                throw new IncompleteServiceDefinitionException("Invalid service definition, must specify at least one predefined input");

            }
        }

        LOGGER.debug("finished validating the service input definition");

        if(serviceTypeId == null){
            throw new ModelNotFoundException("invalid service type");
        }

        //first get the type of service been created
        Optional<ServiceType> foundServiceType =
                serviceTypeService.findByID(serviceTypeId);

        if(!foundServiceType.isPresent()){

            LOGGER.error("invalid service type found");
            throw new ModelNotFoundException("invalid service type : " + serviceTypeId);
        }

        //begin validation of the service requirements by type
        if(AppConstant.ServiceType.ADHOC.equals(foundServiceType.get().getId())){

            LOGGER.debug("begin validation of adhoc service request");
            if(StringUtils.isEmpty(validationUrl)){
                throw new IncompleteServiceDefinitionException("Validation url required ");
            }

            items = new ArrayList<>();
            items.add(BillItemDto.builder()
                    .amount(new BigDecimal(0))
                    .name(AppConstant.AMOUNT)
                    .description("amount")
                    .build());
        }

        if(AppConstant.ServiceType.LINKED.equals(foundServiceType.get().getId())){

            LOGGER.debug("begin validation of adhoc service request");
            if(StringUtils.isEmpty(unitDynamicJsonItems)){
                throw new IncompleteServiceDefinitionException("invalid service definition, please specify unit item default amounts");
            }

            if(StringUtils.isEmpty(usageTimeMeasurement)){
                throw new IncompleteServiceDefinitionException("invalid service definition, please specify measurement for a unit payment");
            }


            if(linkedBill == null){
                throw new IncompleteServiceDefinitionException("Linked bill cannot be empty for a linked bill");
            }

        }



        //create the file path for the bill icon
        AppFilePath serviceLogo;

        if(StringUtils.isEmpty(fileName) || StringUtils.isEmpty(fileType)){
            LOGGER.debug("file name is empty will use the default system service icon");
            //TODO: create a default service icon
            //gets the default service icon from the system
            //use the biller logo
            serviceLogo = biller.getAppFilePath();
        }else{

            LOGGER.debug("about to create a new file for the logo of the service");
            serviceLogo = appFilePathService.saveNew(AppFilePath.builder()
                    .fileName(fileName)
                    .fileType(fileType)
                    .status(AppConstant.NEW_ENTITY)
                    .build(),
                    xCurrentAppUserDto);
            LOGGER.debug("finished creating the logo file");
        }

        //create a hidden bill for the service
     Optional<Bill> serviceBill = xBillService.createBill(CustomBillDto.builder()
                .serviceBill(true)
                .billDto(BillDto
                        .builder()
                        .billerId(biller.getId())
                        .allowPartialPayment(false)
                        .billNotificationFrequency(1)
                        .notificationOffSet(3)
                        .currencyId(AppConstant.Currency.NAIRA)
                        .billCategoryId(AppConstant.BillCategory.OTHERS)
                        .billTypeId(AppConstant.BillType.DYNAMIC)
                        .name(serviceName)
                        .recurrentFlag(false)
                        .processingFeeBurdenBearerTypeId(AppConstant.ProcessingFeeBurdenBearerType.BILLER)
                        .build())
                .billItemDto(items)
                .minimumPercentageForFirstInstallment(0)
                .smsNotificationEnabled(true)
                .notificationOffset(3)
                .chargeDto(new ArrayList<>())
                .build(), xCurrentAppUserDto);


        Service service = Service.builder()
                .appFilePath(serviceLogo)
                .description(serviceDescription)
                .name(serviceName)
                .unitAmount(unitAmount)
                .serviceIdentifierName(serviceIdentifierName)
                .maximumAmount(maximumAmount)
                .minimumAmount(minimumAmount)
                .usageTimeMeasurement(usageTimeMeasurement)
                .checkStatusUrl(AppConstant.BILLS_N_PAY_DEFAULT_SERVICE_URL)
                .serviceType(foundServiceType.get())
                .unitDynamicItemJson(unitDynamicJsonItems)
                .linkedBill(linkedBill)
                .serviceInputScheme(serviceInputScheme)
                .status(AppConstant.NEW_ENTITY)
                .callBackUrl(callbackUrl)
                .manualReceiptRequired((isCallBackRequired) ? "N" : "Y")
               // .serverGeneratedKey(ID.generateRandomCharacters(16))
                .validationUrl(validationUrl)
                .bill(serviceBill.get())
                .build();

        service = serviceService.saveNew(service, xCurrentAppUserDto);


        //if it is fixed define the fixed inputs in the database
        if(AppConstant.SERVICE_INPUT_SCHEME.FIXED.equals(serviceInputSchemeId)){

            List<ServicePredefinedInput> predefinedInputList =
                    new ArrayList<>();

            for(ServicePredefinedInputDto dto: servicePredefinedInputDtoList){
                predefinedInputList.add(ServicePredefinedInput.builder()
                        .amount(dto.getAmount())
                        .amountDescription(dto.getAmountDescription())
                        .status(AppConstant.NEW_ENTITY)
                        .service(service)
                        .build());
            }

            LOGGER.debug("saving the predefined input list");
            servicePredefinedInputService.saveNew(predefinedInputList, xCurrentAppUserDto);
            LOGGER.debug("finished saving the predefined list in the database");
        }


        return Optional.of(service);
    }

    @Inject private ServicePredefinedInputService servicePredefinedInputService;

    @Override
    public void addCallBackMessageToQueue(CallBackRequest callBackRequest , Service service){

        LOGGER.debug("sending the callback request for queuing immediately {} ", callBackRequest);


        String url = String.format(notificationServerUrl + "/api/v1/route-manager/sendCallback");

        CallBackRequestWrapperDto callBackRequestWrapperDto =
                CallBackRequestWrapperDto.builder()
                        .callBackRequest(callBackRequest)
                        .serviceId(service.getId())
                        .build();

        try{
            GenericResponseDto responseDto =
                    restTemplate.postForObject(url, callBackRequestWrapperDto, GenericResponseDto.class);

            if(responseDto != null){

                LOGGER.debug("status of callback for service is {} ", responseDto.getStatus());
                LOGGER.debug("finished sending service callback message to queue");

            }else{

                LOGGER.error("unable to send callback message this is a severe error, dont know what to do here, ill call my self again");

            }



        }catch (Exception e){

            LOGGER.error(e.getMessage());
        }

    }

    @Override
    public boolean toogleService(Service service) throws ServiceRemoteOperationException {

        try{

            if(AppConstant.BILLS_N_PAY_DEFAULT_SERVICE_URL
                    .equalsIgnoreCase(service.getRemoteControlUrl())){

                return true;
            }

            Optional<BillerClientServiceWrapper> wrapper = buildClient(service.getRemoteControlUrl());

            if(!wrapper.isPresent()){
                //log unable to build client
                throw new ServiceRemoteOperationException("unable to toggle service status");
            }

            BillerServiceClient client = wrapper.get().getBillerServiceClient();
            String path = wrapper.get().getPath();

            //TODO: send a
            Call<ApiResponse> call = client.toggleServiceStatus(path,GenericServiceRequestDto.builder()
                    .clientId(service.getServiceClientID())
                    .hash(AppUtil.computeHash(service.getServiceClientID() +
                            service.getServerGeneratedKey()))
                    .build());

            Response<ApiResponse> responseResponse = call.execute();

            if(responseResponse != null){

                if(responseResponse.isSuccessful()){

                    LOGGER.debug("returned response {}" , responseResponse.body());

                    return true;

                }
            }



        }catch (Exception e){

            LOGGER.error(e.getMessage());

        }
        return false;
    }

    @Override
    public boolean getServiceStatus(Service service) throws ServiceRemoteOperationException, BillerServiceOfflineException {

        try{


            LOGGER.debug("about to get service status");

            if(AppConstant.BILLS_N_PAY_DEFAULT_SERVICE_URL
                    .equalsIgnoreCase(service.getCheckStatusUrl())){

                return true;
            }

            Optional<BillerClientServiceWrapper> wrapper = buildClient(service.getCheckStatusUrl());


            if(!wrapper.isPresent()){
                //log unable to build client
                throw new ServiceRemoteOperationException("unable to get service status");
            }

            LOGGER.debug("status url is {} ", service.getCheckStatusUrl());

            BillerServiceClient client = wrapper.get().getBillerServiceClient();
            String path = wrapper.get().getPath();
            Call<ApiResponse> call = client.getServiceStatus(path,GenericServiceRequestDto.builder()
                    .clientId(service.getServiceClientID())
                    .hash("")
                    .build());

            LOGGER.debug("about calling service");
            Response<ApiResponse> responseResponse = call.execute();

            if(responseResponse != null){

                if(responseResponse.isSuccessful()){

                    LOGGER.error("returned response error {}  ", responseResponse.body().isRequestSuccessful());

                    if(responseResponse.body().isRequestSuccessful()){

                        LOGGER.debug("returned response {}" , responseResponse.body());

                        return true;

                    }else{

                        String errorMsg = "Service is currently offline";

                        //TODO: send mail to admin that service is down
                       ApiErrors errors = responseResponse.body().getApiErrors();
                       if(errors.getApiErrorList() != null || errors.getApiErrorList().size() > 0){

                           ApiError error = errors.getApiErrorList().get(0);
                           errorMsg = error.getUserMessage();
                       }

                            try{


                            }catch (Exception e){

                                LOGGER.error(e.getMessage());
                            }




                        throw new BillerServiceOfflineException(errorMsg);
                    }
                }

            }else {
                LOGGER.debug("response is null");
            }



        }catch (BillerServiceOfflineException e){

            throw  new BillerServiceOfflineException(e.getMessage());
        } catch (Exception e){

            LOGGER.error(e.getMessage());
        }

        throw new BillerServiceOfflineException("Unable to get service status");
    }

    @Override
    public Optional<CallBackResponse> sendCallBack(CallBackRequest callBackRequest, Service service) {


        LOGGER.debug("about to send a callback to service");
        try {

            if(AppConstant.BILLS_N_PAY_DEFAULT_SERVICE_URL
                    .equalsIgnoreCase(service.getCallBackUrl())){

                CallBackResponse response = CallBackResponse.builder()
                        .acknowledged(true)
                        .containsExtraReceiptData(false)
                        .build();

                return Optional.of(response);
            }

            Optional<BillerClientServiceWrapper> wrapper = buildClient(service.getCallBackUrl());

            if(!wrapper.isPresent()){
                //log unable to build client
                return Optional.empty();
            }

            BillerServiceClient client = wrapper.get().getBillerServiceClient();
            String path = wrapper.get().getPath();


            Call<Object> call = client.sendServiceCallBack(path,callBackRequest);

            Response<Object> responseResponse = call.execute();


            if(responseResponse != null){

                if(responseResponse.isSuccessful()){

                    LOGGER.debug("returned response {}" , responseResponse.body());

                    return Optional.of(CallBackResponse.builder()
                            .acknowledged(true).build());

                }
            }


        }catch (Exception e){

            LOGGER.error(e.getMessage());
            e.printStackTrace();
        }
        return Optional.empty();
    }



    private Optional<BillerClientServiceWrapper> buildClient(String stringUrl){

        try{

            URL url = new URL(stringUrl);
            String base = url.getProtocol() + "://" + url.getHost();


            String path = stringUrl.replace(base,"");
            if(!StringUtils.isEmpty(path)){
                if(path.charAt(0) == ':'){
                    String port  = path.substring(0, path.indexOf('/'));
                    path = path.replace(port, "");
                    base += port;
                }
            }

            LOGGER.debug("path {} ", path);
            LOGGER.debug("base {} ", base);

            BillerServiceClient client = ClientGenerator
                    .createService(BillerServiceClient.class, base);


            return Optional.of(BillerClientServiceWrapper
                    .builder()
                    .billerServiceClient(client)
                    .path(path)
                    .baseUrl(base)
                    .build()
                    );

        }catch (Exception e){

            LOGGER.error(e.getMessage());
        }


        return Optional.empty();
    }

    @Override
    public Optional<GetUserInfoResponse> getServiceUserInfo(Service service, String customerUserId) {

        LOGGER.debug("about to validate the customer User id {}  for service {} ", customerUserId, service.getName());

        try {

            LOGGER.debug("build the request");

           GetUserInfoRequest request = GetUserInfoRequest.builder()
                    .hash("hash")
                    .customerUserId(customerUserId)
                    .build();


            LOGGER.debug("validation url {} ", service.getValidationUrl());

            if(AppConstant.BILLS_N_PAY_DEFAULT_SERVICE_URL
                    .equalsIgnoreCase(service.getValidationUrl())){

                GetUserInfoResponse response =
                        GetUserInfoResponse.builder()
                                .validCustomer(true)
                                .customerUserId(customerUserId)
                                .customerAccountNameHeader("Source")
                                .customerAccountName("www.billsnpay.com")
                                .build();

                return Optional.of(response);
            }


            Optional<BillerClientServiceWrapper> wrapper = buildClient(service.getValidationUrl());

            if(!wrapper.isPresent()){
                //log unable to build client
                return Optional.empty();
            }

            BillerServiceClient client = wrapper.get().getBillerServiceClient();
            String baseUrl = wrapper.get().getBaseUrl();
            String path = wrapper.get().getPath();

            Call<GetUserInfoResponse> call = client.getUserInfo(path,request);

            Response<GetUserInfoResponse> getUserInfoResponseResponse = call.execute();

            if(getUserInfoResponseResponse != null){

                if(getUserInfoResponseResponse.isSuccessful()){

                    LOGGER.debug("returned response {}" , getUserInfoResponseResponse.body());

                    return Optional.of(getUserInfoResponseResponse.body());

                }
            }

        }catch (Exception e){

            e.printStackTrace();
            LOGGER.error(e.getMessage());
            return Optional.of(GetUserInfoResponse.builder()
                    .customerUserId(customerUserId)
                    .validCustomer(false)
                    .validationMessage("Service is currently unavailable")
                    .build());

        }

        return Optional.empty();
    }



}
