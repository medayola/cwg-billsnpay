package com.cwg.billsnpay.web.controller;

import com.cwg.billsnpay.domain.*;
import com.cwg.billsnpay.domain.xtras.AppConstant;
import com.cwg.billsnpay.domain.xtras.EncDec;
import com.cwg.billsnpay.dto.domain.SwitchBillPaymentDto;
import com.cwg.billsnpay.dto.service.*;
import com.cwg.billsnpay.exception.ModelNotFoundException;
import com.cwg.billsnpay.service.gen.*;
import com.cwg.billsnpay.service.main.*;
import com.cwg.billsnpay.web.controller.vm.CustomPaymentMethodDto;
import com.cwg.billsnpay.web.controller.vm.FormField;
import com.cwg.billsnpay.web.controller.vm.PayViaQTellerVm;
import com.cwg.billsnpay.web.controller.vm.QuickTellerResponseDto;
import com.cwg.billsnpay.web.retrofit.client.FlutterwaveService;
import com.cwg.billsnpay.web.retrofit.client.InterswitchService;
import com.cwg.billsnpay.web.retrofit.client.NibssService;
import com.cwg.billsnpay.web.retrofit.client.dto.FlutterwaveRequeryV2Response;
import com.cwg.billsnpay.web.retrofit.client.dto.InterSwitchGetTranStatusResponse;
import com.cwg.billsnpay.web.retrofit.client.dto.NibssGetTransactionStatusResponse;
import com.cwg.billsnpay.web.util.*;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.google.gson.stream.MalformedJsonException;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import javax.faces.context.FacesContext;
import javax.inject.Inject;
import java.io.Serializable;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * @author : Clement Nosariemen Ojo
 * @email :: clement.ojo@live.com, clement.ojo@cwlgroup.com
 * @date ::: November 20, 2016  12:51 PM
 * -------------------------------------------------------------
 */
@Data
@Component
@Scope("view")
public class PayController extends AbstractBaseBackingBean implements Serializable {

    private static final long serialVersionUID = -2258540623587133630L;

    private static Logger LOGGER = LoggerFactory.getLogger(PayController.class);

    @Inject  private DonationTempService donationTempService;

    @Inject private ServiceTempService serviceTempService;

    // This will be replaced by the actual api call
    @Inject
    private XPaymentService xPaymentService;
    @Inject
    private PaymentProcessorPayLoadBuilder processorPayLoadBuilder;
    @Inject
    private QueryStringBuilderService queryStringBuilderService;
    @Inject
    private ChargeService chargeService;
    @Inject
    private EncDecService encDecService;

    @Getter@Setter
    private String directPay;

    @Getter@Setter
    private boolean isDonation;

    @Getter@Setter
    private boolean isService;

    @Inject
    private XDocumentGeneratorService xDocumentGeneratorService;

    @Inject private SwitchBillPaymentService switchBillPaymentService;


    @Inject
    private XUserService xUserService;

    @Inject private AppUserAddressService appUserAddressService;


    @Getter@Setter
    private String donorName;

    @Inject
    private XBillTransactionService xBillTransactionService;

    @Getter@Setter
    private String requestId;

    @Getter@Setter
    private String requestType;

    @Getter
    @Setter
    private Charge convenienceCharge;

    @Inject
    private InterswitchService interswitchService;

    @Inject
    private NibssService nibssService;

    @Inject
    private FlutterwaveService flutterwaveService;





    @Value("${interswitch.product.code}")
    private String interswitchProductCode;

    @Value("${nibss.product.code}")
    private String nibssProductCode;

    @Value("${interswitch.interswitch.mac.key}")
    private String interswitchMacKey;

    @Value("${nibss.client.id}")
    private String nibssClientId;

    @Value("${nibss.client.secret}")
    private String nibssClientSecret;

    @Getter@Setter
    @Value("${rave.pay.base.url}")
    private String flutterwaveBaseUrl;

    @Inject
    private Gson gson;

    @Value("${receipt.file.download.path}")
    String receiptFileDownloadPath;

    @Value("${biller.image.file.path}")
    String billerImageFilePath;


    private BillTransaction billTransaction;
    private CustomBillDtoWrapper customBillDtoWrapper;
    private PaymentReceiptDto paymentReceiptDto;
    private String pdfFileName;

    private String billRef;
    private PayViaQTellerVm payViaQTellerVm;
    private QuickTellerResponseDto quickTellerResponseDto;
    private String processorName;
    private Service selectedService;

    @Inject
    private XTransactionTrackService xTransactionTrackService;

    @Getter@Setter
    private BigDecimal donationAmount;

    @Getter@Setter
    private String donationRecipient;
    @Getter@Setter
    private String donorEmail;

    @Getter@Setter
    private DonationTemp donationTemp;

    @Getter@Setter
    private Currency paymentCurrency;

    @Inject
    private ServiceService serviceService;

    @Getter@Setter
    private Currency defaultSystemCurrency;


    private AdhocServiceRequest adhocServiceRequest;

    @Inject
    private CurrencyService currencyService;

    //this flag is needed when the amount charged for now is not naira
    //as I am hardcoding the system amount to naira, later will expand this to
    //fit every other scenario
    @Getter@Setter
    private boolean conversionNeeded;

    @Getter@Setter
    private CurrencyConversionRate rate;

    @Getter@Setter
    private BigDecimal convertedAmount;

    @Inject
    private CurrencyConversionRateService currencyConversionRateService;

    @Inject
    private BillTransactionService billTransactionService;
    private String paymentProcessorUrl;
    private String callBackUrl;
    private List<CustomPaymentMethodDto> customPaymentMethodDtoList;
    private CustomPaymentMethodDto selectedCustomPaymentMethodDto;
    private String paymentProcessorEndpointUrl;
    private List<FormField> formFields;
    private BigDecimal grandTotal;
    private BigDecimal originalCalculatedAmountPlusCharge;
    private String customerName;
    private String amount;
    private CustomPaymentMethodDto customPaymentMethodDto;
    private BigDecimal processingFee;

    @Inject
    private BillDiscountSettingService billDiscountSettingService;

    private BillDiscountSetting billDiscountSetting;

    private BigDecimal discountedAmount;
    private boolean discountActive;

    @Getter@Setter
    private FailedProcessorResponseDto failedProcessorResponseDto;

    //TODO: remove the activate
    public void setSelectedCustomPaymentDto(CustomPaymentMethodDto customPaymentMethodDto) {

        //this fixes the bug of adding the charges
        if(originalCalculatedAmountPlusCharge == null){

           originalCalculatedAmountPlusCharge = grandTotal;
        }

        processingFee = new BigDecimal(0);
        LOGGER.debug("setSelectedCustomPaymentDto called");
        this.customPaymentMethodDto = customPaymentMethodDto;

        LOGGER.debug("finished setting the selected custom payment dto");

        //currently only straight bills support burden type
        //have to acount for this on linked services
        if (!isDonation  && !isService && billTransaction.getBill().getProcessingFeeBurdenBearerType()
                .getId().equals(AppConstant.ProcessingFeeBurdenBearerType.CONSUMER)) {

            LOGGER.debug("burden type chosen is the consumer, calculating the necessary charges");

            try {

                //calculate the processing fee if there was a discount or if not
                if(discountActive){

                    LOGGER.debug("using discounted fee to calculate the processing fee");
                    processingFee =
                            xPaymentService
                                    .getProcessingFeeOffset(customPaymentMethodDto.getId(),
                                            discountedAmount);

                }else{

                    LOGGER.debug("using the normal amount to calculate teh processing fee");
                    processingFee =
                            xPaymentService
                                    .getProcessingFeeOffset(customPaymentMethodDto.getId(),
                                            billTransaction.getAmountPayable());

                }


            } catch (Exception e) {
                LOGGER.error("failed calculating fee check set up for payment method with id {} ",
                        customPaymentMethodDto.getId());
            }


            LOGGER.debug("processing fee is {} ", processingFee);

            grandTotal = originalCalculatedAmountPlusCharge.add(processingFee);
            LOGGER.debug("new grand total is {} ", grandTotal);
        }

        if(conversionNeeded){

            convertedAmount = grandTotal.multiply(rate.getRate());

        }


        LOGGER.debug("calculate the payment charge based on the settings of consumer bill");
    }


    public void initFailedProcessorView(){

        LOGGER.debug("getting failure reason from session");
        try{

            Object object = getFromSession(PROCESSOR_FAILURE_REASON_KEY);
            if(object != null){

                failedProcessorResponseDto = (FailedProcessorResponseDto) object;
            }else{

                redirect("/");
            }

        }catch (Exception e){
            LOGGER.error(e.getMessage());
            failedProcessorResponseDto = FailedProcessorResponseDto
                    .builder()
                    .paymentDescription("Ooops Something terribly went wrong")
                    .failureReason("")
                    .retryUrl("/")
                    .build();
        }

        LOGGER.debug("failure reason {} ", failedProcessorResponseDto);

        if(StringUtils.isEmpty(failedProcessorResponseDto.getFailureReason())){
            failedProcessorResponseDto.setFailureReason("Unable to complete this transaction at the moment ");
        }
        //remove the session information
        addToSession(PROCESSOR_FAILURE_REASON_KEY, null);
    }

    /**
     *
     * on click pay on a payment processor
     * @return
     * @throws Exception
     */
    public String onSubmitPayViaQuickTeller() throws Exception {
        LOGGER.debug("passed in payment dto {} ", customPaymentMethodDto);
        selectedCustomPaymentMethodDto = customPaymentMethodDto;
        LOGGER.debug("Selected Payment Processor {} ", selectedCustomPaymentMethodDto.getName());

        // Generate the transaction ID
        String trans_id = xPaymentService.generateSwitchTransactionId();

        LOGGER.debug("transaction id is {} ", trans_id);

        if(isDonation || isService){

            LOGGER.debug("its a donation or service so the donation id or service temp id is the temp {} ", requestId);
           // trans_id = requestId;
            //update the corresponding temp with the correct transaction id
            if(isDonation){

                Optional<DonationTemp> foundDonationTemp =
                        donationTempService.findByID(requestId);

                if(!foundDonationTemp.isPresent()){
                    throw new ModelNotFoundException("Invalid donation temp id");
                }

                foundDonationTemp.get().setSwitchTransactionId(trans_id);
                donationTempService.saveUpdate(foundDonationTemp.get(),
                                 xUserService.getSystemAsCurrentLoggedInUser());

            }else if(isService){

                Optional<ServiceTemp> foundServiceTemp =
                        serviceTempService.findByID(requestId);

                if(!foundServiceTemp.isPresent()){
                    throw new ModelNotFoundException("Invalid service temp id");
                }

                foundServiceTemp.get().setSwitchTransactionId(trans_id);
                serviceTempService.saveUpdate(foundServiceTemp.get(),
                        xUserService.getSystemAsCurrentLoggedInUser());
            }
        }

        BigDecimal amount = grandTotal;

        //round up the amounts to two decimal places
        amount = amount.setScale(2, BigDecimal.ROUND_HALF_EVEN);

        LOGGER.debug("amount rounded down {} ", amount);


        String paymentProcName = selectedCustomPaymentMethodDto.getName();

        String selectedProcessorProductCode =
                ("interswitchProductCode".toLowerCase().contains(paymentProcName.toLowerCase()))
                ? interswitchProductCode :
                ("nibssProductCode".toLowerCase().contains(paymentProcName.toLowerCase()))
                        ? nibssProductCode :
                        ("RavePayCode".toLowerCase().contains(paymentProcName.toLowerCase()) ||
                                "FlutterwaveCode".toLowerCase().contains(paymentProcName.toLowerCase()) )?
                                paymentProcName.toLowerCase():

                        null;

        LOGGER.debug("Selected Product Code {} ", selectedProcessorProductCode);

        if (selectedProcessorProductCode == null) {
            addErrorMessage("The Selected Payment Method Processor is current unavailable to process your payment!");
            return "";
        }



        // Build the AbstractPayLoad
        AbstractPayloadDto abstractPayloadDto;

        //if it is a donation do this else
        if(isDonation || isService){
            LOGGER.debug("service | donation, building the abstract payload for a donation | service");

            abstractPayloadDto = AbstractPayloadDto.builder()
                    .transactionId(trans_id)
                    .productId(selectedProcessorProductCode) //6204
                    .paymentProcessorType(selectedCustomPaymentMethodDto.getName())
                    .payerEmail(donorEmail) // Will get this from the consumer details
                    .payerName((!StringUtils.isEmpty(donorName))? donorName : donorEmail ) // Will get this from the consumer details
                    .payerPhone((isDonation) ?  donationTemp.getPhoneNumber() : adhocServiceRequest.getPhoneNumber()) // Will get this from the consumer details
                    .paymentType(donorName) // Would get this from the Bill Name
                    .amount(amount)
                    .currency3LetterShortCode(paymentCurrency.getCode())
                    //hardcoded to naira
                    .currencyCode("566")
                    .callbackURL(selectedCustomPaymentMethodDto.getCallBackUrl()
                            + "?tn=" + EncDec.INSTANCE.encryptAndEncode(trans_id + ":" + amount + ":" + isDonation + ":" + isService ))
                    .build();


            //fix for null email and payer name
            if(abstractPayloadDto.getPayerEmail() == null){

                abstractPayloadDto.setPayerEmail((abstractPayloadDto.getPayerPhone() == null) ? abstractPayloadDto.getPayerPhone()
                : "info@billsnpay.com");
            }

            if(abstractPayloadDto.getPayerName() == null){

                abstractPayloadDto.setPayerName((abstractPayloadDto.getPayerPhone() == null) ? abstractPayloadDto.getPayerPhone()
                        : "info@billsnpay.com");
            }



            if(conversionNeeded){

                //sets the currency 3 letter code here
                abstractPayloadDto.setCurrency3LetterShortCode(paymentCurrency.getCode());
            }


        }else{

            abstractPayloadDto = AbstractPayloadDto.builder()
                    .transactionId(trans_id)
                    .productId(selectedProcessorProductCode) //6204
                    .paymentProcessorType(selectedCustomPaymentMethodDto.getName())
                    .payerEmail(billTransaction.getAppUser().getEmail()) // Will get this from the consumer details
                    .payerName(billTransaction.getAppUser().getAppUserDetail().getFirstName() + " " +
                            billTransaction.getAppUser().getAppUserDetail().getLastName()) // Will get this from the consumer details
                    .payerPhone(billTransaction.getAppUser().getAppUserDetail().getPhoneNumber()) // Will get this from the consumer details
                    .paymentType(billTransaction.getBill().getName()) // Would get this from the Bill Name
                    .amount(amount)
                    .currency3LetterShortCode(paymentCurrency.getCode())
                    .currencyCode("566")
                    .callbackURL(selectedCustomPaymentMethodDto.getCallBackUrl()
                            + "?tn=" + EncDec.INSTANCE.encryptAndEncode(trans_id + ":" + amount + ":" + isDonation + ":" + isService))
                    .build();



            if(conversionNeeded){


                abstractPayloadDto.setCurrency3LetterShortCode(paymentCurrency.getCode());
            }

        }


        LOGGER.debug("payload generated {} ", abstractPayloadDto);
        // Build the complete payload here
        formFields = processorPayLoadBuilder
                .buildFormFieldPayLoad(abstractPayloadDto);

        // Build a mapping of the processor url and formfields
        Map<String, List<FormField>> urlAndFieldsMap = new HashMap<>();
        urlAndFieldsMap.put(selectedCustomPaymentMethodDto.getPaymentProcessorUrl(),
                formFields);
        addToSession("formField", urlAndFieldsMap);

        //Create and store the Switch Selected and some neccessary details
        SwitchBillPaymentDto switchBillPaymentDto = SwitchBillPaymentDto.builder()
                .billTransactionRef((isDonation || isService)? trans_id : getBillRef()) // This will be gotten from the Bill Reference passed
                .paymentMethodId(selectedCustomPaymentMethodDto.getId())
                .requestSwitch(selectedCustomPaymentMethodDto.getName())
                .originalAmount(new DecimalFormat("#.00").format(amount))
                .switchTransactionId(trans_id)
                .build();


        // Save the SwitchBillPayment - I'm coming back
       Optional<SwitchBillPaymentDto> saved =
                xPaymentService.saveSwitchBillPaymentTransaction(switchBillPaymentDto, currentUser());


        //create a tracker to track the payment, this will be used by a scheduler to check
        //if the user completed his payment successfully and was able to get a receipt
        //will prevent issues pertaining to un generated receipt
        if(saved.isPresent()){
           LOGGER.debug("creating a transaction time tracker incase of failure");
            Optional<SwitchPaymentResponseTrackJob> tracker =
                    xTransactionTrackService.createSwitchPaymentTracker(saved.get().getId());

            if(tracker.isPresent()){
                LOGGER.debug("successfully created tracker");

            }else LOGGER.error("could not create tracker");

        }
        return PAYMENT_PROCESSOR;
    }

    private BigDecimal initDonationPayment(DonationTemp donationTemp){

        LOGGER.debug("donation item is present");

        // grandTotal = convenienceCharge.getAmount().add(donationTempOptional.get().getDonationAmount());
        BigDecimal currentTotal = donationTemp.getDonationAmount();
        donationAmount = donationTemp.getDonationAmount();
        donationRecipient = donationTemp.getBill().getName();
        donorEmail = donationTemp.getEmail();

        //get any existing bill discount settings
        billDiscountSetting = getBillDiscountSettings(donationTemp.getBill()).orElse(null);

        //attempt to find if the user was already in the system
        AppUser foundUser = xUserService.findByEmailOrPhoneNumber(donationTemp.getPhoneNumber(),
                donorEmail);

        initControllerUserData(foundUser);

        this.donationTemp = donationTemp;


        //get the currency from the donationtemp saved

        LOGGER.debug("finding the payment currency of the donation");
        paymentCurrency = (donationTemp.getCurrency() != null)? donationTemp.getCurrency() :
                currencyService.findByID(AppConstant.Currency.NAIRA).get();

        convenienceCharge = xBillTransactionService.getBillConvenienceCharge(donationTemp.getBill(),paymentCurrency);
        LOGGER.debug("found charge {} ", convenienceCharge.getAmount());

        return currentTotal;

    }

    private void initControllerUserData(AppUser foundUser){

        if(foundUser != null){
            donorName = foundUser.getAppUserDetail().getFirstName() + " "
                    + foundUser.getAppUserDetail().getLastName();
            return;

        }

        if(donationTemp == null){
            donorName = "";
            return;
        }

        if(!StringUtils.isEmpty(donationTemp.getFirstName()) ||
                !StringUtils.isEmpty(donationTemp.getLastName())  ){

            donorName = "";
            if(!StringUtils.isEmpty(donationTemp.getFirstName())) donorName = donorName + donationTemp.getFirstName();
            if(!StringUtils.isEmpty(donationTemp.getLastName())) donorName = donorName + donationTemp.getLastName();
        }

    }

    private BigDecimal initServicePayment(ServiceTemp serviceTemp){

        processingFee = new BigDecimal(0);

        adhocServiceRequest =
                new Gson().fromJson(serviceTemp.getRequestJson(), AdhocServiceRequest.class);

        LOGGER.debug("adhoc service request {} ", adhocServiceRequest);


        //get the service
        Optional<Service> service = serviceService.findByID(adhocServiceRequest.getServiceId());

        this.selectedService = service.get();
        BigDecimal currentTotal = serviceTemp.getAmount();
        donationAmount = serviceTemp.getAmount();
        donationRecipient = service.get().getBill().getName();
        donorEmail = adhocServiceRequest.getEmail();

        //get any existing bill discount settings
        billDiscountSetting = getBillDiscountSettings(service.get().getBill()).orElse(null);

        //attempt to find if the user was already in the system
        AppUser foundUser = xUserService.findByEmailOrPhoneNumber(adhocServiceRequest.getPhoneNumber(),
                donorEmail);

        initControllerUserData(foundUser);

        //TODO
        // this.donationTemp = donationTemp;


        //get the currency from the donationtemp saved

        LOGGER.debug("finding the payment currency of the donation");
        //hard coded naira for the main time
        //TODO : init currency here
        paymentCurrency = currencyService.findByID(AppConstant.Currency.NAIRA).get();

        convenienceCharge = xBillTransactionService.getBillConvenienceCharge(service.get().getBill(),paymentCurrency);
        LOGGER.debug("found charge {} ", convenienceCharge.getAmount());

        return currentTotal;
    }

    private Optional<BillDiscountSetting> getBillDiscountSettings(Bill bill){

        List<BillDiscountSetting> billDiscountSettingList =
                billDiscountSettingService.getRepository().findActiveDiscountByBill(bill, true);

        if(billDiscountSettingList.size() > 0){
            return Optional.of(billDiscountSettingList.get(0));
        }



        return Optional.empty();
    }
    /**
     * validate if the billref is ok otherwise throw him back
     */
    public void validateBillReferenceViewAction() {
        Gson gson = new Gson();

        BigDecimal currentTotal = new BigDecimal(0);

        //this is a very dangerous call
        defaultSystemCurrency = currencyService.findByID(AppConstant.Currency.NAIRA).get();

        //flag to account for donations
        isDonation = false;
        isService = false;


        if (billRef == null && requestId == null) {

            redirect("/");

        } else if(requestId != null){

            if(requestType != null && requestType.equals(AppConstant.REQUEST_TYPE_SERVICE)){

                LOGGER.debug("service requested");
                isService = true;

                Optional<ServiceTemp> serviceTempOptional =
                        serviceTempService.getRepository().findOneUnpaidService(requestId);

                if(serviceTempOptional.isPresent()){
                    currentTotal = initServicePayment(serviceTempOptional.get());


                }else{

                    LOGGER.error("invalid service id  {} ", requestId);
                    redirect("/");
                }

            }else{
                isDonation = true;
                Optional<DonationTemp> donationTempOptional =
                        donationTempService.getRepository().findOneUnpaidDonationTemp(requestId);

                if(donationTempOptional.isPresent()){

                    currentTotal = initDonationPayment(donationTempOptional.get());

                }else{

                    LOGGER.error("invalid temp donation id  {} ", requestId);
                    redirect("/");
                }

            }


        }else {


            Optional<BillTransaction> billTransactionOptional =
                    billTransactionService.getRepository().findBillTransactionByBillReference(billRef);


            if (billTransactionOptional.isPresent()) {

                billTransaction = billTransactionOptional.get();
                billDiscountSetting = getBillDiscountSettings(billTransactionOptional.get().getBill()).orElse(null);

                LOGGER.debug("finding bill transaction by it {}", billTransaction.getId());
                Optional<CustomBillDtoWrapper> customBillDtoWrapperOptional = xBillTransactionService
                        .findBillTransactionBreakdown(billTransaction.getId());

                if (customBillDtoWrapperOptional.isPresent())
                    customBillDtoWrapper = customBillDtoWrapperOptional.get();

                LOGGER.debug("getting the cwg charge for the transaction");
               // grandTotal = convenienceCharge.getAmount().add(billTransaction.getAmountPayable());
                currentTotal = billTransaction.getAmountPayable();

                //check if there is a dynamic currency then update using the dynamic currency instead
                //as that overrides what ever is used to pay

                if(billTransactionOptional.get().getDynamicCurrency() != null){
                    paymentCurrency = billTransactionOptional.get().getDynamicCurrency();
                    LOGGER.debug("setting payment currency to {} ", paymentCurrency.getName());

                }else{

                    paymentCurrency = (billTransactionOptional.get().getBill().getCurrency() != null)? billTransactionOptional.get().getBill().getCurrency()  :
                            currencyService.findByID(AppConstant.Currency.NAIRA).get();
                }

                convenienceCharge = xBillTransactionService.getBillConvenienceCharge(billTransactionOptional.get().getBill(),
                        paymentCurrency);
                LOGGER.debug("found charge {} ", convenienceCharge.getAmount());

            } else {

                LOGGER.error("invalid bill reference {} ", billRef);
                redirect("/");
            }


        }



        //if the payment currency is not equal to the hardcoded naira for now
        //use the enable conversion mode for this transaction
        if(!paymentCurrency.getId().equals(AppConstant.Currency.NAIRA)){
            LOGGER.debug("conversion mode is enabled as the payment currency is not equal to naira");
            conversionNeeded = true;

            //get the rate that applies to naira
            List<CurrencyConversionRate> foundRates = currencyConversionRateService.getRepository()
                    .findRatesByBaseIdAndTargetID(paymentCurrency.getId(), AppConstant.Currency.NAIRA);


            if(foundRates.size() < 1){
                LOGGER.debug("no conversion rate found, cannot service request");
                redirect("/");
                return;
            }

            //for now just using the first rate conversion in the database
            rate = foundRates.get(0);

            //recalculate convenience fee if it is not the same as current currency

            /*if(!convenienceCharge.getCurrency().getId().equals(paymentCurrency.getId())){

                LOGGER.debug("currency is not the same as the current payment currency");
                convenienceCharge.setCurrency(paymentCurrency);
                convenienceCharge.setAmount(rate.getRate().divide(convenienceCharge.getAmount()));

            }*/


        }

        //apply discount if it exists
        if(billDiscountSetting != null){
    /*        LOGGER.debug("discount settings exists will apply discount percentage");

            LOGGER.debug("current total before discount percentage is  {} ", currentTotal);
            BigDecimal calculatedDiscount = (billDiscountSetting.getDiscountPercentage().divide(new BigDecimal(100)))
                    .multiply(currentTotal);

            LOGGER.debug("calculated discount {} ", calculatedDiscount);
            BigDecimal discountedCurrentTotal = currentTotal.subtract(calculatedDiscount);
            LOGGER.debug("new amount with sub is {} ", discountedCurrentTotal);
            currentTotal = discountedCurrentTotal;

            LOGGER.debug("discounted total {} ", currentTotal);
            */

            currentTotal = xBillTransactionService.getDiscountedAmount(billDiscountSetting, currentTotal);

            //add the discounted amount

            discountedAmount = currentTotal;

            discountActive = true;
        }else{

            discountActive = false;
        }


        //calculate the grand total here to account for currency change
        grandTotal = currentTotal.add(convenienceCharge.getAmount());


        //http://stackoverflow.com/questions/17650419/unable-to-parse-json-array-using-gson
        // The following lines is simulating the exchange via API
        // Because of Type Casting problems, I converted the payment service response to
        // a JSON (toJson) and then converted it to the intended Object (fromJson)
        customPaymentMethodDtoList = gson.fromJson(
                gson.toJson(xPaymentService.getAllPaymentMethodSupportingCurrency(paymentCurrency.getId())),
                new TypeToken<List<CustomPaymentMethodDto>>() {
                }.getType());



        //check if there is a direct pay is activated , no need for selection will call methods for pay to pay directly
        if(!StringUtils.isEmpty(directPay) && "true".equalsIgnoreCase(directPay)){


            LOGGER.debug("direct pay selected will select one, and just pay");
            if(customPaymentMethodDtoList.size() > 0){
                LOGGER.debug("about setting the custom payment to the first payment in the list");
                setSelectedCustomPaymentDto(customPaymentMethodDtoList.get(0));

                LOGGER.debug("will perform pay action now");
                try{

                    onSubmitPayViaQuickTeller();
                    redirect(PAYMENT_PROCESSOR_URL);

                }catch (Exception e){
                    LOGGER.error(e.getMessage());
                }


            }
        }

    }

    public void computeProcessorRequestForViewAction() {

        try{
            Object fromSession = getFromSession("formField");

            if(fromSession == null){

                LOGGER.error("could not find payment parameters in the session, redirecting to the / page");
                redirect("/");
            }

            Map<String, List<FormField>> field = (Map<String, List<FormField>>) fromSession;

            for (String key : field.keySet()) {
                paymentProcessorUrl = key;
                formFields = (List<FormField>) field.get(key);
            }

            LOGGER.info("Payment ProcessorURL {}", paymentProcessorUrl);
            LOGGER.info("Payment FormField {}", formFields);

        }catch (Exception e){
            LOGGER.error("could not find payment parameters in the session, redirecting to the / page");
            LOGGER.error(e.getMessage());
            redirect("/");
        }

    }

    /**
     * call back url posted to on response from payment processor
     */
    public void processResponseFromPaymentProcessor() {

        LOGGER.debug("callback response start");

        FacesContext facesContext = FacesContext.getCurrentInstance();
        Map<String, String> parameterMap = facesContext.getExternalContext().getRequestParameterMap();

        LOGGER.debug("logging all returned parameters {} ", parameterMap);

        //internal transaction id sent out
        String switch_trans_id = parameterMap.get("tn"); //Get this from the switch response
        LOGGER.info("Retrieve the selected SwitchBillPayment {}", switch_trans_id);

        if (switch_trans_id == null) {
            LOGGER.error("invalid application call");
            redirect("/");
            return;
        }

        LOGGER.debug("decoding transaction id");
        switch_trans_id = EncDec.INSTANCE.decodeAndDecrypt(switch_trans_id);

        LOGGER.info("Retrieve the selected SwitchBillPayment {}", switch_trans_id);
        // Retrieve the actual transaction id
        String[] retValue = switch_trans_id.split(":");

        if (retValue.length < 4) {
            LOGGER.error("invalid application call, invalid reference decoded");
            redirect("/");
            return;
        }


        //String trans_id = parameterMap.get(retValue[0]);// Get the transaction id
        String trans_id = retValue[0] ;// Get the transaction id

        LOGGER.info("Retrieve the selected Transaction ID {}", trans_id);
        // Retrieve the paid amount
        String amount_paid = retValue[1];

        //get the isDonation flag
        boolean isDonation = Boolean.valueOf(retValue[2]);

        boolean isService = Boolean.valueOf(retValue[3]);


        //if any parameter is null redirect to home page
        if (amount_paid == null || trans_id == null) {

            LOGGER.error("invalid transaction");
            redirect("/");
            return;
        }

        DonationTemp donationTemp = null;
        ServiceTemp serviceTemp = null;
        AdhocServiceRequest adhocServiceRequest = null;

        //this is a donation leg, handling with this path
        if(isDonation){
            LOGGER.debug("donation call back called");

            String donationTempId = trans_id;

            Optional<DonationTemp> foundDonationTemp =
                    donationTempService.getRepository()
                            .findOneUnpaidDonationTempByTransaction(donationTempId);

            if(foundDonationTemp.isPresent()){

                donationTemp =  foundDonationTemp.get();
            }else{

                LOGGER.error("invalid transaction, temp donation id does not exist");
                redirect("/");
                return;
            }
        }

        if(isService){

            LOGGER.debug("service call back called");
            Optional<ServiceTemp> foundServiceTemp =
                    serviceTempService.getRepository()
                            .findOneUnpaidByTransaction(trans_id);


            if(foundServiceTemp.isPresent()){
                serviceTemp = foundServiceTemp.get();
                adhocServiceRequest = new Gson().fromJson(serviceTemp.getRequestJson(), AdhocServiceRequest.class);


            }else{

                LOGGER.error("invalid transaction, temp service does not exist");
                redirect("/");
                return;
            }
        }


        // Retrieve the selected SwitchBillPayment
        LOGGER.info("Retrieve the selected SwitchBillPayment {} amount {} ", trans_id, amount_paid);
        Optional<SwitchBillPaymentDto> switchBillPayment =
                xPaymentService.findSwitchBillPaymentByTransaction(trans_id);


        if (!switchBillPayment.isPresent()) {
            LOGGER.error("transaction not found in the system, thank u for trying to hack me");
            redirect("/");
            return;
        }


        String switchResponseParams = buildSwitchResponseJson(parameterMap);

        // update the SwitchBillDto Details
        SwitchBillPaymentDto switchBillPayment1 = switchBillPayment.get();

        switchBillPayment1.setSwitchResponse(switchResponseParams);

        //	String validateTransactionUrl =


        String strippedAmount = amount_paid.replace(".", "");

        LOGGER.debug("amount paid is {} ", strippedAmount);


        LOGGER.debug("about to validate switch call back");

       SwitchResponseDto switchResponseDto = selectSwitchResponseStrategy(switchBillPayment1,
                strippedAmount,
                switchBillPayment1.getRequestSwitch(),
                parameterMap);


        LOGGER.debug("check if the response was successful");

        BillTransaction transactionTopost;

        if (switchResponseDto.isSuccessful()) {

            LOGGER.debug("payment successfull");

            PaymentReceiptDto receiptDto;

            if (isDonation) {

                LOGGER.debug("forwarding to donation handler");

                switchBillPayment1.setTransactionStatus("SUCCESSFUL");

                receiptDto = xPaymentService.processAndSaveSuccessfulSwitchResponse(
                        switchBillPayment1,
                        amount_paid,
                        donationTemp, currentUser());
                addToSession("receipt", receiptDto);


              /*  bt = processAndSaveSuccessfulSwitchResponse(switchBillPayment1, switchBillPayment,
                        amount_paid, parameterMap, donationTemp);
*/
                addToSession(SHOW_FEEDBACK_KEY , true);

                if (receiptDto != null)
                    redirect("/app/pay/payment-receipt.srf?transactionId=" + receiptDto.getBillTransactionId());
                else
                    redirect("/");

            } else if(isService){

                //handle service successful callback
                LOGGER.debug("forwarding to successful service callback");
                receiptDto = xPaymentService.processAndSaveSuccessfulSwitchResponse(switchBillPayment1,
                        amount_paid, serviceTemp, currentUser());

                addToSession("receipt", receiptDto);
                addToSession(SHOW_FEEDBACK_KEY , true);

                if (receiptDto != null)
                    redirect("/app/pay/payment-receipt.srf?transactionId=" + receiptDto.getBillTransactionId());
                else
                    redirect("/");

            }else {

                //fix make sure payment has not already been logged in the system
                //causes double records on use refresh
                Optional<BillTransaction> billTransaction = xBillTransactionService
                        .findBillTransactionByRef(switchBillPayment.get().getBillTransactionRef());


                if (billTransaction.isPresent()) {

                    transactionTopost = billTransaction.get();

                    if (xPaymentService.hasPaymentBeenLogged(billTransaction.get())) {


                        LOGGER.debug("payment has already been logged redirectin to receipt page");
                        redirect("/app/pay/payment-receipt.srf?transactionId=" + billTransaction.get()
                                .getId());

                        addToSession(SHOW_FEEDBACK_KEY , true);

                    } else {


                        switchBillPayment1.setTransactionStatus("SUCCESSFUL");

                        receiptDto = xPaymentService.processAndSaveSuccessfulSwitchResponse(switchBillPayment1,
                                amount_paid, null, false, currentUser());
                        addToSession("receipt", receiptDto);


                        if (receiptDto != null){

                            redirect("/app/pay/payment-receipt.srf?transactionId=" + receiptDto.getBillTransactionId());

                            addToSession(SHOW_FEEDBACK_KEY , true);
                        }

                        else
                            redirect("/");
                        }

                } else {

                    addToSession(PROCESSOR_FAILURE_REASON_KEY,
                            FailedProcessorResponseDto.builder()
                                    .failureReason(switchResponseDto.getResponseDescription())
                                    .paymentDescription("Invalid Transaction")
                                    .retryUrl("/")
                                    .build());

                    redirect("/app/failed.srf");
                }


            }
        }else {

            LOGGER.debug("payment unsuccessful");
            //build the call back for failed response to try again

            String retryUrl = "/app/pay.srf?";
            String paymentDescription = "Failed to process your payment";

            LOGGER.debug("about composing the redirect url");
            if(isDonation){
                retryUrl = retryUrl + "requestId="+donationTemp.getId();
                paymentDescription = "Failed to process your donation for " +
                        donationTemp.getBill().getName();


            }else if(isService){

                retryUrl = retryUrl + "requestType=service&requestId="+serviceTemp.getId();

                Optional<Service> foundService =
                        serviceService.findByID(adhocServiceRequest.getServiceId());
                paymentDescription = "Failed to process your payment for " +
                        foundService.get().getName();

            }else{

                transactionTopost = xBillTransactionService
                        .findBillTransactionByRef(switchBillPayment.get().getBillTransactionRef()).get();

                retryUrl = retryUrl + "billRef=" + switchBillPayment.get().getBillTransactionRef();
                paymentDescription = "Failed to process your payment for  "+
                        transactionTopost.getBillName();
            }



            addToSession(PROCESSOR_FAILURE_REASON_KEY,
                    FailedProcessorResponseDto.builder()
                        .failureReason(switchResponseDto.getResponseDescription())
                            .paymentDescription(paymentDescription)
                            .retryUrl(retryUrl)
                            .build());

            redirect("/app/failed.srf");

        }


    }

    // This is a temporary measure. The Strategy Pattern will applied in a later version
    private SwitchResponseDto selectSwitchResponseStrategy(SwitchBillPaymentDto switchBillPayment1,
                                                           String strippedAmount,
                                                           String requestSwitch,
                                                           Map<String, String> parameterMap) {

        //TODO: find a better way to present this, added this flutterwave
        if("flutterwave".equals(requestSwitch.toLowerCase())){
            requestSwitch = "ravepay";
        }


        switch(requestSwitch.toLowerCase()) {
            case "interswitch": {

                LOGGER.debug("(Interswitch) Verifying switch payment status for {} ", requestSwitch);

                //ERROR_NO_RESPONSE
               boolean shouldCheckResponse = true;

                int MAX_RETRY = 3;
                int attempt = 0;

                InterSwitchGetTranStatusResponse interSwitchGetTranStatusResponse = null;
                while(shouldCheckResponse){

                    LOGGER.debug("attempting to connect with interswitch trial {} ", attempt );
                    interSwitchGetTranStatusResponse =
                            interswitchService
                                    .getInterswitchTranStatus(interswitchProductCode,
                                            switchBillPayment1.getSwitchTransactionId(),
                                            strippedAmount,
                                            MessageDigestGenerator
                                                    .computeHash(interswitchProductCode + switchBillPayment1.getSwitchTransactionId()
                                                            + interswitchMacKey));

                    //if no response continue
                    if(interSwitchGetTranStatusResponse.getResponseCode()
                            .equals(InterswitchService.ERROR_NO_RESPONSE)){

                        //increase the attempt here
                        if(attempt >= MAX_RETRY){
                            LOGGER.debug("max connection attempt reached");
                            break;
                        }
                        LOGGER.debug("will retry to get the transaction status from interswitch " +
                                "as previous attempt failed");
                        attempt ++;
                        continue;
                    }
                    LOGGER.debug("response was gotten will perform a break");
                    break;

                }


                return SwitchResponseDto.builder()
                        .responseDescription(interSwitchGetTranStatusResponse.getResponseDescription())
                        .isSuccessful(interSwitchGetTranStatusResponse.getResponseCode().equalsIgnoreCase("00"))
                        .switchName(requestSwitch)
                        .parsedResponse(interSwitchGetTranStatusResponse)
                        .build();

            }
            case "nibss": {


                // Retreive the nibssRef for NIBSS
                String nibssRef = parameterMap.get("nibssRef");

                // Check if the nibbsRef was found
                nibssRef = (nibssRef != null)?nibssRef:"";

                NibssGetTransactionStatusResponse nibssGetTransactionStatusResponse =
                        nibssService
                                .getNibssTranStatus(switchBillPayment1.getSwitchTransactionId(),
                                        nibssRef,
                                        nibssClientId,
                                        MessageDigestGenerator
                                                .computeHash(switchBillPayment1.getSwitchTransactionId() + nibssRef
                                                      + nibssClientId  + nibssClientSecret));

                LOGGER.debug("(Nibss) Verifying switch payment status for {} ", nibssGetTransactionStatusResponse);

                return SwitchResponseDto.builder()
                        .responseDescription(nibssGetTransactionStatusResponse.getResponseDesc())
                        .parsedResponse(nibssGetTransactionStatusResponse)
                        .isSuccessful(nibssGetTransactionStatusResponse.getResponseCode().equalsIgnoreCase("000"))
                        .switchName(requestSwitch)
                        .build();

            }

            case ("ravepay") : {

                LOGGER.debug("in the ravepay block");

                LOGGER.debug("about to parse response from ravepay");
                try{

                    //begin validation of response message
//                    RavePayDebitResponseDto ravePayDebitResponseDto = gson.fromJson(parameterMap.get("json_response"),
//                            RavePayDebitResponseDto.class);
//
//                    if(ravePayDebitResponseDto == null || ravePayDebitResponseDto.getStatus() == null){
//                        throw new MalformedJsonException("empty json response");
//                    }

                   // LOGGER.debug("finished parsing ravepay response");

                 //   LOGGER.debug("response {} ", ravePayDebitResponseDto.getStatus());

                    boolean isSuccessful = false;



                    FlutterwaveRequeryV2Response requeryResponse  =
                            flutterwaveService.requeryTransaction(switchBillPayment1.getSwitchTransactionId());


                    if(requeryResponse == null){
                        throw new MalformedJsonException("empty json response");
                    }

                    //check for

                    if(requeryResponse.getData() !=null &&
                            ("00".equalsIgnoreCase(requeryResponse.getData().getChargecode()) ||
                            "0".equalsIgnoreCase(requeryResponse.getData().getChargecode()))

                            &&

                            switchBillPayment1.getSwitchTransactionId()
                            .equalsIgnoreCase(requeryResponse.getData().getTxref())

                            && "successful".equalsIgnoreCase(requeryResponse.getData().getStatus())){

                        LOGGER.debug("verified payment successful");
                        isSuccessful = true;

                    }
                    //validating the ravepay response
         /*           if(ravePayDebitResponseDto.getStatus() != null){

                        LOGGER.debug("ravePayDebitResponseDto description : {} " , ravePayDebitResponseDto.getData()
                                .getFlwMeta().getVbvResponseMessage() );

                        if(ravePayDebitResponseDto.getStatus().equals("success") &&
                                ravePayDebitResponseDto.getData().getFlwMeta().getChargeResponse()
                                        .equals("00")){
                            //verify transaction in flutterwave also
                          //  isSuccessful = true;
                            FlutterwaveRequeryResponse requeryResponse  =
                                    flutterwaveService.requeryTransaction(switchBillPayment1.getSwitchTransactionId());


                            if(requeryResponse.getRequeryResponseData() !=null &&
                                    "00".equalsIgnoreCase(requeryResponse.getRequeryResponseData().getFlwMeta().getChargeResponse())
                                    && switchBillPayment1.getSwitchTransactionId()
                                    .equalsIgnoreCase(requeryResponse.getRequeryResponseData().getTx_ref())){
                                LOGGER.debug("verified payment successful");
                                isSuccessful = true;

                            }

                        }
                    }*/



                    return SwitchResponseDto.builder()
                            .isSuccessful(isSuccessful)
                            .switchName(requestSwitch)
                            .responseDescription((StringUtils.isEmpty(requeryResponse.getData().getVbvmessage()))?

                                    (StringUtils.isEmpty(requeryResponse.getData().getChargemessage())) ?
                                            "Transaction Failed" : requeryResponse.getData().getChargemessage()
                                            :
                                    requeryResponse.getData().getVbvmessage())
                            .parsedResponse(requeryResponse.getData())
                            .build();


                }catch (Exception e){

                    LOGGER.error(e.getMessage());

                    return SwitchResponseDto.builder()
                            .isSuccessful(false)
                            .switchName(requestSwitch)
                            .responseDescription("Transaction Failed")
                            .build();
                }


            }
        }
        return SwitchResponseDto.builder()
                .isSuccessful(false)
                .switchName(requestSwitch)
                .build();
    }


    private String buildSwitchResponseJson(Map<String, String> params) {
        StringBuilder toJsonStr = new StringBuilder("{\n");
        String quote = "\"";

        for (Map.Entry<String, String> map : params.entrySet()) {
            toJsonStr
                    .append(quote)
                    .append(map.getKey())
                    .append(quote)
                    .append(":")
                    .append(quote)
                    .append(map.getValue())
                    .append(quote)
                    .append(",\n");
        }
        toJsonStr.append("}");

        return toJsonStr.toString();
    }


}
