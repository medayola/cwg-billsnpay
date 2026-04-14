package com.cwg.billsnpay.web.controller;

import com.cwg.billsnpay.domain.Biller;
import com.cwg.billsnpay.domain.Service;
import com.cwg.billsnpay.domain.ServicePredefinedInput;
import com.cwg.billsnpay.domain.ServiceTemp;
import com.cwg.billsnpay.domain.xtras.AppConstant;
import com.cwg.billsnpay.dto.api.GetUserInfoResponse;
import com.cwg.billsnpay.dto.service.AdhocServiceRequest;
import com.cwg.billsnpay.dto.service.ServiceUiItem;
import com.cwg.billsnpay.exception.BillerServiceOfflineException;
import com.cwg.billsnpay.service.gen.BillerService;
import com.cwg.billsnpay.service.gen.ServicePredefinedInputService;
import com.cwg.billsnpay.service.gen.ServiceService;
import com.cwg.billsnpay.service.gen.ServiceTempService;
import com.cwg.billsnpay.service.main.XBillerServiceService;
import com.cwg.billsnpay.service.main.XOfflineServiceNotificationJobService;
import com.google.gson.Gson;
import lombok.Getter;
import lombok.Setter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import javax.inject.Inject;
import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Optional;

/**
 * @author .: Chukwudum Ekwueme
 * @email ..: chidumekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @created : 6/6/17 1:49 PM
 */

@Component
@Scope("view")
public class CustomerServiceController extends AbstractBaseBackingBean{

    @Getter@Setter
    private String code;

    private static Logger LOGGER = LoggerFactory.getLogger(CustomerServiceController.class);

    @Getter@Setter
    private Biller biller;

    @Inject
    private ServiceTempService serviceTempService;

    @Getter@Setter
    private List<ServiceUiItem> services;

    @Getter@Setter
    private GetUserInfoResponse getUserInfoResponse;

    @Getter@Setter
    private BigDecimal amount;

    @Getter@Setter
    private boolean isPresetAmount;

    @Inject
    private BillerService billerService;

    @Inject
    private XBillerServiceService xBillerServiceService;

    @Inject
    private ServiceService serviceService;

    @Getter@Setter
    private String serviceId;

    @Getter@Setter
    private boolean customerValidated;
    @Getter@Setter
    private boolean validationError;
    @Getter@Setter
    private String errorDescription;

    @Getter@Setter
    private String customerUserId;

    @Getter@Setter
    private String email;

    @Getter@Setter
    private String phoneNumber;

    @Getter@Setter
    private Service service;

    @Getter@Setter
    private boolean showUserAccountInformation;

    @Getter@Setter
    private boolean showEmailInputField;

    private boolean serverAvailable;


    @Getter@Setter
    private String billerImageBackDrop;

    @Inject
    private XOfflineServiceNotificationJobService xOfflineServiceNotificationJobService;


    public void initPayService(){

        validationError = false;

        if(StringUtils.isEmpty(serviceId)){
            redirect("/");
            return;
        }

        customerValidated = false;

        Optional<Service> foundService =  serviceService.findByID(serviceId);
        if(!foundService.isPresent()){
            redirect("/");
            return;
        }
        service = foundService.get();

        LOGGER.debug("about to init the pay service controller for service {} ", service.getName());

        LOGGER.debug("check service status if the service is available ");

        serverAvailable = true;

        try{
            if(xBillerServiceService.getServiceStatus(service)){
               LOGGER.debug("service is currently online");
            }

        }catch (BillerServiceOfflineException b){

            validationError = true;
            errorDescription = "Service is currently unavailable";
            serverAvailable = false;

            LOGGER.debug("service offline saving a offline service monitor");
            xOfflineServiceNotificationJobService
                    .createOfflineServiceNotificationJob(service);
        }

    }

    public void pay(){
        LOGGER.debug("validate amount meets expected requirements for service");


        if(!isPresetAmount){

            LOGGER.debug("not a preset amount will validate input");
            if(amount.compareTo(service.getMinimumAmount()) < 0){

                LOGGER.error("amount does not meet the minimum standard");
                addErrorMessage("amount must not be less than " + service.getMinimumAmount());
                return;
            }

            if(service.getMaximumAmount().compareTo(new BigDecimal(0)) > 0 &&
                    amount.compareTo(service.getMaximumAmount()) > 0 ){

                LOGGER.error("amount does not meet the max standard");
                addErrorMessage("amount must not be greater than " + service.getMaximumAmount());
                return;
            }

        }

        //validated call persist and call the payment api
        AdhocServiceRequest request =
                AdhocServiceRequest.builder()
                        .email(email)
                        .customerUserId(getUserInfoResponse.getCustomerUserId())
                        .phoneNumber(phoneNumber)
                        .serviceId(service.getId())
                        .build();


        ServiceTemp serviceTemp = serviceTempService.saveNew(ServiceTemp.builder()
                .amount(amount)
                .requestJson(new Gson().toJson(request))
                .status(AppConstant.NEW_ENTITY)
                .build(),
                null);

        if(serviceTemp != null){

            redirect("/app/pay.srf?requestType=service&requestId="+serviceTemp.getId());

            return;
        }


        addErrorMessage("service unavailable");



    }


    @Inject
    private ServicePredefinedInputService servicePredefinedInputService;

    @Getter@Setter
    //private List<ServicePredefinedInputDto> presetInputs = new ArrayList<>();


    private LinkedHashMap<String, BigDecimal> presetInputs = new LinkedHashMap<>();

    @Getter@Setter
    private boolean predefinedAmounts;

    private void loadPresetInputs(){

        predefinedAmounts = false;

        //if the scheme is not null
        if(service.getServiceInputScheme() != null){

            if(AppConstant.SERVICE_INPUT_SCHEME.FIXED.equalsIgnoreCase(service.getServiceInputScheme().getId())){

                predefinedAmounts = true;
                LOGGER.debug("scheme is fixed, will load amount definitions from database");
                for(ServicePredefinedInput servicePredefinedInput : servicePredefinedInputService.getRepository().findByService(service)){

                    presetInputs.put(servicePredefinedInput.getAmountDescription(), servicePredefinedInput.getAmount());
                }
                /**
                presetInputs = (List<ServicePredefinedInputDto>) servicePredefinedInputService
                        .entities2DTOs(servicePredefinedInputService.getRepository().findByService(service));
                 **/

            }
        }

    }

    public void initCompleteServiceInput(){

        try{

            isPresetAmount = false;
            showEmailInputField = true;

            LOGGER.debug("about to init complete service input");
            Object serviceObject = getFromSession("service");
            Object validationResult = getFromSession("validationResult");

            if(validationResult == null || serviceObject == null){
                LOGGER.error("objects did not come back ");
                redirect("/");
                return;
            }

            service = (Service)serviceObject;
            getUserInfoResponse = (GetUserInfoResponse) validationResult;

            LOGGER.debug("service name {} ", service.getName());
            LOGGER.debug("get info {} ", getUserInfoResponse);



            if(getUserInfoResponse.getCustomerAccountName().equalsIgnoreCase("www.billsnpay.com") &&
                    getUserInfoResponse.getCustomerAccountNameHeader().equalsIgnoreCase("source")){

                showUserAccountInformation = false;

            }else showUserAccountInformation = true;


            LOGGER.debug("get minimum amount {} ", service.getMinimumAmount());
            LOGGER.debug("get maximum amount {} ", service.getMaximumAmount());

            //check if the key used was phone number or like phone number
            String stripped = service.getServiceIdentifierName().replace(" ", "");

            LOGGER.debug("stripped service id title is {} ", stripped);

            if(stripped != null && stripped.equalsIgnoreCase("phonenumber")){

                LOGGER.debug("phone number field is the key so setting the phone number to the default number used");
                phoneNumber = getUserInfoResponse.getCustomerUserId();

                //TODO: abstract this to a proper settings that you can choose if you want to show the email or not
                showEmailInputField = false;
            }

            amount = service.getMinimumAmount();
            //i.e only one amount can be paid
            if(service.getMinimumAmount()
                    .compareTo(service.getMaximumAmount()) == 0 &&
                    service.getMaximumAmount()
                            .compareTo(new BigDecimal(0)) > 0){

                LOGGER.debug("the amount is preset");
                isPresetAmount = true;
            }


        }catch (Exception e){

            LOGGER.error(e.getMessage());
            redirect("/");
        }


        //load preset inputs if fixed was selected as the service type
        loadPresetInputs();



    }

    public void validateUser(){

        if(!serverAvailable){
            addErrorMessage("Service is currently unavailable");
            return;
        }


        LOGGER.debug("about to validate user with info {} ", customerUserId);
        try{


           Optional<GetUserInfoResponse> response =
                   xBillerServiceService.getServiceUserInfo(service, customerUserId);

            LOGGER.debug("got the following response {} ", response);
            if(response.isPresent()){

                if(response.get().isValidCustomer()){
                    validationError = false;

                    addToSession("service", service);
                    addToSession("validationResult", response.get());

                    redirect("/service/complete-service-input.srf");

                }else{
                    validationError = true;
                    errorDescription = response.get().getValidationMessage();
                }
            }else{

                validationError = true;
                errorDescription = "Service is currently unavailable";
            }



        }catch (Exception e){

            LOGGER.error(e.getMessage());
            validationError = true;
            errorDescription = "Service is currently unavailable";
        }
    }

    public void initServiceController(){


        if(!StringUtils.isEmpty(code)){

            LOGGER.debug("about to init the customer service controller {} ", code);
            Optional<Biller> optional =
                    billerService.getRepository().findOneByShortName(code);

            if(!optional.isPresent()){
                LOGGER.error("code does not exist");
                redirect("/");
                return;
            }

            biller = optional.get();

            billerImageBackDrop = biller.getBillerBackDropPath();


                    List<Service> foundServices =
                    xBillerServiceService.findServiceByBiller(biller);

            LOGGER.debug("converting services to ui items");

            services =
                    xBillerServiceService
                            .convertServiceListToUiItems(foundServices);
        }else{

            Object object = getFromSession("searchQuery");
            addToSession("searchQuery", "");

            //initialize biller to dummy biller
            biller = Biller.builder()
                    .name("BillsnPay")
                    .description("Pay for your bills and services")
                    .build();

            //hardcoded backdrop for billsnpay biller
            billerImageBackDrop = "/resources/img/billnpayslider1.jpg";

            String searchQuery = null;
            try{
                searchQuery = (String)object;

            }catch (Exception e){

            }
            List<Service> foundServices;

            if(StringUtils.isEmpty(searchQuery)){

                //TODO: paginate this
                Page<Service> foundPage =
                        serviceService.getRepository().findAll(new PageRequest(0,50));

                foundServices = foundPage.getContent();
            }else{

                LOGGER.debug("about to search for {} ", searchQuery);

                Page<Service> foundPage =
                        serviceService.getRepository().findAllByNameLike("%"+searchQuery+"%", new PageRequest(0,50));
                foundServices = foundPage.getContent();


            }

            services =
                    xBillerServiceService
                            .convertServiceListToUiItems(foundServices);
        }



    }

}
