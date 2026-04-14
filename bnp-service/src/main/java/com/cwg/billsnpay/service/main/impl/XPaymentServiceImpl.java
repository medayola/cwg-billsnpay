package com.cwg.billsnpay.service.main.impl;

import com.cwg.billsnpay.domain.*;
import com.cwg.billsnpay.domain.Currency;
import com.cwg.billsnpay.domain.xtras.AppConstant;
import com.cwg.billsnpay.domain.xtras.AppUtil;
import com.cwg.billsnpay.dto.api.CallBackRequest;
import com.cwg.billsnpay.dto.api.CallBackResponse;
import com.cwg.billsnpay.dto.domain.BillTransactionDto;
import com.cwg.billsnpay.dto.domain.PaymentDto;
import com.cwg.billsnpay.dto.domain.SwitchBillPaymentDto;
import com.cwg.billsnpay.dto.service.*;
import com.cwg.billsnpay.exception.CurrencyConversionRateNotFoundException;
import com.cwg.billsnpay.security.domain.XCurrentAppUserDto;
import com.cwg.billsnpay.service.gen.*;
import com.cwg.billsnpay.service.main.*;
import com.google.gson.Gson;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import javax.inject.Inject;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @Author Josiah Adetayo
 * @Email j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * @Created November 11/18/2016 1:05 PM
 */
@Service
@Transactional
public class XPaymentServiceImpl implements com.cwg.billsnpay.service.main.XPaymentService {

    private static final Logger LOGGER = LoggerFactory.getLogger(XPaymentServiceImpl.class);

    @Inject private PaymentService paymentService;
    @Inject private BillTransactionService billTransactionService;
    @Inject private PaymentStatusService paymentStatusService;
    @Inject private PaymentMethodService paymentMethodService;
    @Inject private AppFilePathService appFilePathService;
    @Inject private SwitchBillPaymentService switchBillPaymentService;
    @Inject private XBillTransactionService xBillTransactionService;
    @Inject private XNotificationService xNotificationService;
    @Inject private XUserService xUserService;
    @Inject private BillerAdminService billerAdminService;
    @Inject private ChargeService chargeService;
    @Inject private DonationTempService donationTempService;
    @Inject private ServiceService serviceService;
    @Inject private ServiceTempService serviceTempService;
    @Inject private XDocumentGeneratorService xDocumentGeneratorService;
    @Inject private CustomBillCommissionSetupService customBillCommissionSetupService;
    @Inject private CustomBillConvenienceFeeService customBillConvenienceFeeService;
    @Value("${receipt.file.download.path}")
    private String receiptFileDownloadPath;
    @Value("${biller.image.file.path}")
    private String billerImageFilePath;

    @Inject private CurrencyConversionRateService currencyConversionRateService;

    @Inject private CurrencyService currencyService;

    @Inject private XBillerServiceService xBillerServiceService;
    @Inject private PaymentMethodSupportedCurrencyService paymentMethodSupportedCurrencyService;
    @Inject private BillDiscountSettingService billDiscountSettingService;

    //TODO: need to update to check partial
    @Override
    public boolean hasPaymentBeenLogged(BillTransaction billTransaction){
        List<Payment> payments =
                paymentService.getRepository()
                        .findByBillTransactionId(billTransaction);

       return (payments.size() > 0);
    }

    @Override
    public BigDecimal convertAmountToNaira(BigDecimal amount, Currency currency) throws CurrencyConversionRateNotFoundException {

        if(amount == null){
            return new BigDecimal(0);
        }

        List<CurrencyConversionRate> rates = currencyConversionRateService.getRepository().findRatesByBaseIdAndTargetID(currency.getId(),
                AppConstant.Currency.NAIRA);

        if(rates.size() < 1){

            LOGGER.error("unable to convert currency");
            throw new CurrencyConversionRateNotFoundException("No Conversion rate found for currency " + currency.getCode());
        }

        CurrencyConversionRate rate = rates.get(0);

        LOGGER.debug("using rate {} ", rate.getRate());

        return amount.multiply(rate.getRate());
    }

    @Override
    public BigDecimal calculateSwitchCharges(String paymentMethodId, BigDecimal amount) {

        BigDecimal processingFee = new BigDecimal(0);

        Optional<PaymentMethod> paymentMethod = paymentMethodService.findByID(paymentMethodId);

        if(paymentMethod.isPresent()){

            LOGGER.debug("calculating the processing fee for amount {} ", amount);

            BigDecimal processingFeePercentage = paymentMethod.get().getProcessingFeePercentage();
            BigDecimal processingFeeFixedAmount = paymentMethod.get().getProcessingFeeFlatRateAmount();
            BigDecimal processingFeeMaxCap = paymentMethod.get().getProcessingFeeMaximumCap();

            LOGGER.debug("processingFeePercentage {} , processingFeeFixedAmount {} , processingFeeMaxCap {} ",
                    processingFeePercentage, processingFeeFixedAmount, processingFeeMaxCap);

            processingFee = (processingFeePercentage
                    .divide(new BigDecimal(100), 4, BigDecimal.ROUND_HALF_UP).multiply(amount));


            LOGGER.debug("calculated Processing fee is {} ", processingFee);
            LOGGER.debug("check to see if processing fee is greater than the advised cap of {} ",
                    processingFeeMaxCap);

            if(processingFee.compareTo(processingFeeMaxCap) > 0){

                LOGGER.debug("processing fee is greater than the cap, setting it as the cap");
                processingFee = processingFeeMaxCap;

            }
        }

        return processingFee;
    }

    @Override
    public BigDecimal getProcessingFeeOffset(String paymentMethodId, BigDecimal amount) {
        BigDecimal processingOffset = new BigDecimal(0);

        Optional<PaymentMethod> optional = paymentMethodService.findByID(paymentMethodId);

        if(optional.isPresent()){

            LOGGER.debug("calculating the processing fee for amount {} ", amount);
            //x is the fee the user is the total amount + processing fee the user is supposed to pay
            //100
            BigDecimal processingFeePercentage = optional.get().getProcessingFeePercentage();
            BigDecimal processingFeeFixedAmount = optional.get().getProcessingFeeFlatRateAmount();
            BigDecimal processingFeeMaxCap = optional.get().getProcessingFeeMaximumCap();

            LOGGER.debug("processingFeePercentage {} , processingFeeFixedAmount {} , processingFeeMaxCap {} ",
                    processingFeePercentage, processingFeeFixedAmount, processingFeeMaxCap);

            //x = 1000/(1  - 1.5% )
            BigDecimal divisor = new BigDecimal(1).subtract(processingFeePercentage
                    .divide(new BigDecimal(100), 4, BigDecimal.ROUND_HALF_UP));

            LOGGER.debug("divisor is {} ", divisor);

            BigDecimal amountPlusProcessingFee = amount.divide(divisor, 2, BigDecimal.ROUND_HALF_UP);

            LOGGER.debug("amountPlusProcessingFee {}  ", amountPlusProcessingFee);

           processingOffset = amountPlusProcessingFee.subtract(amount);

            if(processingOffset.compareTo(processingFeeMaxCap) > 0){

                LOGGER.debug("processing fee is greater than the cap, setting it as the cap");
                processingOffset = processingFeeMaxCap;

            }

        }
        return processingOffset;
    }

    @Override
    public Optional<Payment> getLastPaymentRecord(BillTransaction billTransaction) {

        Pageable pageable = new PageRequest(0,1);

        Page<Payment>  page = paymentService.getRepository().getLastPaymentForTransaction(billTransaction,pageable);

        LOGGER.debug("{}" ,page.getContent());

        if(page.getTotalPages() > 0){

            LOGGER.debug("if it is greater than o");
            return Optional.of( page.getContent().get(0));

        }

        return Optional.empty();
    }

    @Override
    public void sendConsumerPaidAlert(BillTransaction billTransaction){

        try {
            LOGGER.debug("About sending mail with receipt attachment request");
          //  xNotificationService.sendMail(xGenericMailDto);
            LOGGER.debug("sending transaction alerts to notify users ");
            sendTranasctionAlertEmails(billTransaction);
            LOGGER.debug("alert biller admins");
            sendBillerConsumerPaidAlert(billTransaction);
        } catch (Exception e) {
            e.printStackTrace();
            LOGGER.error("error sending mail ");
        }

    }

    private void sendBillerConsumerPaidAlert(BillTransaction billTransaction){

        ArrayList<XGenericMailDto> mails = new ArrayList<>();


        Map<String, Object> objectMap = new HashMap<>();
        objectMap.put("billName", billTransaction.getBill().getName());
        objectMap.put("billerName", billTransaction.getBill().getBiller().getName());
        objectMap.put("firstName", billTransaction.getBill().getBiller().getAppUser().getAppUserDetail().getFirstName());
        objectMap.put("paidAmount", billTransaction.getTransactionCurrencySymbol() +
                new DecimalFormat("###,##0.00")
                .format(billTransaction.getAmountPayable()));
        objectMap.put("consumerName", billTransaction.getAppUser().getAppUserDetail().getFirstName() + " "
                + billTransaction.getAppUser().getAppUserDetail().getLastName());

        LOGGER.debug("Finished building the Extra Object Map{}", objectMap);


        List<String> receipient = new ArrayList<>();
        receipient.add(billTransaction.getBill().getBiller().getAppUser().getEmail());

        //find all

        //consumer paid notification for the root user

        mails.add(XGenericMailDto.builder()
                .messageId("ebpp")
                .countryId("")
                .emailBody("Dear Customer, ")
                .emailSubject("Billsnpay Transaction Notification")
                .emailRecipients(receipient)
                .extraObject(objectMap)
                .notificationTemplateType(AppConstant.NotificationTemplateType.CONSUMER_PAID)
                .build());

        List<BillerAdmin> foundAdmins =
                billerAdminService.getRepository()
                        .findBillerAdminByBillerId(billTransaction
                                .getBill().getBiller().getId());

        //:TODO seperate who can receive these alerts, right now every one is receiving these alerts
        for(BillerAdmin billerAdmin : foundAdmins){

            Map<String, Object> objectMap1 = new HashMap<>();
            objectMap1.put("billName", billTransaction.getBill().getName());
            objectMap1.put("firstName", billerAdmin.getAppUser().getAppUserDetail().getFirstName());
            objectMap1.put("paidAmount", billTransaction.getTransactionCurrencySymbol() +
                    new DecimalFormat("###,##0.00")
                    .format(billTransaction.getAmountPayable()));
            objectMap1.put("consumerName", billTransaction.getAppUser().getAppUserDetail().getFirstName() + " "
                    + billTransaction.getAppUser().getAppUserDetail().getLastName());

            LOGGER.debug("Finished building the Extra Object Map{}", objectMap1);

            List<String> receipientList = new ArrayList<>();
            //add the biller admin email to the list
            receipientList.add(billerAdmin.getAppUser().getEmail());

            mails.add(XGenericMailDto.builder()
                    .messageId("ebpp")
                    .countryId("")
                    .emailBody("Dear Customer, ")
                    .emailSubject("Billsnpay Transaction Notification")
                    .emailRecipients(receipientList)
                    .extraObject(objectMap1)
                    .notificationTemplateType(AppConstant.NotificationTemplateType.CONSUMER_PAID)
                    .build());

        }

        try {
            LOGGER.debug("sending mails for consumer paid notification");
            xNotificationService.sendMail(mails);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }


    //@Async
    private void sendTranasctionAlertEmails(BillTransaction billTransaction){
        //send notification mail to users who receive transaction mails too

        LOGGER.debug("about to send transaction alert email to system users");

        //get users who have the permission to receive transaction emails

        List<AppUser> appUsers =
                xUserService
                        .findUsersWithRole(AppConstant.RoleConstant.ROLE_RECEIVE_TRANSACTION_ALERT);

        ArrayList<XGenericMailDto> mails = new ArrayList<>();

        for(AppUser appUser : appUsers) {

            try {

                Map<String, Object> objectMap = new HashMap<>();
                objectMap.put("billName", billTransaction.getBill().getName());
                objectMap.put("firstName", appUser.getAppUserDetail().getFirstName());
                objectMap.put("paidAmount", billTransaction.getTransactionCurrencySymbol() + new DecimalFormat("###,##0.00")
                        .format(billTransaction.getAmountPayable()));
                objectMap.put("consumerName", billTransaction.getAppUser().getAppUserDetail().getFirstName() + " "
                        + billTransaction.getAppUser().getAppUserDetail().getLastName());

                LOGGER.debug("Finished building the Extra Object Map{}", objectMap);


                List<String> receipient = new ArrayList<>();
                receipient.add(appUser.getEmail());

                //hardcoded email notification

                mails.add(XGenericMailDto.builder()
                        .messageId("ebpp")
                        .countryId("")
                        .emailBody("Dear Customer, ")
                        .emailSubject("Billsnpay Transaction Notification")
                        .emailRecipients(receipient)
                        .extraObject(objectMap)
                        .notificationTemplateType(AppConstant.NotificationTemplateType.TRANSACTION_ALERT)
                        .build());

            } catch (Exception e) {

                LOGGER.error(e.getMessage());
            }

        }//after the for loop


        try {
            LOGGER.debug("about transaction alert mails");
            xNotificationService.sendMail(mails);
            LOGGER.debug("finished sending transaction alert mails");

        } catch (InterruptedException e) {
            e.printStackTrace();
        }


    }


    @Override
    public Optional<BillTransactionDto> createPaymentRecordAndUpdateBillTransactionStatus(
            PaymentDto paymentDto,
            AdhocServiceRequest adhocServiceRequest,
            XCurrentAppUserDto xCurrentAppUserDto) {

        //1. Retrieve the payment method from the supplied PaymentDto
        Optional<PaymentMethod> paymentMethodOptional = paymentMethodService.findByID(
                paymentDto.getPaymentMethodId());

        //2. Retrieve BillTransaction by it's Unique Bill Reference
        //   with value from Dto Field Name, paymentMethodByBillTransactionIdId
        Optional<BillTransaction> billTransactionOptional =
                billTransactionService
                        .getRepository()
                        .findBillTransactionByBillReference(paymentDto.getBillTransactionId());



        //3. Build/Construct the AppFilePath is any
        AppFilePath appFilePath = null;
        if(paymentDto.getAppFilePathId() != null && !paymentDto.getAppFilePathId().isEmpty()) {
            appFilePath = appFilePathService.saveNew(AppFilePath.builder()
                    .fileName(paymentDto.getAppFilePathId())
                    .fileType(paymentDto.getAppFilePathId())
                    .status(AppConstant.NEW_ENTITY)
                    .build()
                    , xCurrentAppUserDto);
        }

       //4. Build/Construct the Payment Object
        Payment payment = Payment.builder()
                .paymentDate(ZonedDateTime.now())
                .paymentMethod(paymentMethodOptional.get())
                .billTransaction(billTransactionOptional.get())
                .paymentReference(paymentDto.getPaymentReference())
                .narration(paymentDto.getNarration())
                .amountPaid(paymentDto.getAmountPaid())
                .appFilePath(appFilePath)
                .status(AppConstant.NEW_ENTITY)
                .build();

        if(paymentDto.getBillLDiscountSettingId() != null){

           Optional<BillDiscountSetting> billDiscountSetting =
                   billDiscountSettingService.findByID(paymentDto.getBillLDiscountSettingId());

           //a discount was used include , will be used to calcualte the commision during settlement
           if(billDiscountSetting.isPresent()){
               payment.setBillDiscountSetting(billDiscountSetting.get());
           }
        }

        if(billTransactionOptional.get().getBill().getSysRevenueType() != null){

            if(billTransactionOptional.get().getBill().getSysRevenueType().getId()
                    .equals(AppConstant.SysRevenueType.REVENUE_TYPE_COMMISSION)){

                LOGGER.debug("bill is of type revenue type commission, will get the current revenue " +
                        "from the bill and assign it as the used payment revenue");


               List<CustomBillCommissionSetup> customBillCommissionSetups =
                       customBillCommissionSetupService.getRepository()
                        .findByBillAndCurrencyAndActive(billTransactionOptional.get().getBill(),
                                billTransactionOptional.get().getTransactionCurrency(),
                                true);

               if(customBillCommissionSetups.size() > 0){

                   LOGGER.debug("found a custom bill commission set up setting up as it will be used for settlement later");

                   payment.setCustomBillCommissionSetup(customBillCommissionSetups.get(0));
               }


            }else if(billTransactionOptional.get().getBill().getSysRevenueType().getId()
                    .equals(AppConstant.SysRevenueType.REVENUE_TYPE_CONVENIENCE_FEE)){

                //check if there is a custom convenience fee set up in the system
                LOGGER.debug("bill is the revenue type convenience fee");

                List<CustomBillConvenienceFee> customBillConvenienceFees =
                        customBillConvenienceFeeService.getRepository()
                        .findByCurrencyAndBillAndActive(
                                billTransactionOptional.get().getTransactionCurrency(),
                                billTransactionOptional.get().getBill(),
                                true);

                if(customBillConvenienceFees.size() > 0){

                    LOGGER.debug("found a custom convenience fee, will use this to calculate the system revenue during settlement");
                    payment.setCustomBillConvenienceFee(customBillConvenienceFees.get(0));

                }else{

                    LOGGER.debug("no custom convenience fee was used, will assume system default is in effect ");
                }


            }

        }

        LOGGER.debug("about to save payment object ");
        //5. Save the Payment Object
        Payment pmt = paymentService.saveNew(payment, xCurrentAppUserDto);

        LOGGER.debug("finished saving payment record");

        //6. Retrieve the PaymentStatus (Needs computation)
        //6.1 Retrieve all the previous partial payment if any
        LOGGER.debug("about to find total unpaid amount");
        Optional<BigDecimal> totalAmountPaid = paymentService
                .getRepository()
                .findTotalAmountPaidByBillTransaction(
                        billTransactionOptional
                                .get()
                                .getId()
                );

        LOGGER.debug("evaluating payment made and running the payment status");
        //6.2 Evaluate the payment made and create the payment status
     /*   Optional<PaymentStatus> paymentStatus = paymentStatusService.findByID(
                (totalAmountPaid.get().compareTo(
                        billTransactionOptional.get().getAmountPayable()) >= 0) ?
                        AppConstant.PaymentStatus.PAID
                        : AppConstant.PaymentStatus.PARTIAL
        );*/

     //TODO : update later for partial payment
        Optional<PaymentStatus> paymentStatus = paymentStatusService.findByID(
                (totalAmountPaid.get().compareTo(
                        billTransactionOptional.get().getAmountPayable()) >= 0) ?
                        AppConstant.PaymentStatus.PAID
                        : AppConstant.PaymentStatus.PAID
        );


        //7. Modify the BillTransaction field, with the Appropriate PaymentStatus
        billTransactionOptional.get().setPaymentStatus(paymentStatus.get());

        //used incase the biller sends extra data like a token for the user
        String extraReceiptData = null;

        if(adhocServiceRequest != null && adhocServiceRequest.getServiceId() != null){

            Optional<com.cwg.billsnpay.domain.Service> foundService =
                    serviceService.findByID(adhocServiceRequest.getServiceId());

            if(foundService.isPresent()){

                LOGGER.debug("service is not null will attempt to make a callback");

                if(AppConstant.ServiceType.ADHOC.equalsIgnoreCase(foundService.get().getServiceType().getId())){

                    DateTimeFormatter dateTimeFormatter =
                            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

                    LOGGER.debug("adhoc service will attempt call to get service data");
                    CallBackRequest callBackRequest = CallBackRequest.builder()
                            .amountPaid(billTransactionOptional.get().getAmountPayable())
                            .customerUserId(billTransactionOptional.get().getMemberUniqueNumber())
                            .transactionReference(billTransactionOptional.get().getBillReference())
                            .clientId(foundService.get().getServiceClientID())
                            .email(adhocServiceRequest.getEmail())
                            .phoneNumber(adhocServiceRequest.getPhoneNumber())
                            .hash("hash")
                            .transactionDate(dateTimeFormatter.format(payment.getPaymentDate()))
                            .build();

                    String pattern = String.format("%s%s%s%s%s", callBackRequest.getCustomerUserId(),
                            foundService.get().getServiceClientID(),
                            callBackRequest.getTransactionReference(),
                            callBackRequest.getAmountPaid(),
                            foundService.get().getServerGeneratedKey());

                    LOGGER.info(" pattern to be hash {} ", pattern);
                    callBackRequest.setHash(AppUtil.computeHash(pattern));

                    try{

                        LOGGER.debug("********** performing service callback here **************");

                          Optional<CallBackResponse> callBackResponseOptional = xBillerServiceService
                                .sendCallBack(callBackRequest, foundService.get());

                          //send to queue if failed
                          if(!callBackResponseOptional.isPresent()){
                              LOGGER.error("error unable to validate callback message");
                              LOGGER.debug("adding callback to queue since response is not guaranteed");
                              xBillerServiceService.addCallBackMessageToQueue(callBackRequest, foundService.get());

                          }

                          LOGGER.debug("finished callback : response received from server is {} ",
                                  callBackResponseOptional.get());




                        LOGGER.debug("finished adding callback request to queue for service retry");
                    }catch (Exception e){

                        LOGGER.error("unable to send a callback");

                        //exception on callback send to queue
                        //TODO send to a queue for retrial
                        LOGGER.error(e.getMessage());
                        LOGGER.debug("adding callback to queue since response is not guaranteed");
                        xBillerServiceService.addCallBackMessageToQueue(callBackRequest, foundService.get());

                    }finally {


                        try{

                            //perform call back here
                            //update bill transaction to contain call back information
                            LOGGER.debug("about saving the bill transaction to include flag that stating that user has made a service request");
                            billTransactionOptional.get().setExternalServiceRequestFlag(true);
                            billTransactionService.saveUpdate(billTransactionOptional.get(), xCurrentAppUserDto);

                        }catch (Exception e){

                            LOGGER.error("error updating the status, this should really not happen");
                            LOGGER.error(e.getMessage());
                        }


                    }
                }
            }
        }


        //8. Update the Modified Bill Transaction Details
        BillTransaction billTransaction = null;
        billTransactionOptional.get().setExtraReceiptData(extraReceiptData);
        try{
            billTransaction = billTransactionService.saveUpdate(
                    billTransactionOptional.get(), xCurrentAppUserDto);
        }catch(Exception exp) {
            LOGGER.debug("Failed Bill Transaction Update-Post Payment {}",
                    exp.getLocalizedMessage());
        }
        return Optional.of(billTransactionService.entity2DTO(billTransaction));
    }

    /**
     * This generates transaction number, stores the switch bill payment details,
     * and returns the unique transaction number
     *
     * @param switchBillPaymentDto
     * @param xCurrentAppUserDto
     * @return
     */
    @Override
    public Optional<SwitchBillPaymentDto> saveSwitchBillPaymentTransaction(
        SwitchBillPaymentDto switchBillPaymentDto,
        XCurrentAppUserDto xCurrentAppUserDto) {

            //0.Fetch the association Entity
           Optional<PaymentMethod> paymentMethod = paymentMethodService
                   .findByID(switchBillPaymentDto.getPaymentMethodId());
            //check if the switch bill has already been stored as in the case of a donation


        Optional<SwitchBillPayment> foundSwitchBill =
                switchBillPaymentService.getRepository()
                        .findBySwitchTransactionId(switchBillPaymentDto
                                .getSwitchTransactionId());

        //TODO : check this
        if(foundSwitchBill.isPresent()){

            LOGGER.debug("payment already has been saved returning the payment");
            return  Optional.of(switchBillPaymentService.entity2DTO(foundSwitchBill.get()));
        }
            //1. Build/Construct the SwitchBillPayment
            SwitchBillPayment switchBillPayment =SwitchBillPayment
                    .builder()
                    .billTransactionRef(switchBillPaymentDto.getBillTransactionRef())
                    .paymentMethod(paymentMethod.get())
                    .requestSwitch(switchBillPaymentDto.getRequestSwitch())
                    .retryTime(switchBillPaymentDto.getRetryTime())
                    .originalAmount(switchBillPaymentDto.getOriginalAmount())
                    .switchResponse(switchBillPaymentDto.getSwitchResponse())
                    .switchTransactionId(switchBillPaymentDto.getSwitchTransactionId())
                    .transactionStatus(switchBillPaymentDto.getTransactionStatus())
                    .build();
            //2. Save the newly constructed SwitchBillPayment
            SwitchBillPayment switchBillPayment1 = switchBillPaymentService
                    .saveNew(switchBillPayment, xCurrentAppUserDto);
            //3. Give back the built and saved SwitchBillPayment

            return  Optional.of(switchBillPaymentService.entity2DTO(switchBillPayment1));
    }

    /**
     * Update the Switch Bill Payment details that was saved before control was handed
     * over to the switch/payment processor
     *
     * @param switchBillPaymentDto
     * @param xCurrentAppUserDto
     * @return
     */
    @Override
    public Optional<SwitchBillPaymentDto> updateSwitchBillPaymentByTransaction(SwitchBillPaymentDto switchBillPaymentDto,
                                                                               XCurrentAppUserDto xCurrentAppUserDto,
                                                                               boolean updateBillRef) {
        //0.Fetch the association Entity
        Optional<PaymentMethod> paymentMethod = paymentMethodService
                .findByID(switchBillPaymentDto.getPaymentMethodId());
        //1. Build/Construct the SwitchBillPayment
        SwitchBillPayment switchBillPayment = switchBillPaymentService.dto2Entity(switchBillPaymentDto);
        switchBillPayment.setSwitchResponse(switchBillPaymentDto.getSwitchResponse());
        switchBillPayment.setRetryTime(switchBillPaymentDto.getRetryTime());
        switchBillPayment.setTransactionStatus(switchBillPaymentDto.getTransactionStatus());

        if(updateBillRef){
            switchBillPayment.setBillTransactionRef(switchBillPaymentDto.getBillTransactionRef());
        }

        //2. Save the newly constructed SwitchBillPayment
        SwitchBillPayment switchBillPayment1 = null;
        try {
            switchBillPayment1 = switchBillPaymentService
                    .saveUpdate(switchBillPayment, xCurrentAppUserDto);
        }catch(Exception ex){
            ex.printStackTrace();
        }
        //3. Give back the built and saved SwitchBillPayment

        return  Optional.of(switchBillPaymentService.entity2DTO(switchBillPayment1));
    }

    /**
     * Retrieves the selected Payment Switch that was selected based on the transaction Id
     *
     * @param transactionId
     * @return
     */
    @Override
    public Optional<SwitchBillPaymentDto> findSwitchBillPaymentByTransaction(String transactionId) {
        Optional<SwitchBillPayment> switchBillPayment = switchBillPaymentService
                .getRepository()
                .findBySwitchTransactionId(transactionId);
        LOGGER.debug("*** Found Switch Information: {}",switchBillPayment.isPresent());
        return Optional.of(switchBillPaymentService.entity2DTO(switchBillPayment.get()));
    }

    /**
     * Retrieves the selected Payment Switch that was selected based on the Bill Reference
     *
     * @param billRef
     * @return
     */
    @Override
    public Optional<List<SwitchBillPaymentDto>> findSwitchBillPaymentByBillRef(String billRef) {
        Optional<List<SwitchBillPayment>> switchBillPayment = switchBillPaymentService
                .getRepository()
                .findSwitchTransactionByBillRef(billRef);
        LOGGER.debug("*** Found Switch Information: {}",switchBillPayment.isPresent());
        return Optional.of((List<SwitchBillPaymentDto>)switchBillPaymentService.entities2DTOs(switchBillPayment.get()));
    }

    /**
     * note from now on, all payment processors are to register their supporting currency
     * in groups that the charges are similar
     */
    private void fixAddSupportedCurrencyNaira(){

        LOGGER.debug("defaulting all current payment processors with no type to naira");

        List<PaymentMethod> paymentMethods =
                paymentMethodService.getRepository().findAllPaymentMethodsWithoutSupportingCurrency();


        paymentMethods.stream().forEach(paymentMethod -> {

            Optional<Currency> naira = currencyService.findByID(AppConstant.Currency.NAIRA);

            paymentMethodSupportedCurrencyService
                    .saveNew(PaymentMethodSupportedCurrency.builder()
                            .status(AppConstant.NEW_ENTITY)
                            .currency(naira.get())
                            .paymentMethod(paymentMethod)
                            .build(), null);

        });


        LOGGER.debug("finished adding default naira to all null as the supported currency");

    }

    /**
     * converts payment method to the custom dto
     * @param paymentMethod
     * @return
     */
    private CustomPaymentMethodDto paymentMethod2CustomDto(PaymentMethod paymentMethod){

        return CustomPaymentMethodDto.builder()
                .id(paymentMethod.getId())
                .description(paymentMethod.getDescription())
                .name(paymentMethod.getName())
                .additionalProcessingFeeFlag(paymentMethod.isAdditionalProcessingFeeFlag())
                .callBackUrl(paymentMethod.getCallBackUrl())
                .appFilePathId(paymentMethod.getAppFilePath().getId())
                .paymentProcessorUrl(paymentMethod.getPaymentProcessorUrl())
                .processingFeeFlatRateAmount(paymentMethod.getProcessingFeeFlatRateAmount())
                .processingFeePercentage(paymentMethod.getProcessingFeePercentage())
                .switchTransactionResponseFieldName(paymentMethod.getSwitchTransactionResponseFieldName())
                .fileName(paymentMethod.getAppFilePath().getFileName())
                .fileType(paymentMethod.getAppFilePath().getFileType())
                .build();
    }

    @Override
    public String generateSwitchTransactionId() {

        boolean generateTransactionRef  = true;

        String tansValue = "";

        while(generateTransactionRef){

            //if this thing should catch u, you are on your own
            Random random = new Random();
            String letters = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
            Long n = 10000000000L + random.nextLong();
            for (int i = 3; i > 0; --i) {
                tansValue += letters.charAt(random.nextInt(26));
            }
            tansValue += n.toString();
            LOGGER.debug(tansValue);

            //check if the transaction id already exist
            Optional<SwitchBillPayment> found =  switchBillPaymentService.getRepository()
                    .findBySwitchTransactionId(tansValue);

            if(!found.isPresent()){
                generateTransactionRef = false;
            }
        }

        return tansValue;

    }

    @Override
    public List<CustomPaymentMethodDto> getAllPaymentMethodSupportingCurrency(String currencyId) {

        LOGGER.debug("about to find all payment methods that support the currency {} ", currencyId);
        List<CustomPaymentMethodDto> customPaymentMethodDtos;


        if(paymentMethodService.getRepository().getCountIncompletePaymentMethodSetup() > 0){

            LOGGER.debug("incomplete payment method setups found, running fix to fix all payment methods");
            fixAddSupportedCurrencyNaira();
        }

       List<PaymentMethod> supportedMethods =
               paymentMethodSupportedCurrencyService.getRepository()
                .findAllPaymentProcessorsSupportingCurrency(currencyId);

        customPaymentMethodDtos =
                supportedMethods.stream().map(this::paymentMethod2CustomDto).collect(Collectors.toList());


        return customPaymentMethodDtos;
    }

    /**
     * Retrieves all the payment method available, along with it's file/logo referred file
     *
     * @return
     */
    @Override
    public Optional<List<CustomPaymentMethodDto>> getAllPaymentMethodWithFilePathRef() {

        // 1. Create an empty List of CustomPaymentMethodDto
        List<CustomPaymentMethodDto> customPaymentMethodDtos;

        // 2. Retrieve a list of payment record with it's file reference
        Optional<List<PaymentMethod>> paymentMethods =
                paymentMethodService
                        .getRepository()
                        .findAllPaymentMethodWithFilePathRef();

        // 3. Build the CustomPaymentMethodDto and add the retrieved PaymentMethod to the list


        customPaymentMethodDtos =
                paymentMethods.get().stream().map(this::paymentMethod2CustomDto).collect(Collectors.toList());


        // Give back the built CustomPaymentMethodDto List
        return Optional.of(customPaymentMethodDtos);
    }


    @Override
    public PaymentReceiptDto processAndSaveSuccessfulSwitchResponse(SwitchBillPaymentDto switchBillPayment,
                                                                    String amount_paid,
                                                                    ServiceTemp serviceTemp,
                                                                    XCurrentAppUserDto xCurrentAppUserDto) {
        LOGGER.debug("about to now create the bill transaction");

        Optional<BillTransaction> billTransaction =
                xBillTransactionService.createServiceBillTransaction(serviceTemp);


        AdhocServiceRequest adhocServiceRequest =
                new Gson().fromJson(serviceTemp.getRequestJson(), AdhocServiceRequest.class);


        if(billTransaction.isPresent()){

            //update the switich transaction object with the new reference
            switchBillPayment.setBillTransactionRef(billTransaction.get().getBillReference());
            LOGGER.debug("forwarding to the normal bill transaction method");

            //service perform callback
            //notify of payment


            //update donation temp with the new bill transaction id of the paid transaction
            try{
                serviceTemp.setStatus('P');

                serviceTempService.saveUpdate(serviceTemp, xCurrentAppUserDto);

                LOGGER.debug("finished saving the updated donation temp");

            }catch (Exception e){
                LOGGER.error(e.getMessage());
            }


            return
                    processAndSaveSuccessfulSwitchResponse(switchBillPayment, amount_paid, adhocServiceRequest, true, xCurrentAppUserDto);

        }else{
            LOGGER.error("evils it have crashed");
            return null;
        }
    }

    @Override
    public PaymentReceiptDto processAndSaveSuccessfulSwitchResponse(SwitchBillPaymentDto switchBillPayment,
                                                                  String amount_paid, AdhocServiceRequest service,
                                                                  boolean updateBillRef,
                                                                  XCurrentAppUserDto xCurrentAppUserDto) {

        Optional<SwitchBillPaymentDto> updated =
                updateSwitchBillPaymentByTransaction(switchBillPayment, xCurrentAppUserDto, updateBillRef);
        LOGGER.info("Finished Saving SwitchBillPayment updated {}", updated.get());

        String billTransactionRef = updated.get().getBillTransactionRef();

        Optional<BillTransaction> billTransaction = xBillTransactionService
                .findBillTransactionByRef(billTransactionRef);

        LOGGER.info("Fetched Switch TransRef {}", billTransactionRef);
        LOGGER.info("Fetched BillTransaction update {}", billTransaction.get().getId());

        //check if th
        List<BillDiscountSetting> foundDiscountSettings =  billDiscountSettingService.getRepository()
                .findActiveDiscountByBill(billTransaction.get().getBill(), true);
        String activeDiscount = null;

        if(foundDiscountSettings.size() > 0 && billTransaction.get().getAmountPayable()
                .compareTo(new BigDecimal(Double.parseDouble(amount_paid))) > 0){

            LOGGER.debug("user paid lower than the price as a discount is in effect");
            activeDiscount = foundDiscountSettings.get(0).getId();


        }


        //Build the Payment Details and Save the payment details21
        PaymentDto paymentDto = PaymentDto.builder()
                .amountPaid(new BigDecimal(Double.parseDouble(amount_paid)))
                .appFilePathId("")
                .billTransactionId(billTransaction.get().getBillReference())
                .paymentDate(ZonedDateTime.now())
                .narration("Payment of " + amount_paid + " was paid") // Will be externalized
                .paymentMethodId(updated.get().getPaymentMethodId())
                .billLDiscountSettingId(activeDiscount)
                .paymentReference(updated.get().getBillTransactionRef())
                .build();


        // Save the payment details
        createPaymentRecordAndUpdateBillTransactionStatus(paymentDto, service, xCurrentAppUserDto);

        //send mail to user to acknowledge payment
        sendConsumerPaidAlert(billTransaction.get());

        LOGGER.debug("finished sending alert to user for bill payment");

        LOGGER.debug("Payment Record created {}");

        Bill bill = billTransaction.get().getBill();

        LOGGER.debug("bill found is {} ", bill.getId());
        Biller biller = bill.getBiller();

        LOGGER.debug("biller found is {} ", biller.getId());

        String billerName = biller.getName();
        String billerContact = "";

        String billerLogo = "";

        if(biller.getAppFilePath() == null){

            //creating a default logo
            billerLogo = AppConstant.DEFAULT_LOGO;

        }else{

            billerLogo =
                    biller.getAppFilePath().getFileName() + "." + biller.getAppFilePath().getFileType();

        }

        LOGGER.debug("biller name {} , biller contact {} , billerLogo {} ", billerName, billerContact, billerLogo);
        List<BillItem> lineItems = new ArrayList<>();



        // Fetch the Bill Items for this bill
        //LOGGER.debug("Bill Item {}", lineItems.size());
        Map<String, Object> billItemsMap = new HashMap<>();


        Optional<CustomBillDtoWrapper> customBillDtoWrapperOptional =
                xBillTransactionService
                        .findBillTransactionBreakdown(billTransaction.get().getId());


        if(customBillDtoWrapperOptional.isPresent()){

            LOGGER.debug("custom bill dto wrapper optional");
        }


        for (CustomBillItemDto bi : customBillDtoWrapperOptional.get().getCustomBillDto().getCustomBillItemDtos())
            billItemsMap.put(bi.getName(), bi.getAmount().toString());


        Optional<List<Charge>> charge = chargeService.getRepository().findByHidden(true);

        String consumerEmail = billTransaction.get().getAppUser().getEmail();
        AppUser appUser = billTransaction.get().getAppUser();
        String consumerAddress = "";
        String customerNumber = "";
        if(billTransaction.get().getAppUser().getAppUserDetail() != null){
            customerNumber = billTransaction.get().getAppUser().getAppUserDetail().getPhoneNumber();
        }else{
            LOGGER.error("app user detail is null serious problem");
        }

        // Check for the availability of the consumer user
        if(appUser != null) {
            LOGGER.debug("about finding the user address of the appUser {} ", appUser.getId());
            consumerAddress = xUserService.getUserAddress(appUser);
        }


        LOGGER.debug("Build The payment receipt ");
        PaymentReceiptDto paymentReceiptDto = PaymentReceiptDto.builder()
                .customerName(billTransaction.get().getNameOnReciept())
                .billerContact(billerContact)
                //.billerLogo(resourcesPath+"img"+ File.separator+"biller"+File.separator+billerLogo)
                .billerLogo(billerImageFilePath + billerLogo)
                .billerName(billerName)
                .customerNumber(customerNumber)
                .billerId(billTransaction.get().getBill().getBiller().getId())
                .invoiceAmount(billTransaction.get().getAmountPayable().toString())
                .invoiceDate(paymentDto.getPaymentDate().toString())
                .invoiceNumber(updated.get().getSwitchTransactionId())
                .convenienceFee(charge.get().get(0).getAmount().doubleValue())
                .convenienceDesc(charge.get().get(0).getName())
                .billTransactionId(billTransaction.get().getId())
                .amountPaid(billTransaction.get().getTransactionCurrencySymbol() + paymentDto.getAmountPaid().toString())
                .consumerEmail(consumerEmail)
                .customerAddress(consumerAddress)
                .lineItem(billItemsMap)
                .build();


        LOGGER.debug("sending the receipt");
        try{

            String pdfFileName =
                    xDocumentGeneratorService.generatePdf(receiptFileDownloadPath
                            ,paymentReceiptDto, true);

            if(!StringUtils.isEmpty(pdfFileName)){

                paymentReceiptDto.setReceiptFile(pdfFileName);
            }

        }catch (Exception e){

            e.printStackTrace();
            LOGGER.error(e.getMessage());
        }



        return paymentReceiptDto;
    }

    @Override
    public PaymentReceiptDto processAndSaveSuccessfulSwitchResponse(SwitchBillPaymentDto switchBillPayment,
                                                                    String amount_paid,
                                                                    DonationTemp donationTemp,
                                                                    XCurrentAppUserDto xCurrentAppUserDto) {
        //update the ref to the newly created billTransaction
        LOGGER.debug("about to now create the bill transaction");

        LOGGER.debug("donation temp email {} ", donationTemp.getEmail());
        Optional<BillTransaction> billTransaction =
                xBillTransactionService.createDonationBillTransaction(MakeADonationDto.builder()
                        .recurrentFlag(donationTemp.getRecurrentFlag())
                        .phoneNumber(donationTemp.getPhoneNumber())
                        .amount(donationTemp.getDonationAmount())
                        .firstName(donationTemp.getFirstName())
                        .currencyId((donationTemp.getCurrency() != null)? donationTemp.getCurrency().getId() : null)
                        .lastName(donationTemp.getLastName())
                        .numberOfPayments(donationTemp.getNumberOfDonationsPledged())
                        .recurrentFrequency(donationTemp.getRecurrentFrequency())
                        .billId(donationTemp.getBill().getId())
                        .email(donationTemp.getEmail())
                        .build());


        if(billTransaction.isPresent()){

            //update the switich transaction object with the new reference
            switchBillPayment.setBillTransactionRef(billTransaction.get().getBillReference());
            LOGGER.debug("forwarding to the normal bill transaction method");

            //update donation temp with the new bill transaction id of the paid transaction
            try{
                donationTemp.setBillTransactionId(billTransaction.get().getId());
                donationTemp.setStatus('P');
                LOGGER.debug("updating donation temp with the id of the bill transaction");

                donationTempService.delete(donationTemp);

                LOGGER.debug("finished saving the updated donation temp");

            }catch (Exception e){
                LOGGER.error(e.getMessage());
            }


            return processAndSaveSuccessfulSwitchResponse(switchBillPayment, amount_paid, null, true, xCurrentAppUserDto);

        }else{
            LOGGER.error("psalm 23 dont know what to do here");
            return null;
        }
    }
}