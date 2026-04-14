package com.cwg.billsnpay.web.controller;

import com.cwg.billsnpay.domain.BillDiscountSetting;
import com.cwg.billsnpay.domain.Service;
import com.cwg.billsnpay.domain.ServiceTemp;
import com.cwg.billsnpay.domain.xtras.AppConstant;
import com.cwg.billsnpay.dto.domain.ServicePredefinedInputDto;
import com.cwg.billsnpay.dto.service.AdhocServiceRequest;
import com.cwg.billsnpay.exception.BillerServiceOfflineException;
import com.cwg.billsnpay.service.gen.BillDiscountSettingService;
import com.cwg.billsnpay.service.gen.ServicePredefinedInputService;
import com.cwg.billsnpay.service.gen.ServiceService;
import com.cwg.billsnpay.service.gen.ServiceTempService;
import com.cwg.billsnpay.service.main.XBillTransactionService;
import com.cwg.billsnpay.service.main.XBillerServiceService;
import com.cwg.billsnpay.service.main.XPaymentService;
import com.google.gson.Gson;
import lombok.Data;
import org.primefaces.context.RequestContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import javax.faces.context.FacesContext;
import javax.inject.Inject;
import java.math.BigDecimal;
import java.util.*;

/**
 * @author : Chukwudum Ekwueme
 * @email *: chidumekekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @date **: 1/12/18 11:54 AM
 * -------------------------------------------------------------
 */
@Component
@Data
@Scope("view")
public class AirtimePurchaseController extends AbstractBaseBackingBean {

    private static final Logger LOGGER = LoggerFactory.getLogger(AirtimePurchaseController.class);

    private String phoneNumber;

    private String mobileServiceId;

    private String selectedIndex;

    private boolean openAirtimeDialogue;

    private BigDecimal amount = new BigDecimal(100);


    @Value("${mobile.service.mtn}")
    private String mtnServiceID;

    @Value("${mobile.service.glo}")
    private String gloServiceID;

    @Value("${mobile.service.etisalat}")
    private String etisalatServiceID;

    @Value("${mobile.service.airtel}")
    private String airtelServiceID;


    @Value("${mobile.data.service.mtn}")
    private String mtnDataServiceID;

    @Value("${mobile.data.service.glo}")
    private String gloDataServiceID;

    @Value("${mobile.data.service.etisalat}")
    private String etisalatDataServiceID;

    @Value("${mobile.data.service.airtel}")
    private String airtelDataServiceID;

    @Inject
    private XBillerServiceService xBillerServiceService;

    @Inject
    private ServiceService serviceService;

    @Inject
    private ServiceTempService serviceTempService;

    private String selectedServiceId;

    private HashMap<String,String> prefixMapping = new HashMap<>(), dataServiceMapping = new HashMap<>(),
            creditServiceMapping = new HashMap<>();


    private LinkedHashMap<String, String> requestTypeList = new LinkedHashMap<>();
    private List<ServicePredefinedInputDto> presetAmountInputs = new ArrayList<>();

    private String selectedRequestType;

    private String amountToBeCharged;

    private String amountDescription;


    @Value("${mobile.data.purchase.enabled}")
    private boolean mobileDataPurchaseEnabled;


    private String errorMsg;

    private boolean presetAmountInput;

    private static final String MOBILE_TOP_UP = "mobile-recharge";
    private static final String DATA_TOP_UP = "data-recharge";

    @Inject
    private ServicePredefinedInputService servicePredefinedInputService;

    @Inject private BillDiscountSettingService billDiscountSettingService;
    @Inject private XBillTransactionService xBillTransactionService;
    @Inject private XPaymentService xPaymentService;
    @Inject private Gson gson;


    private void calculateAmountToPay(){

        amountDescription = "";
        LOGGER.debug("about to calculate the amount that user will pay");

        LOGGER.debug("selected service id {} ", selectedServiceId);
        if(!StringUtils.isEmpty(selectedServiceId) ){

            LOGGER.debug("find the selected service");
            Optional<Service> foundService =  serviceService.findByID(selectedServiceId);

            if(foundService.isPresent()){

                List<BillDiscountSetting> billDiscountSettings = billDiscountSettingService.getRepository().findActiveDiscountByBill(foundService.get().getBill(),
                         true);

                LOGGER.debug("found a total of {} discounts ", billDiscountSettings.size());

                if(billDiscountSettings.size() > 0){

                    BillDiscountSetting activeDiscount = billDiscountSettings.get(0);

                    LOGGER.debug("amount selected {} ", amount);
                    //calculate the active discount in play

                    amountToBeCharged = AppConstant.decimalFormat.format(xBillTransactionService.getDiscountedAmount(activeDiscount, amount));

                    LOGGER.debug("amount to be charged calculated as {} ", amountToBeCharged);

                    //TODO: every thing is currently assumed to be naira need to change this in the future

                    amountDescription = "Discount of "+
                            AppConstant.decimalFormat.format(activeDiscount.getDiscountPercentage())+"% will be applied";

                  //  LOGGER.debug("using discounted fee to calculate the processing fee");


                }else {

                    amountToBeCharged = AppConstant.decimalFormat.format(amount);
                }

            }else{

                amountToBeCharged = AppConstant.decimalFormat.format(amount);
            }

        }else{

            amountToBeCharged = AppConstant.decimalFormat.format(amount);
        }


        amountToBeCharged = "₦" + amountToBeCharged;
    }

    public void calculateAmountPayable(){


        String value = FacesContext.getCurrentInstance().getExternalContext().getRequestParameterMap().get("x");
        if(!StringUtils.isEmpty(value)){
            LOGGER.debug("passed amount {} ", value);
            amount = new BigDecimal(value);
            calculateAmountToPay();
            RequestContext.getCurrentInstance().update("purchase-airtime-form:paymentSummary");
        }


    }


    public void resolveRequestTypeSelection(){

        presetAmountInput = false;
        errorMsg = "";

        LOGGER.debug("resolve type {} ", selectedRequestType);
        if(DATA_TOP_UP.equalsIgnoreCase(selectedRequestType)){

            presetAmountInput = false;
            if(selectedRequestType != null && selectedIndex != null){
                LOGGER.debug("input is complete and will now calculate the service fees");

                LOGGER.debug("selected index {} ", selectedIndex);

                //a back was pressed or mobile provider not currently selected
                if(StringUtils.isEmpty(selectedIndex) || selectedIndex.equalsIgnoreCase("0")){
                    return;
                }
                //amountSelectLabel
                //resolve the data service
                String dataServiceId = dataServiceMapping.get(selectedIndex);
                LOGGER.debug("this is the resolved data index {} ", dataServiceId);
                if(StringUtils.isEmpty(dataServiceId)){
                    errorMsg = "Can not purchase data for this network at the moment, please try again later";

                }else{
                    selectedServiceId = dataServiceId;

                    Optional<Service> foundService =  serviceService.findByID(selectedServiceId);
                    if(!foundService.isPresent()){
                        errorMsg = "Can not purchase data for this network at the moment, please try again later";
                    }else{

                        if(AppConstant.SERVICE_INPUT_SCHEME.FIXED
                                .equalsIgnoreCase(foundService.get().getServiceInputScheme().getId())){

                            LOGGER.debug("data preset amount configured");
                            presetAmountInput = true;

                            //get
                            presetAmountInputs = (ArrayList)
                                    servicePredefinedInputService.entities2DTOs(servicePredefinedInputService
                                            .getRepository().findByService(foundService.get()));

                        }else{

                            presetAmountInput = false;
                        }
                    }
                }

            }

            //from here we go with the service things here
        }else{

            selectedServiceId = creditServiceMapping.get(selectedIndex);
            presetAmountInput = false;
        }

        if(presetAmountInput){

            amount = new BigDecimal(100);
        }

        calculateAmountToPay();

        RequestContext.getCurrentInstance().update("purchase-airtime-form:errorMsg");
        RequestContext.getCurrentInstance().update("purchase-airtime-form:amountFieldWrapper");
        RequestContext.getCurrentInstance().execute("postUpdateRequestFunction(\""+presetAmountInput+"\")");

        RequestContext.getCurrentInstance().update("purchase-airtime-form:paymentSummary");




    }

    public void purchaseAirtime(){

        LOGGER.debug("about to purchase airtime");
        errorMsg = "";



        if(StringUtils.isEmpty(selectedIndex)){
            errorMsg = "Please select a network provider";
        }

        if(StringUtils.isEmpty(phoneNumber)){
            errorMsg = "Please enter phone number";
        }

        if(StringUtils.isEmpty(selectedIndex) || StringUtils.isEmpty(phoneNumber)){

            LOGGER.error("fill all required fields");
            //errorMsg = "fill all required fields";
            amount = new BigDecimal(100);
            phoneNumber = "";
            RequestContext.getCurrentInstance().update("purchase-airtime-form:errorMsg");

            return;
        }



        if(DATA_TOP_UP.equalsIgnoreCase(selectedRequestType)){
            selectedServiceId = dataServiceMapping.get(selectedIndex);
        }else{
            if(MTN.equalsIgnoreCase(selectedIndex)){
                selectedServiceId = mtnServiceID;
            }else if(GLO.equalsIgnoreCase(selectedIndex)){
                selectedServiceId = gloServiceID;
            }else if(ETISALAT.equalsIgnoreCase(selectedIndex)){
                selectedServiceId = etisalatServiceID;
            }else if(AIRTEL.equalsIgnoreCase(selectedIndex)){
                selectedServiceId = airtelServiceID;
            }

        }

        LOGGER.debug("validate that service is available");

        Optional<Service> foundService =  serviceService.findByID(selectedServiceId);


        if(!foundService.isPresent()){
            errorMsg = "Can not purchase airtime for this network at the moment, please try again later";
            LOGGER.error("I don't expect to see this, for some reason the service passed does not exist in the application, " +
                    "\n this could be a result of some sort of wrong configuration");

            RequestContext.getCurrentInstance().update("purchase-airtime-form:errorMsg");
            return;
        }



        BigDecimal minimumAmount = (new BigDecimal(1).compareTo(foundService.get().getMinimumAmount()) > 0)?
                new BigDecimal(1) : foundService.get().getMinimumAmount();

        if(amount == null || minimumAmount.compareTo(amount) > 0){

            LOGGER.error("amount not up to 100");
            errorMsg = "Minimum amount allowed is 100";
            RequestContext.getCurrentInstance().update("purchase-airtime-form:errorMsg");

            return;

        }



        try{

            //if(xBillerServiceService.getServiceStatus(foundService.get())){

                phoneNumber = phoneNumber.replaceAll(" ","");

                AdhocServiceRequest request =
                        AdhocServiceRequest.builder()
                                .customerUserId(phoneNumber)
                                .phoneNumber(phoneNumber)
                                .serviceId(selectedServiceId)
                                .build();


                ServiceTemp serviceTemp = serviceTempService.saveNew(ServiceTemp.builder()
                                .amount(amount)
                                .requestJson(new Gson().toJson(request))
                                .status(AppConstant.NEW_ENTITY)
                                .build(),
                        null);

                if(serviceTemp != null){

                    redirect("/app/pay.srf?requestType=service&directPay=true&requestId="+serviceTemp.getId());

                    return;
                }else{

                    errorMsg = "Please select a network provider";
                    LOGGER.error("Server error: unable to create service temp");
                    RequestContext.getCurrentInstance().update("purchase-airtime-form:errorMsg");
                }

            //}

        }catch (BillerServiceOfflineException e){

            LOGGER.error(e.getMessage());
            errorMsg = "Can not purchase airtime for this network at the moment, please try again later";
            LOGGER.debug("Service is offline.");
            RequestContext.getCurrentInstance().update("purchase-airtime-form:errorMsg");
            return;

        }


    }

    private static final String MTN = "1";
    private static final String GLO = "2";
    private static final String ETISALAT = "3";
    private static final String AIRTEL = "4";

    public void initHashMapping(){

        prefixMapping.put("0701", AIRTEL);
        prefixMapping.put("0703", MTN);
        prefixMapping.put("0705", GLO);
        prefixMapping.put("0706", MTN);
        prefixMapping.put("0708", AIRTEL);
        prefixMapping.put("0802", AIRTEL);
        prefixMapping.put("0803", MTN);
        prefixMapping.put("0805", GLO);
        prefixMapping.put("0806", MTN);
        prefixMapping.put("0807", GLO);
        prefixMapping.put("0808", AIRTEL);
        prefixMapping.put("0809", ETISALAT);
        prefixMapping.put("0810", MTN);
        prefixMapping.put("0811", GLO);
        prefixMapping.put("0812", AIRTEL);
        prefixMapping.put("0813", MTN);
        prefixMapping.put("0814", MTN);
        prefixMapping.put("0815", GLO);
        prefixMapping.put("0816", MTN);
        prefixMapping.put("0817", ETISALAT);
        prefixMapping.put("0818", ETISALAT);
        prefixMapping.put("0909", ETISALAT);
        prefixMapping.put("0908", ETISALAT);
        prefixMapping.put("0902", AIRTEL);
        prefixMapping.put("0903", MTN);
        prefixMapping.put("0905", GLO);
        prefixMapping.put("0906", MTN);
        prefixMapping.put("0907", AIRTEL);

        phoneNumber = null;
        selectedIndex = null;

        dataServiceMapping.put(GLO, gloDataServiceID);
        dataServiceMapping.put(MTN, mtnDataServiceID);
        dataServiceMapping.put(AIRTEL, airtelDataServiceID);
        dataServiceMapping.put(ETISALAT, etisalatDataServiceID);


        creditServiceMapping.put(GLO, gloServiceID);
        creditServiceMapping.put(MTN, mtnServiceID);
        creditServiceMapping.put(AIRTEL, airtelServiceID);
        creditServiceMapping.put(ETISALAT, etisalatServiceID);



        initRequestTypes();


      //  RequestContext.getCurrentInstance().update("purchase-airtime-form");

    }

    public void valuateProvider(){
        LOGGER.debug("about to valuate number {} ", phoneNumber);

        if(phoneNumber.length() >= 4){

            //check if the phone number is greater than 11 and the provider starts with either 234 / +234
            String prefix = phoneNumber.substring(0, 4);

            if(prefix.equalsIgnoreCase("2340")){
                phoneNumber =  phoneNumber.replaceFirst("2340", "0");
            }

            prefix = phoneNumber.substring(0, 3);

            if(prefix.equalsIgnoreCase("234")){
                phoneNumber =  phoneNumber.replaceFirst("234", "0");
            }

            if(phoneNumber.length() > 4){
                prefix = phoneNumber.substring(0, 5);
                if(prefix.equalsIgnoreCase("+2340")){
                    phoneNumber =  phoneNumber.replace("+2340","0");
                }
            }



            prefix = phoneNumber.substring(0, 4);
            if(prefix.equalsIgnoreCase("+234")){
                phoneNumber =  phoneNumber.replace("+234","0");
            }



            LOGGER.debug("phone number to be used {} ", phoneNumber);
            String networkPrefix = phoneNumber.substring(0, 4);
            LOGGER.debug("network prefix is {} ", networkPrefix);

            String resolvedProvider = "0";
            if(prefixMapping.containsKey(networkPrefix)){
                resolvedProvider = prefixMapping.get(networkPrefix);
            }



            resolveRequestTypeSelection();

            selectedIndex = resolvedProvider;
            RequestContext.getCurrentInstance().update("purchase-airtime-form:selectedIndex");

            RequestContext.getCurrentInstance().execute("selectNetwork('"+resolvedProvider+"');");

        }

    }

    private void initRequestTypes(){

        requestTypeList.put("Mobile Top up", MOBILE_TOP_UP);
        requestTypeList.put("Data Top up", DATA_TOP_UP);

        selectedRequestType = MOBILE_TOP_UP;

        calculateAmountToPay();
    }
}
