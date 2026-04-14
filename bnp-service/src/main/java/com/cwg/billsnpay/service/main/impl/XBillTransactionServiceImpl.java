package com.cwg.billsnpay.service.main.impl;

import com.cwg.billsnpay.domain.*;
import com.cwg.billsnpay.domain.Currency;
import com.cwg.billsnpay.domain.xtras.AppConstant;
import com.cwg.billsnpay.domain.xtras.AppUtil;
import com.cwg.billsnpay.domain.xtras.ID;
import com.cwg.billsnpay.dto.api.CallBackRequest;
import com.cwg.billsnpay.dto.api.CallBackResponse;
import com.cwg.billsnpay.dto.domain.*;
import com.cwg.billsnpay.dto.service.*;
import com.cwg.billsnpay.exception.CustomIllegalArgumentException;
import com.cwg.billsnpay.exception.ModelNotFoundException;
import com.cwg.billsnpay.exception.ServiceTransactionCallBackException;
import com.cwg.billsnpay.security.domain.XCurrentAppUserDto;
import com.cwg.billsnpay.service.gen.*;
import com.cwg.billsnpay.service.main.*;
import com.cwg.billsnpay.util.LoggerUtil;
import com.google.gson.Gson;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import javax.inject.Inject;
import java.math.BigDecimal;
import java.math.MathContext;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

import static com.cwg.billsnpay.domain.xtras.AppConstant.SentNotificationConstants.NOTIFICATION_TYPE_EMAIL;

/**
 * @Author Josiah Adetayo
 * @Email j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * @Created November 11/23/2016 10:37 AM
 */
@Service
public class XBillTransactionServiceImpl implements XBillTransactionService {

    private static Logger LOGGER = LoggerFactory.getLogger(XBillTransactionServiceImpl.class);
    private static final int BATCH_SIZE = 250;
    @Inject
    private BillService billService;
    @Inject
    private BillTransactionService billTransactionService;

    @Inject
    private UserDonorPledgeService userDonorPledgeService;

    @Inject
    private XBillerService xBillerService;
    @Inject
    private XBillService xBillService;
    @Inject
    private BillItemService billItemService;
    @Inject
    private ChargeService chargeService;
    @Inject
    private BillChargeService billChargeService;
    @Inject
    private AppGroupService appGroupService;
    @Inject
    private AppGroupUserService appGroupUserService;
    @Inject
    private PaymentStatusService paymentStatusService;
    @Inject
    private XUserService xUserService;
    @Inject
    private AlertNotificationService alertNotificationService;
    @Inject
    private XConsumerService xConsumerService;
    @Inject
    private XNotificationService xNotificationService;
    @Inject
    private PaymentService paymentService;
    @Inject
    private Gson gson;
    @Inject
    private LoggerUtil loggerUtil;
    @Inject
    private UploadBatchService uploadBatchService;

    @Inject
    private XUploadBatchService xUploadBatchService;

    @Inject
    private ServiceService serviceService;

    @Inject
    private CurrencyService currencyService;

    @Inject
    private ServiceWalletService serviceWalletService;

    @Inject
    private ServiceWalletTransactionService serviceWalletTransactionService;


    @Inject
    private PledgeDonationTransactionService pledgeDonationTransactionService;

    @Inject
    private CustomBillConvenienceFeeService customBillConvenienceFeeService;

    @Inject
    private CustomBillCommissionSetupService customBillCommissionSetupService;

    @Inject
    private XOfflineServiceNotificationJobService xOfflineServiceNotificationJobService;

    @Override
    public Optional<UserDonorPledge> createSingleDonationPledge(DonationTemp donationTemp,
                                           ZonedDateTime generationDate,
                                           XCurrentAppUserDto xCurrentAppUserDto){


        // Do some gymnastics around here for the user creation/check
        AppUser appUser = validateOrCreateNewUser(donationTemp.getEmail(),
                donationTemp.getPhoneNumber(),
                donationTemp.getFirstName(),
                donationTemp.getLastName(),
                "",
                "",
                xUserService.getSystemAsCurrentLoggedInUser());

        LOGGER.info("******* Current App User : {} ****", appUser);

        try {

          LOGGER.debug("about to save a pledge ");
          UserDonorPledge savedPledge =  userDonorPledgeService
                    .saveNew(UserDonorPledge.builder()
                                    .scheduleFrequency(AppConstant.Frequency.MONTHLY)
                                    .status(AppConstant.NEW_ENTITY)
                                    .numberOfPaymentsPledged((donationTemp.getNumberOfDonationsPledged() == 0) ? 1 : donationTemp.getNumberOfDonationsPledged() )
                                    .nextGenerateDate(generationDate)
                                    .lastGeneratedDate(ZonedDateTime.now())
                                    .currency(donationTemp.getCurrency())
                                    //default one as user just paid
                                    .numberOfPaymentsMade(0)
                                    .amount(donationTemp.getDonationAmount())
                                    .bill(donationTemp.getBill())
                                    .appUser(appUser)
                                    .build(),
                            xCurrentAppUserDto);


            LOGGER.debug("send alert to user for pledge receipt");


            // Build the Extra Object
            Map<String, Object> extraObject = new HashMap<>();
            extraObject.put("firstName",donationTemp.getFirstName());
            extraObject.put("billerName",donationTemp.getBill().getBiller().getName());
            extraObject.put("billName",donationTemp.getBill().getName());
            extraObject.put("pledgeDate", AppConstant.dateFormatNoDate.format(generationDate));
            extraObject.put("amount",donationTemp.getCurrency().getSymbol() +
                    AppConstant.decimalFormat.format(savedPledge.getAmount()
                            .multiply(new BigDecimal(savedPledge.getNumberOfPaymentsPledged()))));


            LOGGER.debug("Finished building the Extra Object Map{}", extraObject);


            //add this object for notification history tracking
            SentNotificationDto sentNotificationDto
                    = SentNotificationDto.builder()
                    .billerId(donationTemp.getBill().getBiller().getId())
                    .recipientAddress(donationTemp.getEmail())
                    .notificationPurpose("Pledge Receipt")
                    .messageType(NOTIFICATION_TYPE_EMAIL)
                    .build();


            List<String> mailRecipient = new ArrayList<>();
            mailRecipient.add(donationTemp.getEmail());

            XGenericMailDto xGenericMailDto = XGenericMailDto.builder()
                    .messageId("ebpp")
                    .countryId("")
                    .emailBody("Dear Customer, ")
                    .sentNotificationDto(sentNotificationDto)
                    .emailSubject("Pledge Receipt")
                    .emailRecipients(mailRecipient)
                    .extraObject(extraObject)
                    .notificationTemplateType(AppConstant.NotificationTemplateType.PLEDGE_RECEIPT)
                    .build();


            LOGGER.debug("Finished building the XGenericMailDto {}", xGenericMailDto);
            try {
                LOGGER.debug("about sending mail user pledge receipt");
                xNotificationService.sendMail(xGenericMailDto);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }



            return Optional.of(savedPledge);

        }catch (Exception e){
            LOGGER.error(e.getMessage());
        }

        return Optional.empty();

    }

    @Override
    @Async
    public void logPledgeDonationTransaction(UserDonorPledge userDonorPledge, BillTransaction billTransaction){

        try{
            LOGGER.debug("saving a log of the generated bill transaction in the database");
            pledgeDonationTransactionService.saveNew(PledgeDonationTransaction.builder()
                    .billTransaction(billTransaction)
                    .userDonorPledge(userDonorPledge)
                    .status(AppConstant.NEW_ENTITY)
                    .build(),

                    xUserService.getSystemAsCurrentLoggedInUser());
            LOGGER.debug("transaction saved in database successfully");

        }catch (Exception e){

            LOGGER.error(e.getMessage());
        }
    }

    @Override
    public Optional<BillTransaction> createServiceBillTransaction(ServiceTemp serviceTemp) {


        LOGGER.debug("about to create the service bill transaction for the service request {} ",
                serviceTemp.getId());

        //first create the bill transaction
        AdhocServiceRequest request = new Gson().fromJson(serviceTemp.getRequestJson(), AdhocServiceRequest.class);
        LOGGER.debug("original logged request");

        Optional<com.cwg.billsnpay.domain.Service> service =
                serviceService.findByID(request.getServiceId());

        Optional<BillTransaction> created =
                createAutoGeneratedBillTransaction(service.get().getBill(),
                        serviceTemp.getAmount(),
                        request.getPhoneNumber(),
                        request.getEmail(),
                        "","", null,
                        request.getCustomerUserId());

        if(created.isPresent()){

            LOGGER.debug("service bill template created");

            //create a service wallet account for the payment

            LOGGER.debug("save a wallet transaction to show the usage");
            createServiceWallet(created.get(), service.get());

        }



        return created;
    }

    @Async
    public void createServiceWallet(BillTransaction billTransaction,
                                     com.cwg.billsnpay.domain.Service service){

        ServiceWallet createdWallet = serviceWalletService
                .saveNew(ServiceWallet.builder()
                                .status(AppConstant.NEW_ENTITY)
                                .depositBillTransaction(billTransaction)
                                //expected count usage will not be 1 in a linked one
                                .expectedUsageCount(1L)
                                //set to one cause it is used immediately
                                .usageCount(1L)
                                .service(service)
                                .build(),
                        xUserService.getSystemAsCurrentLoggedInUser());


        LOGGER.debug("save the transaction history for the wallet");
        serviceWalletTransactionService
                .saveNew(ServiceWalletTransaction.builder()
                        .status(AppConstant.NEW_ENTITY)
                        .billTransaction(billTransaction)
                        .usageCountIndex(1L)
                        .serviceWallet(createdWallet)
                        .build(), xUserService.getSystemAsCurrentLoggedInUser());


    }
    private Optional<BillTransaction> createAutoGeneratedBillTransaction(Bill bill,
                                                                         BigDecimal amount,
                                                                         String phoneNumber,
                                                                         String email,
                                                                         String firstName,
                                                                         String lastName,
                                                                         String currencyId,
                                                                         String customerUniqueId){

        LOGGER.debug("found the bill {} ", bill.getId());

        // find all the bill items that exist for bill
        Optional<List<BillItem>> billItemOptional = billItemService
                .getRepository()
                .findByBill(bill);

        LOGGER.info("******* BilItems Retrieved Count {} ****", billItemOptional.get().size());

        List<BigDecimal> fees = new ArrayList<>();
        BigDecimal total = new BigDecimal(0.0);

        //get cwg charge
        // Retrieve and Add the Default Charges, if any
        LOGGER.info("******* Charge Fees {} ****", fees);
        // Retrieve the Biller charge on the bill, if any
        Optional<List<Charge>> chargeList = billChargeService
                .getRepository()
                .findChargeByBillTemplate(bill);
        if (chargeList.isPresent()) {

            LOGGER.debug("size of charge list gotten is {} ", chargeList.get().size());
            // Add the Biller Charges is any to the list
            chargeList.get().stream().forEach(charge1 -> {
                fees.add(charge1.getAmount());
            });
        }


        // Get the default payment status of not paid
        Optional<PaymentStatus> paymentStatus = paymentStatusService
                .findByID(AppConstant
                        .PaymentStatus.NOT_PAID);

        LOGGER.info("******* Payment Method: {} ****", paymentStatus);


        for (BigDecimal fee : fees)
            total = total.add(fee);

        total = total.add(amount);


        LOGGER.debug("total at this point is {} ", total);

        // Do some gymnastics around here for the user creation/check
        AppUser appUser = validateOrCreateNewUser(email,
                phoneNumber,
                firstName,
                lastName,
                "",
                "",
                xUserService.getSystemAsCurrentLoggedInUser());

        LOGGER.info("******* Current App User : {} ****", appUser);

        String nameOnReceipt = email;

        if(appUser.getAppUserDetail() != null){

            if(appUser.getAppUserDetail().getFirstName() != null &&
                    appUser.getAppUserDetail().getLastName() != null){

                nameOnReceipt = appUser.getAppUserDetail().getFirstName() + " "
                        + appUser.getAppUserDetail().getLastName();
            }
        }

        if(StringUtils.isEmpty(nameOnReceipt)){

            nameOnReceipt = (!StringUtils.isEmpty(phoneNumber)) ? phoneNumber : "info@billsnpay.com";
        }




        HashMap<String, BigDecimal> dynamicItem = new HashMap<>();
        dynamicItem.put(AppConstant.AMOUNT, amount);

        BillTransaction billTransaction = BillTransaction.builder()
                .amountPayable(total)
                .bill(bill)
                .issueDate(ZonedDateTime.now())
                .expiredDate(ZonedDateTime.now())
                .dueDate(ZonedDateTime.now())
                .memberUniqueNumber(null)
                .billItemUuid(null)
                .billReference(generateRef(nameOnReceipt))
                .memberUniqueNumber(customerUniqueId)
                .paymentStatus(paymentStatus.get())
                .nameOnReciept(nameOnReceipt)
                .customBillHeader(bill.getName())
                .dynamicBillItems(gson.toJson(dynamicItem))
                .appUser(appUser)
                .uploadBatch(null)
                .status(AppConstant.NEW_ENTITY)
                .build();

        Optional<Currency> dynamicCurrency;

        //check if a currency was passed, if so add it to the dynamic currency
        if(currencyId != null){
            dynamicCurrency =
                    currencyService.findByID(currencyId);

            if(dynamicCurrency.isPresent()){
                LOGGER.debug("set the currency of the dynamic bill to to {} ", dynamicCurrency.get().getCode());
                billTransaction.setDynamicCurrency(dynamicCurrency.get());
            }
        }

        LOGGER.debug("save the bill transaction proper");
        billTransaction =
                billTransactionService
                        .saveNew(billTransaction,
                                xUserService
                                        .getSystemAsCurrentLoggedInUser());

        LOGGER.debug("return created bill transaction ");

        return Optional.of(billTransaction);
    }


    @Override
    public Optional<BillTransaction> createDonationBillTransaction(MakeADonationDto makeADonationDto) {

        LOGGER.debug("about to create the bill transaction for make a donation {} ",
                makeADonationDto);

        LOGGER.debug("get bill from the system");

        Optional<Bill> foundBill = billService.findByID(makeADonationDto.getBillId());

        if(foundBill.isPresent()){

            Optional<BillTransaction> billTransaction =
                    createAutoGeneratedBillTransaction(foundBill.get(),
                            makeADonationDto.getAmount(),
                            makeADonationDto.getPhoneNumber() ,
                            makeADonationDto.getEmail(),
                            makeADonationDto.getFirstName(),
                            makeADonationDto.getLastName(),
                            makeADonationDto.getCurrencyId(),
                            null);




            LOGGER.debug("return donation bill ");
            //create a recurring payment if it exists
            if( makeADonationDto.getRecurrentFlag() != null){
                if(AppConstant.Flag.YES.equals(makeADonationDto.getRecurrentFlag())){

                    try {

                        ZonedDateTime nextGenDate = ZonedDateTime.now().plusMonths(1);

                        if(AppConstant.Frequency.MONTHLY.equals(makeADonationDto.getRecurrentFrequency())){
                            nextGenDate = ZonedDateTime.now().plusMonths(1);
                        }

                        LOGGER.debug("about to create the shared ");
                        UserDonorPledge savedUserdonorPledge = userDonorPledgeService
                                .saveNew(UserDonorPledge.builder()
                                .scheduleFrequency(makeADonationDto.getRecurrentFrequency())
                                .status(AppConstant.NEW_ENTITY)
                                  .numberOfPaymentsPledged(makeADonationDto.getNumberOfPayments())
                                .nextGenerateDate(nextGenDate)
                                .lastGeneratedDate(ZonedDateTime.now())
                                        //default one as user just paid
                                        .numberOfPaymentsMade(1)
                                        .numberOfPaymentsPledged(makeADonationDto.getNumberOfPayments())
                                .amount(makeADonationDto.getAmount())
                                .bill(foundBill.get())
                                        //set the user donor pledge currency for recurring
                                        .currency(billTransaction.get().getDynamicCurrency())
                                .appUser(billTransaction.get().getAppUser())
                                .build(),
                                xUserService.getSystemAsCurrentLoggedInUser());


                        LOGGER.debug("logging transaction as the first donor saved transaction");
                        logPledgeDonationTransaction(savedUserdonorPledge, billTransaction.get());

                    }catch (Exception e){
                        LOGGER.error(e.getMessage());
                    }
                }
            }



            return billTransaction;

        }



        return Optional.empty();
    }

    @Override
    public List<UploadedFileRowDto> uploadBillTransactions(UploadedBillTemplateDto uploadedBillTemplateDto,
                                                           UploadBatchDto uploadBatchDto,
                                                           XCurrentAppUserDto xCurrentAppUserDto) {


        List<UploadedFileRowDto> failedFileRowDtos = new ArrayList<>();

        List<BillTransaction> billTransactions = new ArrayList<>();
        List<UploadBatchConsumer> uploadBatchConsumers = new ArrayList<>();
        List<BigDecimal> fees = new ArrayList<>();
        BigDecimal total = new BigDecimal(0.0);

        // Retrieve the Bill Object
        Bill bill = uploadedBillTemplateDto.getBill();

        // Retrieve the Total Amount for the Bill
        // Get the sum from the BillItem for a Bill Template for a Biller
        Optional<List<BillItem>> billItemOptional = billItemService
                .getRepository()
                .findByBill(bill);

        LOGGER.info("******* BilItems Retrieved Count {} ****",
                billItemOptional.get().size());


        LOGGER.info("******* Charge Fees {} ****", fees);
        // Retrieve the Biller charge on the bill, if any
        Optional<List<Charge>> chargeList = billChargeService
                .getRepository()
                .findChargeByBillTemplate(bill);
        if (chargeList.isPresent()) {

            LOGGER.debug("size of charge list gotten is {} ", chargeList.get().size());
            // Add the Biller Charges is any to the list
            chargeList.get().stream().forEach(charge1 -> {
                fees.add(charge1.getAmount());
            });
        }


        LOGGER.debug("after adding biller charges");

        //compute static total
        BigDecimal staticTotal = new BigDecimal(0);

        //check if it is static compute the amount as they already exist in the database
        if (bill.getBillType().getId().equals(AppConstant.BillType.STATIC)) {

            staticTotal = billItemService
                    .getRepository()
                    .computeTotalBillItemByBill(bill)
                    .get();


            LOGGER.info("******* Bill Item Fees  {} ****", fees);

        }

        // Get the default payment status of not paid
        Optional<PaymentStatus> paymentStatus = paymentStatusService
                .findByID(AppConstant
                        .PaymentStatus.NOT_PAID);

        LOGGER.info("******* Payment Method: {} ****", paymentStatus);


        for (BigDecimal fee : fees)
            total = total.add(fee);

        //if it is static add the static total
        if (bill.getBillType().getId().equals(AppConstant.BillType.STATIC)) {
            LOGGER.debug("adding static total constant {} ", staticTotal);
            total = total.add(staticTotal);
            LOGGER.debug("total is {} ", total);
        }
        final BigDecimal currentTotal = total;

        boolean createdNewBatch = false;
        UploadBatch uploadBatch = null;

        //create a batch the hold the upload here
        if(uploadBatchDto != null && uploadBatchDto.getId() == null){
            uploadBatch =
                    UploadBatch.builder()
                            .batchStartDate(uploadBatchDto.getBatchStartDate())
                            .customBillHeader((uploadBatchDto.getCustomBillHeader() != null
                                    && uploadBatchDto.getCustomBillHeader().trim() != "")? uploadBatchDto.getCustomBillHeader() :  null)
                            .batchEndDate(uploadBatchDto.getBatchEndDate())
                            .bill(bill)
                            .recurrentFlag(uploadBatchDto.getRecurrentFlag())
                            .billHeaderTemplate(uploadBatchDto.getBillHeaderTemplate())
                            .recurrentFrequency(uploadBatchDto.getRecurrentFrequency())
                            .status(AppConstant.NEW_ENTITY)
                            .build();

            LOGGER.debug("about to save new upload batch for the bill upload");
            uploadBatch = uploadBatchService.saveNew(uploadBatch, xCurrentAppUserDto);
            LOGGER.debug("after saving upload batch for the transaction");

            //created a new batch
            createdNewBatch = true;
        }

        //find the upload batch for reoccurring batches
        if(!createdNewBatch && uploadBatchDto != null){
            Optional<UploadBatch> found = uploadBatchService.findByID(uploadBatchDto.getId());
            if(found.isPresent()){
                uploadBatch = found.get();
            }
        }


        HashMap<String, UserDonorPledge> userDonorPledgeHashMap = new HashMap<>();

        LOGGER.debug("total at this point is {} ", total);

        // 1. Create all The entities from the UploadedFileRowDto
        UploadBatch finalUploadBatch = uploadBatch;
        uploadedBillTemplateDto.getUploadedFileRowDtos()
                .stream()
                .forEach(uploadFileDto -> {

                    loggerUtil.logData(uploadFileDto);
                    //first get the current total in the system
                    BigDecimal itemTotal = currentTotal;


                    // Do some gymnastics around here for the user creation/check
                    AppUser appUser = validateOrCreateNewUser(uploadFileDto.getEmail(),
                            uploadFileDto.getPhoneNumber(),
                            uploadFileDto.getMemberFirstName(),
                            uploadFileDto.getMemberLastName(),
                            uploadFileDto.getMemberRegistrationNumber(),
                            uploadFileDto.getMemberAddress(),
                            xCurrentAppUserDto
                    );

                    LOGGER.info("******* Current App User : {} ****", appUser);
                    if (bill.getBillType().getId().equals(AppConstant.BillType.DYNAMIC)) {

                        LOGGER.debug("dynamic amount calculation");
                        HashMap<String, BigDecimal> customAmounts =
                                uploadFileDto.getDynamicBillItems();
                        //get the custom amounts passed in
                        BigDecimal customTotal = new BigDecimal(0);
                        LOGGER.debug("custom amounts {} ", customAmounts);

                        for (String key : customAmounts.keySet()) {

                            LOGGER.debug("this is the key {} ", key);
                            BigDecimal amount = customAmounts.get(key);
                            LOGGER.debug("amount found is {} ", amount);
                            customTotal = customTotal.add(amount);
                        }

                        LOGGER.debug("item total before addition {} ", itemTotal);
                        itemTotal = itemTotal.add(customTotal);
                        LOGGER.debug("dynamic total here is {} ", customTotal);
                        LOGGER.debug("finished adding the custom totals of the dynamic line items");
                    }


                    LOGGER.info("******* Total Amount {} ****", itemTotal);
                    String extraInvoiceData = null;
                    if(uploadFileDto.getExtraInvoiceData() != null){

                        if(uploadFileDto.getExtraInvoiceData().keySet().size() > 0){

                            extraInvoiceData = new Gson().toJson(uploadFileDto.getExtraInvoiceData());
                        }
                    }

                    LOGGER.info("******* Started Building Bill Transaction : {} ****");
                    BillTransaction billTransaction = BillTransaction.builder()
                            .amountPayable(itemTotal)
                            .bill(bill)
                            .issueDate(convertStringDateToDate(uploadFileDto.getBillStartDate()))
                            .expiredDate(convertStringDateToDate(uploadFileDto.getBillEndDate()))
                            .dueDate(convertStringDateToDate(uploadFileDto.getBillDueDate()))
                            .memberUniqueNumber(uploadFileDto.getMemberRegistrationNumber())
                            .billItemUuid(null)
                            .billReference(generateRef(uploadFileDto.getMemberFirstName()))
                            .paymentStatus(paymentStatus.get())
                            .dynamicBillItems(null)
                            //saves the extra invoice data used to present the bill
                            .extraInvoiceData(extraInvoiceData)
                            .nameOnReciept(uploadFileDto.getNameToAppearOnInvoice())
                            .customBillHeader((finalUploadBatch != null && finalUploadBatch.getCustomBillHeader() != null)? finalUploadBatch.getCustomBillHeader() : null)
                            .appUser(appUser)
                            .uploadBatch(finalUploadBatch)
                            .status(AppConstant.NEW_ENTITY)
                            .build();


                    Optional<UserDonorPledge> foundUserDonorPledge ;
                    if(uploadFileDto.getUserDonorPledgeId() != null){

                        LOGGER.debug("donor pledge id is not null saving a log of the generated transaction");

                       foundUserDonorPledge =
                                userDonorPledgeService.findByID(uploadFileDto.getUserDonorPledgeId());

                        if(foundUserDonorPledge.isPresent()){
                            userDonorPledgeHashMap.put(billTransaction.getBillReference(),
                                    foundUserDonorPledge.get());

                            if(foundUserDonorPledge.get().getCurrency() != null){
                                billTransaction.setDynamicCurrency(foundUserDonorPledge.get().getCurrency());

                            }
                           }
                    }

                    //this block adds the custom month for the mail, for instance if the user uploads a bill called
                    //custom one and it is a recurrent for the month of january the bill will state
                    //custom one (January)
                    if(finalUploadBatch != null && AppConstant.Flag.YES.equals(finalUploadBatch.getRecurrentFlag())){

                        ZonedDateTime scheduledDate = ZonedDateTime.now();

                        if(uploadBatchDto != null ){
                            if(uploadBatchDto.getCurrentUpdateDate() != null){
                                scheduledDate = uploadBatchDto.getCurrentUpdateDate();
                            }
                        }

                        //find the last upload schedule
                        if(AppConstant.Frequency.MONTHLY.equals(finalUploadBatch.getRecurrentFrequency())){

                            DateTimeFormatter format = DateTimeFormatter.ofPattern("MMM");
                            billTransaction.setCustomBillHeader(billTransaction.getCustomBillHeader()
                                    + " ("+scheduledDate.format(format) +")" );

                        }else if(AppConstant.Frequency.YEARLY.equals(finalUploadBatch.getRecurrentFrequency())){

                            DateTimeFormatter format = DateTimeFormatter.ofPattern("yyyy");
                            billTransaction.setCustomBillHeader(billTransaction.getCustomBillHeader()
                                    + " ("+scheduledDate.format(format) +")" );

                        }

                        LOGGER.debug("custom header for that bill is {} ", billTransaction.getCustomBillHeader());
                    }


                    UploadBatchConsumer uploadBatchConsumer =
                            UploadBatchConsumer.builder()
                                    .uploadBatch(finalUploadBatch)
                                    .status(AppConstant.NEW_ENTITY)
                                    .uniqueId(billTransaction.getMemberUniqueNumber())
                                    .appUser(appUser)
                                    .build();

                    //check if it is a dynamic field and add the serialized item
                    if (bill.getBillType().getId().equalsIgnoreCase(AppConstant.BillType.DYNAMIC)) {

                        String dynamicBillItems = gson.toJson(uploadFileDto.getDynamicBillItems());
                        LOGGER.debug("dynamic json to be saved is {} ", dynamicBillItems);
                        uploadBatchConsumer.setConsumerDynamicField(dynamicBillItems);
                        billTransaction.setDynamicBillItems(dynamicBillItems);

                    }

                    uploadBatchConsumers.add(uploadBatchConsumer);
                    billTransactions.add(billTransaction);


                });
        //Implement the Batch save implementation
        //Process in batches of 250

        List<BillTransaction> subList = null;
        List<AlertNotification> alertNotificationSubList = null;
        // Batch size setup
        int startPos = 0, endPos = BATCH_SIZE;
        while (true) {

            LOGGER.info("******* Start -> {}\nEnd -> {} ****", startPos, endPos);

            subList = billTransactions.subList(startPos, Math.min(billTransactions.size(), endPos));

            // Adjust to the next positioning
            startPos = endPos;
            endPos += BATCH_SIZE;

            // Save the Bill Transaction List
            List<BillTransaction> savedList = 
                    billTransactionService.saveNew(subList, xCurrentAppUserDto);

            LOGGER.debug("getting the saved list from the db and creating " +
                    "transaction notifications");
            // Send Bill upload notification
            for (BillTransaction bt : savedList){
                xNotificationService.createBillTransactionNotification(bt, xCurrentAppUserDto, true);

                //check if it is there is a donor pledge attached to this bill
                UserDonorPledge userDonorPledge =
                        userDonorPledgeHashMap.get(bt.getBillReference());

                if(userDonorPledge != null){
                    LOGGER.debug("about logging the user donor pledge transactions");
                    logPledgeDonationTransaction(userDonorPledge, bt);
                }

            }
            if (billTransactions.size() < startPos)
                break;
        }

        //if it is a new batch add the consumers
        if(createdNewBatch){
            LOGGER.debug("new batch sending to create the initial consumer batch upload templates");
            //send upload batch consumers to be created async
            xUploadBatchService.saveUploadBatchConsumers(uploadBatchConsumers, xCurrentAppUserDto);
        }


        return failedFileRowDtos;
    }

    @Override
    public Optional<CustomBillDtoWrapper> findBillTransactionBreakdown(String billTransactionId) {

        // Get the BillTransaction Object
        Optional<BillTransaction> billTransaction = billTransactionService.findByID(billTransactionId);
        // Get the Bill for the Transaction
        Bill bill = billTransaction.get().getBill();
        // Get the BillItem using the retrieved bill
        Optional<List<BillItem>> billItemList =
                billItemService.getRepository().findByBill(bill);
        // Get the Total Payable Amount
        BigDecimal amountPayable = billTransaction.get().getAmountPayable();
        // Get the charges for the Bill
        Optional<List<Charge>> chargeList =
                billChargeService.getRepository().findChargeByBillTemplate(bill);

        HashMap<String, Double> customItemsPrices = new HashMap<>();

        if (bill.getBillType().getId().equals(AppConstant.BillType.DYNAMIC)) {
            LOGGER.debug("dynamic bill, so trying to build a hashmap from the stored data");
            LOGGER.debug("this iis the stored string {} ", billTransaction.get().getDynamicBillItems());
            customItemsPrices = (HashMap<String, Double>)
                    gson.fromJson(billTransaction.get()
                            .getDynamicBillItems(), HashMap.class);
        }

        //buld the bill items list

        List<CustomBillItemDto> customBillItemDtos = new ArrayList<>();

        //add all the bill items to the list
        if (billItemList.isPresent()) {

            LOGGER.error("item list present");

            //customItemsPrices.get(billItem.getName())
            if (bill.getBillType().getId().equals(AppConstant.BillType.DYNAMIC)) {

                LOGGER.debug("bill is dynamic");
                for (String key : customItemsPrices.keySet()) {

                    LOGGER.error("before the loop");
                    String description = "";
                    for(BillItem item : billItemList.get()){
                        if(key.equalsIgnoreCase(item.getName()) ||
                                key.equalsIgnoreCase(item.getDescription())){
                            description = item.getDescription();
                            LOGGER.error("before the break");
                            break;
                        }
                    }

                    LOGGER.error("after the inner loop");
                    Double am = customItemsPrices.get(key);
                    BigDecimal itemAmount = new BigDecimal(am, MathContext.DECIMAL64);
                    LOGGER.debug("item amount is {} ", itemAmount);

                    String formattedAmountWithCurrency = billTransaction.get().getTransactionCurrencySymbol() +
                            AppConstant.decimalFormat.format(itemAmount);

                    LOGGER.debug("name {} , amount {} , formattedAmount with Currncy {} , " +
                            "description {} ", key, itemAmount, formattedAmountWithCurrency, description);
                    customBillItemDtos.add(CustomBillItemDto.builder()
                            .name(key)
                            .amount(itemAmount)
                            .formattedAmountWithCurrency(formattedAmountWithCurrency)
                            .description(description)
                            .build());
                }

            } else {

                LOGGER.debug("bill is not dynamic");

                final String symbol = billTransaction.get().getTransactionCurrencySymbol();

                LOGGER.debug("generated symbol is {} ", symbol);

                for(BillItem billItem : billItemList.get()){
                    CustomBillItemDto item =
                            CustomBillItemDto.builder()
                                    .name(billItem.getName())
                                    .amount(billItem.getAmount())
                                    .description((billItem.getDescription() != null) ? billItem.getDescription() : " ")
                                    .formattedAmountWithCurrency(symbol +
                                            AppConstant.decimalFormat.format(billItem.getAmount()))
                                    .build();

                    LOGGER.debug("added item {} ", item.toString());
                    customBillItemDtos.add(item);


                }
               /* customBillItemDtos.addAll(billItemList.get().stream().map(billItem -> CustomBillItemDto.builder()
                        .name(billItem.getName())
                        .amount(billItem.getAmount())
                        .description((billItem.getDescription() != null) ? billItem.getDescription() : " ")
                        .formattedAmountWithCurrency(symbol +
                                AppConstant.decimalFormat.format(billItem.getAmount()))
                        .build()).collect(Collectors.toList()));*/
            }

        }else LOGGER.debug("item list not present");


        //adds all the charges lastly to the list
        if (chargeList.isPresent()) {

            customBillItemDtos.addAll(chargeList.get().stream().map(charge -> CustomBillItemDto.builder()
                    .name(charge.getName())
                    .description("")
                    .amount(charge.getAmount())
                    .formattedAmountWithCurrency(AppConstant.decimalFormat.format(charge.getAmount()))
                    .build()).collect(Collectors.toList()));
        }


        // Build the CustomBillDto
        CustomBillDto customBillDto = CustomBillDto.builder()
                .billDto(billService.entity2DTO(bill))
                .billItemDto((List<BillItemDto>) billItemService.entities2DTOs(billItemList.get()))
                .chargeDto((List<ChargeDto>) chargeService.entities2DTOs(chargeList.get()))
                .customBillItemDtos(customBillItemDtos)
                .build();
        // Build the CustomBillDtoWrapper
        CustomBillDtoWrapper customBillDtoWrapper = CustomBillDtoWrapper.builder()
                .customBillDto(customBillDto)
                .amountPayable(amountPayable)
                .build();

        customBillDtoWrapper.setTransactionCurrencySymbol(billTransaction.get().getTransactionCurrencySymbol());

        // Return the customBillWrapper
        return Optional.of(customBillDtoWrapper);
    }

    @Override
    public Charge getConvinienceCharge(Currency currency) {

        Charge convineinceCharge;

        if(currency == null){
            //use the default naira for legacy support
            convineinceCharge = chargeService.getRepository().findHiddenByCurrencyId(true,
                    AppConstant.Currency.NAIRA).get(0);

        }else{

            convineinceCharge = chargeService.getRepository().findHiddenByCurrencyId(true,
                    currency.getId()).get(0);
        }



        return convineinceCharge;
    }

    @Override
    public UploadedFileRowDto createQuickBillTransaction(UploadedBillTemplateDto uploadedBillTemplateDto,
                                                         QuickBillDto quickBillDto,
                                                         XCurrentAppUserDto xCurrentAppUserDto) {

        LOGGER.debug("about to find biller by user id {} ", xCurrentAppUserDto.getCurrentUserId());
        Optional<Biller> optionalBiller =
                xBillerService.findBillerByUserId(xCurrentAppUserDto.getCurrentUserId());

        Optional<Bill> bill = xBillerService.getBillByNameAndBiller(AppConstant.QUICK_BILL,
                optionalBiller.get().getId());


        LOGGER.debug("found biller {} ", optionalBiller.get());
        if (!bill.isPresent()) {

            List<BillItemDto> items = new ArrayList<>();
            items.add(BillItemDto.builder()
                    .amount(new BigDecimal(0))
                    .name(AppConstant.QUICK_BILL)
                    .description("quick bill")
                    .build());

            LOGGER.debug("bill not present creating, quick bill for the user");

            bill = xBillService.createBill(CustomBillDto.builder()
                    .billDto(BillDto
                            .builder()
                            .billerId(optionalBiller.get().getId())
                            .allowPartialPayment(false)
                            .billNotificationFrequency(1)
                            .notificationOffSet(3)
                            .billCategoryId(AppConstant.BillCategory.OTHERS)
                            .billTypeId(AppConstant.BillType.DYNAMIC)
                            .name(AppConstant.QUICK_BILL)
                            .recurrentFlag(false)
                            .processingFeeBurdenBearerTypeId(AppConstant.ProcessingFeeBurdenBearerType.BILLER)
                            .build())
                    .billItemDto(items)
                    .minimumPercentageForFirstInstallment(0)
                    .smsNotificationEnabled(true)
                    .notificationOffset(3)
                    .chargeDto(new ArrayList<>())
                    .build(), xCurrentAppUserDto);

            LOGGER.debug("finished creating bill");

        }

        LOGGER.debug("this is the quick bill {} ", bill.get());
        LOGGER.debug("updating request with the bill dto");
        uploadedBillTemplateDto.setBill(bill.get());

        //quick bill create an upload batch for the quick bill

        if(bill.isPresent()){

            UploadBatchDto uploadBatchDto = UploadBatchDto.builder()
                    .customBillHeader(quickBillDto.getDescription())
                    .batchStartDate(ZonedDateTime.ofInstant(quickBillDto.getStartDate().toInstant(), ZoneId.systemDefault()))
                    .billId(bill.get().getId())
                    .recurrentFlag(AppConstant.Flag.NO)
                    .build();


            List<UploadedFileRowDto> uploadedFileRowDtos =
                    uploadBillTransactions(uploadedBillTemplateDto,
                            uploadBatchDto,
                            xCurrentAppUserDto);

            LOGGER.debug("uploaded file dtos for the dynamic is {} ", uploadedFileRowDtos);
            if (uploadedFileRowDtos.size() > 0) {
                return uploadedFileRowDtos.get(0);
            }

        }

        return null;
    }

    public Optional<BillTransaction> findBillTransactionByRef(String billTransactionRef) {
        /*Optional<BillTransaction> billTransaction = billTransactionService
                .getRepository()
				.findUnpaidBillTransactionByBillReferenceOrMemberId(billTransactionRef);

		return Optional.of(billTransactionService.entity2DTO(billTransaction.get()))*/
        ;
        Optional<BillTransaction> billTransaction = billTransactionService
                .getRepository()
                .findBillTransactionByBillReference(billTransactionRef);
        return billTransaction;
    }


    private static ZonedDateTime convertStringDateToDate(String strDate) {
        LOGGER.debug("strDate {}", strDate);
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
        try {
            final ZonedDateTime zonedDateTime = ZonedDateTime.ofInstant(sdf.parse(strDate).toInstant(), ZoneId.systemDefault());
            LOGGER.debug("zonedDateTime {}", zonedDateTime);
            return zonedDateTime;
        } catch (ParseException e) {
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public Optional<UserDonorPledge> withdrawPledge(String pledgeId, XCurrentAppUserDto xCurrentAppUserDto) {

        LOGGER.debug("about to cancel the pledge with id {} ", pledgeId);

        if(pledgeId == null) throw new CustomIllegalArgumentException("pledgeId" , "null");

        Optional<UserDonorPledge> foundPledge =  userDonorPledgeService.findByID(pledgeId);

        if(!foundPledge.isPresent()) throw  new ModelNotFoundException("invalid pledge");

        try{

            LOGGER.debug("about canceling the found pledge");

            UserDonorPledge pledge = foundPledge.get();
            pledge.setStatus(AppConstant.PledgeStatus.STATUS_CANCELED);
            pledge = userDonorPledgeService.saveUpdate(pledge, xCurrentAppUserDto);

            return Optional.of(pledge);

        }catch (Exception e){

            LOGGER.error(e.getMessage());

        }

        return Optional.empty();
    }

    @Override
    public BigDecimal getBillCommissionPercentage(Bill bill, Currency currency) {

        List<CustomBillCommissionSetup> customBillCommissionSetups =
                customBillCommissionSetupService.getRepository().findByBillAndCurrencyAndActive(bill,
                currency, true);

        if(customBillCommissionSetups.size() > 0){

            return customBillCommissionSetups.get(0).getCommissionPercentage();
        }

        return new BigDecimal(0);
    }

    @Override
    public Charge getBillConvenienceCharge(Bill bill, Currency currency) {

        LOGGER.debug("about to get the convenience charge for the bill with id {} ", bill.getId());


        if(AppConstant.SysRevenueType.REVENUE_TYPE_CONVENIENCE_FEE.equals(bill.getSysRevenueType().getId())){

            //check if a custom revenue was specified else will return the default system convenience charge
            List<CustomBillConvenienceFee> customBillConvenienceFees =
                    customBillConvenienceFeeService.getRepository()
                    .findByCurrencyAndBillAndActive(currency, bill, true);

            //use system default for currency
            if(customBillConvenienceFees.size() < 1){

                return getConvinienceCharge(currency);

                //else use the custom defined charge
            }else{

                return Charge.builder()
                        .amount(customBillConvenienceFees.get(0).getConvenienceAmount())
                        .biller(bill.getBiller())
                        .hidden(false)
                        .currency(currency)
                        .name("Convenience Charge")
                        .status(AppConstant.NEW_ENTITY)
                        .build();
            }

            //if it is a commission type return 0 as the convenience charge as the default strategy is not to make money from the convenience
        }else if(AppConstant.SysRevenueType.REVENUE_TYPE_COMMISSION.equals(bill.getSysRevenueType().getId())){

            return  Charge.builder()
                    .amount(new BigDecimal(0))
                    .biller(bill.getBiller())
                    .hidden(false)
                    .currency(currency)
                    .name("Convenience Charge")
                    .status(AppConstant.NEW_ENTITY)
                    .build();
        }


        return getConvinienceCharge(currency);
    }

    @Override
    public void resendUserActivationEmails() {


        //get all new user notifications
        Optional<AlertNotification> foundNotifications = alertNotificationService.getRepository()
                .findByValueHolderAndPurpose("81B3041A6CE64859AD6594C92E97D31A",
                        AppConstant.UserAccountNotificationType.FIRST_TIME_LOGIN.name());

        if(foundNotifications.isPresent()){

          //  LOGGER.debug("size of new users to be sent is {} ", foundNotifications.get().size());

          //  for(AlertNotification alertNotification : foundNotifications.get()){

            AlertNotification alertNotification = foundNotifications.get();

                LOGGER.debug("sending notification for user {} ", alertNotification.getValueHolder());
                Map<String, String> optionalData = new HashMap<>();
                // Populate the map with the token, and bill transaction
                optionalData.put(XNotificationServiceImpl.OPTIONAL_DATA_KEY_TOKEN,
                        alertNotification.getToken());

                // Send User Creation Notification
                xNotificationService.sendNotification(
                        AppConstant.NotificationType.SYSTEM_NEW_CONSUMER,
                        alertNotification.getValueHolder(),
                        optionalData);

                LOGGER.debug("finished sending the notification");
           // }
        }

    }

    // Perform some interesting things here
    private AppUser validateOrCreateNewUser(final String email,
                                            final String phoneNumber,
                                            final String firstName,
                                            final String lastName,
                                            final String membershipNo,
                                            final String address,
                                            final XCurrentAppUserDto xCurrentAppUserDto) {

        AppUser appUser = xUserService.findByEmailOrPhoneNumber(phoneNumber, email);

        if (appUser != null) {
            // Update the user address if it does not exist
            xConsumerService.updateConsumerUserAddress(appUser, address, xCurrentAppUserDto);
            //Clement to Josiah
            //check if the record uploaded is same with the one in the db or else trigger account merge options
            //for this user ...

            //check if user has role consumer, if not add the role to user also
            //this will help enable dual login as both customer and biller
            LOGGER.debug("checking if user is in the required group consumer");
            List<AppGroupUser> appGroupUsers = appGroupUserService.getRepository().findAppGroupUserByAppGroupUser(appUser.getId(),
                    AppConstant.GroupConstant.CONSUMER);

            if(appGroupUsers.size() < 1){

                LOGGER.debug("user doesn't have the required group," +
                        " will now add user to customer group");

                Optional<AppGroup> consumerGroup =
                        appGroupService.findByID(AppConstant.GroupConstant.CONSUMER);

                if(consumerGroup.isPresent()){
                    try{
                        appGroupUserService.saveNew(AppGroupUser.builder()
                                .appGroup(consumerGroup.get())
                                .appUser(appUser)
                                .status(AppConstant.NEW_ENTITY)
                                .build(), xUserService.getSystemAsCurrentLoggedInUser());

                        LOGGER.debug("finished adding the group permission to the user");

                    }catch (Exception e){

                        LOGGER.error("this error should never occur, unable to add the cconsumer group to the user");
                    }

                }
            }


            return appUser;
        }


        LOGGER.debug("-------- email {}, phoneNumber {}, address {}", email, phoneNumber, address);

        LOGGER.debug("user is null, will create another user");
        // Create a new user account if the user do not exists
        BillerConsumerUserAccountDto billerConsumerUserAccountDto = BillerConsumerUserAccountDto.builder()
                .email(email)
                .firstName(firstName)
                .lastName(lastName)
                .phoneNumber(phoneNumber)
                .password("")
                .middleName("")
                .fileName("")
                .fileType("")
                .addressLine1(address)
                .build();

        LOGGER.debug("about to create user {}", billerConsumerUserAccountDto);
        //this creates user
        appUser = xConsumerService.createConsumerUser(billerConsumerUserAccountDto, xCurrentAppUserDto).get();

        String token = ID.generateUUIDString();
        //create a new user login notification

        LOGGER.debug("finished gen token");
        //save the alert notification for new login users
        alertNotificationService.saveNew(AlertNotification.builder()
                .token(token)
                .checksum("checksum")
                .purpose(AppConstant.UserAccountNotificationType.FIRST_TIME_LOGIN.name())
                .valueHolder(appUser.getId())
                .status(AppConstant.NEW_ENTITY)
                .build(), xCurrentAppUserDto);


        Map<String, String> optionalData = new HashMap<>();

        LOGGER.debug("finished saving alert");
        // Populate the map with the token, and bill transaction
        optionalData.put(XNotificationServiceImpl.OPTIONAL_DATA_KEY_TOKEN, token);

        // Send User Creation Notification
        xNotificationService.sendNotification(
                AppConstant.NotificationType.SYSTEM_NEW_CONSUMER,
                appUser.getId(),
                optionalData);

        LOGGER.debug("sending the notification");


        LOGGER.debug("returning the user {} ", appUser.getId());

        return appUser;
    }


    private static String generateRef(String name) {
        Random random = new Random();
        String letters = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
        Integer n = 1000000 + random.nextInt(9999999);
        String transValue = "";

        transValue += name.substring(0, (name.length() < 3)
                ? name.length() : 3)
                .toUpperCase();

        transValue += "-";
        for (int i = 3; i > 0; --i) {
            transValue += letters.charAt(random.nextInt(26));
        }
        transValue += n.toString();
        LOGGER.info(transValue);
        return transValue;
    }

    @Override
    public ConsumerDashBoardStatDto getConsumerDashBoardStatDto(String userId) {

        ZonedDateTime currentDate = ZonedDateTime.now();
        final ConsumerDashBoardStatDto consumerDashBoardStatDto = ConsumerDashBoardStatDto.builder()
                .newBillsCount(billTransactionService.getRepository().findNewTransactionsForUser(userId, currentDate))
                .overDueBillsCount(billTransactionService.getRepository().findOverDueTransactionsForUser(userId, currentDate))
                .upcomingBillsCount(billTransactionService.getRepository().findUpcomingTransactionsForUser(userId, currentDate))
                .build();

        return consumerDashBoardStatDto;
    }

    @Override
    public Optional<BillTransaction> findBillTransaction(String billTransactionId) {
        LOGGER.debug("Going to the find Bill Transaction");
        return billTransactionService.findByID(billTransactionId);
    }

    @Override
    public Optional<List<BillItem>> getAllBillItemByBill(Bill bill) {
        Optional<List<BillItem>> billItemList = xBillService.findBillItemByBill(bill);
        return billItemList;
    }


    @Override
    public long getPaidBillByBiller(String billerId) {
        Optional<Long> paidBillCount = billTransactionService
                .getRepository()
                .findByBillCountWithBillerId(billerId, AppConstant.PaymentStatus.PAID);
        LOGGER.debug("Paid Bill: {}", paidBillCount.get());
        return (paidBillCount.isPresent()) ? paidBillCount.get() : 0;
    }

    @Override
    public long getUnPaidBillByBiller(String billerId) {
        Optional<Long> unPaidBillCount = billTransactionService
                .getRepository()
                .findByBillCountWithBillerId(billerId, AppConstant.PaymentStatus.NOT_PAID);
        LOGGER.debug("UnPaid Bill: {}", unPaidBillCount.get());
        return (unPaidBillCount.isPresent()) ? unPaidBillCount.get() : 0;
    }

    @Override
    public BigDecimal getTotalPaidTransactionVolumeByBiller(String billerId) {
        Optional<BigDecimal> totalTransVolume = billTransactionService
                .getRepository()
                .findPendingTransactionVolumeWithBillerId(billerId, AppConstant.PaymentStatus.PAID);
        //LOGGER.debug("Total Paid Transaction {}", totalUnPaidTransactionVolume.get());
        //LOGGER.debug("Total transaction Volume {}",totalTransVolume.get());
        return (totalTransVolume.isPresent()) ?
                totalTransVolume.get()
                : new BigDecimal(0.0);
    }

    @Override
    public BigDecimal getTotalUnPaidTransactionVolumeByBiller(String billerId) {
        Optional<BigDecimal> totalUnPaidTransactionVolume = billTransactionService
                .getRepository()
                .findPendingTransactionVolumeWithBillerId(billerId, AppConstant.PaymentStatus.NOT_PAID);
        LOGGER.debug("Unpaid Total Unpaid Transaction {}", totalUnPaidTransactionVolume.get());

        return (totalUnPaidTransactionVolume.isPresent()) ?
                totalUnPaidTransactionVolume.get()
                : new BigDecimal(0.0);
    }

    private BillTransactionDto billTransaction2Dto(BillTransaction billTransaction){
        return  billTransactionService.entity2DTO(billTransaction);
    }



    @Override
    public boolean logServiceTransactionCallBack(ServiceCallBackRequestDto serviceCallBackRequestDto)
            throws ServiceTransactionCallBackException {


        //first find the transaction by the transaction reference
        BillTransaction foundBillTransaction =
                billTransactionService.getRepository().findBillTransactionByBillReference(serviceCallBackRequestDto.getTransactionReference())
                .orElseThrow(() -> new ServiceTransactionCallBackException("Transaction reference '"+serviceCallBackRequestDto.getTransactionReference()+"' does not exist") );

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

        if(!calculatedHash.equalsIgnoreCase(serviceCallBackRequestDto.getRequestHash())){

            throw new ServiceTransactionCallBackException("Invalid transaction hash");
        }


        if(!serviceCallBackRequestDto.getTransactionStatus()){
            try{

                LOGGER.debug("transaction failed will set an offline service monitor");
                xOfflineServiceNotificationJobService
                        .createOfflineServiceNotificationJob(foundService);

            }catch (Exception e){

                LOGGER.error(e.getMessage());
            }


        }



        //update transaction with the current
        foundBillTransaction.setExternalServiceResponseStatus(serviceCallBackRequestDto.getTransactionStatus());
        foundBillTransaction.setExternalServiceResponseMessage(serviceCallBackRequestDto.getStatusMessage());

        try{

            LOGGER.debug("about updating transaction status");
            billTransactionService
                    .saveUpdate(foundBillTransaction, xUserService.getSystemAsCurrentLoggedInUser());

            LOGGER.debug("finished updating transaction status");


        }catch (Exception e){
            LOGGER.error(e.getMessage());
            throw new ServiceTransactionCallBackException("unable to process call back at the moment");
        }

        return true;
    }

    @Override
    public List<BillTransactionDto> findAllPaidTransactionsByBillId(String billId){

        LOGGER.debug("about to find all bill transactions by bill id {} ", billId);

        if(billId == null || billId.isEmpty()){

            LOGGER.error("null bill id passed");
            return  new ArrayList<>();

        }

       List<BillTransaction> foundTransactions = billTransactionService.getRepository().findAllBillTransactionByBillId(billId,
                AppConstant.PaymentStatus.PAID);

        List<BillTransactionDto> paidBillTransactions =
                foundTransactions.stream().map(this::billTransaction2Dto).collect(Collectors.toList());

        paidBillTransactions = paidBillTransactions.stream()
                .map(this::addPaidTransactionDetails).collect(Collectors.toList());

        return paidBillTransactions;
    }

    @Override
    public Optional<List<BillTransaction>> findAllPaidBillByBiller(String billerId) {
        LOGGER.debug("Checking for existing biller Id {}", billerId);

        if (billerId == null || billerId.isEmpty()) {
            LOGGER.debug("No Biller ID is supplied {}", billerId);
            return Optional.empty();
        }

        Optional<List<BillTransaction>> billTransactions = billTransactionService
                .getRepository()
                .findAllBillTransactionWithBillerId(billerId, AppConstant.PaymentStatus.PAID);

        LOGGER.debug("Found {} Paid Bill(s) ", billTransactions.isPresent());

        return billTransactions;
    }

    @Override
    public Optional<List<BillTransaction>> findAllUnPaidBillByBiller(String billerId) {
        LOGGER.debug("Checking for existing biller Id {}", billerId);

        if (billerId == null || billerId.isEmpty()) {
            LOGGER.debug("No Biller ID is supplied {}", billerId);
            return Optional.empty();
        }

        Optional<List<BillTransaction>> billTransactions =
                billTransactionService
                        .getRepository()
                        .findAllBillTransactionWithBillerId(billerId, AppConstant.PaymentStatus.NOT_PAID);

        LOGGER.debug("Found {} Pending Bill(s) ", billTransactions.get().size());

        return billTransactions;
    }

    @Override
    public Optional<List<BillTransaction>> findAllPartPaymentBillByBiller(String billerId) {
        LOGGER.debug("Checking for existing biller Id {}", billerId);

        if (billerId == null || billerId.isEmpty()) {
            LOGGER.debug("No Biller ID is supplied {}", billerId);
            return Optional.empty();
        }

        Optional<List<BillTransaction>> billTransactions =
                billTransactionService
                        .getRepository()
                        .findAllBillTransactionWithBillerId(billerId, AppConstant.PaymentStatus.PARTIAL);

        LOGGER.debug("Found {} Pending Bill(s) ", billTransactions.get().size());

        return billTransactions;
    }

    @Override
    public Optional<List<BillTransaction>> findAllOfflinePaymentBillByBiller(String billerId) {
        LOGGER.debug("Checking for existing biller Id {}", billerId);

        if (billerId == null || billerId.isEmpty()) {
            LOGGER.debug("No Biller ID is supplied {}", billerId);
            return Optional.empty();
        }

        Optional<List<BillTransaction>> billTransactions =
                billTransactionService
                        .getRepository()
                        .findAllBillTransactionWithBillerId(billerId, AppConstant.PaymentStatus.PAID_OFFLINE);

        LOGGER.debug("Found {} Offline Paid Bill(s) ", billTransactions.get().size());

        return billTransactions;
    }

    @Override
    public Optional<List<BillTransaction>> findAllCancelledTransaction() {

        // Retrieve all the cancelled transactions
        Optional<List<BillTransaction>> offlinePaymentBillTransactionOptional =
                billTransactionService
                        .getRepository()
                        .findAllCancelledBillTransaction();

        LOGGER.debug("Found {} Cancelled Bill(s) ", offlinePaymentBillTransactionOptional.get().size());

        return offlinePaymentBillTransactionOptional;
    }

    @Override
    public Optional<BillerConsumerTransactionDto> getBillTransactionByBiller(String billerId) {

        // Check for the availability of the biller
        LOGGER.debug("Checking for biller Id {}", billerId);
        if (billerId == null || billerId.isEmpty()) {
            LOGGER.debug("No Biller ID is supplied {}", billerId);
            return Optional.empty();
        }

        // Retrieve the paid transactions
        Optional<List<BillTransaction>> paidBillTransactionOptional = findAllPaidBillByBiller(billerId);

        // Retrieve the unpaid transactions
        Optional<List<BillTransaction>> unpaidBillTransactionOptional = findAllUnPaidBillByBiller(billerId);

        // Retrieve the partial paid transactions
        Optional<List<BillTransaction>> partialPaymentBillTransaction = findAllPartPaymentBillByBiller(billerId);

        // Retrieve the offline paid transactions
        Optional<List<BillTransaction>> offlinePaymentBillTransaction = findAllOfflinePaymentBillByBiller(billerId);

        // Convert The paid transactions to it's corresponding DTO
        List<BillTransactionDto> paidBillTransactions = (paidBillTransactionOptional.isPresent()) ?
                (List<BillTransactionDto>) billTransactionService
                        .entities2DTOs(paidBillTransactionOptional.get()) :
                new ArrayList<>();

        //add the payment details bit
        paidBillTransactions = paidBillTransactions.stream()
                .map(this::addPaidTransactionDetails).collect(Collectors.toList());


        // Convert The unpaid transactions to it's corresponding DTO
        List<BillTransactionDto> pendingBillTransactions = (unpaidBillTransactionOptional.isPresent()) ?
                (List<BillTransactionDto>) billTransactionService
                        .entities2DTOs(unpaidBillTransactionOptional.get()) :
                new ArrayList<>();

        // Convert The partial paid transactions to it's corresponding DTO
        List<BillTransactionDto> partialBillTransactions = (partialPaymentBillTransaction.isPresent()) ?
                (List<BillTransactionDto>) billTransactionService
                        .entities2DTOs(partialPaymentBillTransaction.get()) :
                new ArrayList<>();

        // Convert The offline paid transactions to it's corresponding DTO
        List<BillTransactionDto> offlineBillTransactions = (offlinePaymentBillTransaction.isPresent()) ?
                (List<BillTransactionDto>) billTransactionService
                        .entities2DTOs(offlinePaymentBillTransaction.get()) :
                new ArrayList<>();


        //Build the BillerConsumerTransactionDto
        BillerConsumerTransactionDto billerConsumerTransactionDto =
                BillerConsumerTransactionDto.builder()
                        .paidBillTransactionDto(paidBillTransactions)
                        .pendingBillTransactionDto(pendingBillTransactions)
                        .partialPaidBillTransactionDto(partialBillTransactions)
                        .offlinePaidBillTransactionDto(offlineBillTransactions)
                        .build();

        return Optional.of(billerConsumerTransactionDto);
    }

    @Override
    public BigDecimal getDiscountedAmount(BillDiscountSetting billDiscountSetting, BigDecimal amount) {

        LOGGER.debug("discount settings exists will apply discount percentage");

        LOGGER.debug("current total before discount percentage is  {} ", amount);
        BigDecimal calculatedDiscount = (billDiscountSetting.getDiscountPercentage().divide(new BigDecimal(100)))
                .multiply(amount);

        LOGGER.debug("calculated discount {} ", calculatedDiscount);
        BigDecimal discountedCurrentTotal = amount.subtract(calculatedDiscount);
        LOGGER.debug("new amount with sub is {} ", discountedCurrentTotal);
        amount = discountedCurrentTotal;

        LOGGER.debug("discounted total {} ", amount);


        return amount;
    }

    @Override
    public boolean cancelBillTransaction(String billReferenceNumber, XCurrentAppUserDto xCurrentAppUserDto) {
        LOGGER.debug("Bill Reference Number passed for cancellation {}", billReferenceNumber);

        if (billReferenceNumber == null || billReferenceNumber.isEmpty())
            return false;

        // Fetch the BillTransaction for the supplied Bill Reference Number
        Optional<BillTransaction> billTransactionOptional = billTransactionService
                .getRepository()
                .findBillTransactionByBillReference(billReferenceNumber);

        if(billTransactionOptional.isPresent()) {
            // Update the status of the bill to Delete "D" -- Cancel
            BillTransaction bt = billTransactionOptional.get();
            bt.setStatus('D');

            LOGGER.debug("BillTransaction Status was changed to cancelled/deleted");
            try {
                billTransactionService.saveUpdate(bt, xCurrentAppUserDto);
                LOGGER.debug("BillTransaction Status was Successfully updated!");
            } catch (Exception e) {

                LOGGER.debug("BillTransaction Status was not successfully updated!");
                e.printStackTrace();
                return false;
            }

            return true;
        }

        return false;
    }


    @Inject
    private SwitchBillPaymentService switchBillPaymentService;


    @Inject
    private ServiceTempService serviceTempService;

    @Inject
    private XBillerServiceService xBillerServiceService;

    @Override
    public boolean processAllBillPendingServiceTransactions(Biller biller, XCurrentAppUserDto xCurrentAppUserDto) {

        LOGGER.debug("about to process all biller pending transactions {} ", biller.getId());

        List<BillTransaction> transactions =
                billTransactionService.getRepository().findAllPaidUnfufilledServiceRequests(biller);


        LOGGER.debug("total number found {} ", transactions.size());

        LOGGER.debug("about to loop through all the transactions to get build the service callbacks again");
        for(BillTransaction transaction : transactions){

            LOGGER.debug("about to process transaction id {} ", transaction.getId());
            //TODO: come back here and send a request again
            DateTimeFormatter dateTimeFormatter =
                    DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

            if(StringUtils.isEmpty(transaction.getExternalServiceResponseMessage())){
                LOGGER.debug("skipping transaction as status is still pending with callback url");
                continue;
            }

            ServiceTemp serviceTemp = null;

            LOGGER.debug("tracing switch bill payment which was used to pay transaction");

            LOGGER.debug("bill reference {} ", transaction.getBillReference());

            List<SwitchBillPayment> switchBillPayments =
                    switchBillPaymentService.getRepository().findSuccessfulPaymentByRef(transaction.getBillReference());

            LOGGER.debug("found a total of {} ", switchBillPayments.size());
            for(SwitchBillPayment switchBillPayment : switchBillPayments){

                Optional<ServiceTemp> found =
                        serviceTempService.getRepository().findOnePaidBySwitchTransactionId(switchBillPayment.getSwitchTransactionId());
                if(found.isPresent()){
                    serviceTemp = found.get();
                    LOGGER.debug("found a service temp will break out and use this");
                    break;
                }

            }

            if(serviceTemp != null){

                LOGGER.debug("service temp is not null will begin processing of transaction");

                //get payment details for transaction

                BillTransactionDto billTransactionDto = addPaidTransactionDetails(billTransactionService.entity2DTO(transaction));

                AdhocServiceRequest adhocServiceRequest = new Gson().fromJson(serviceTemp.getRequestJson(), AdhocServiceRequest.class);
                Optional<com.cwg.billsnpay.domain.Service> foundService = serviceService
                        .findByID(adhocServiceRequest.getServiceId());
                LOGGER.debug("adhoc service will attempt call to get service data");
                CallBackRequest callBackRequest = CallBackRequest.builder()
                        .amountPaid(transaction.getAmountPayable())
                        .customerUserId(transaction.getMemberUniqueNumber())
                        .transactionReference(transaction.getBillReference() + ":"+ID.generateRandomCharacters(4))
                        .clientId(foundService.get().getServiceClientID())
                        .email(adhocServiceRequest.getEmail())
                        .phoneNumber(adhocServiceRequest.getPhoneNumber())
                        .hash("hash")
                        .transactionDate(dateTimeFormatter.format(billTransactionDto.getDatePaid()))
                        .build();

                String pattern = String.format("%s%s%s%s%s", callBackRequest.getCustomerUserId(),
                        foundService.get().getServiceClientID(),
                        callBackRequest.getTransactionReference(),
                        callBackRequest.getAmountPaid(),
                        foundService.get().getServerGeneratedKey());

                callBackRequest.setHash(AppUtil.computeHash(pattern));


                transaction.setExternalServiceResponseMessage("");
                transaction.setExternalServiceResponseStatus(false);
                transaction.setExternalServiceRequestFlag(true);
                try{

                    LOGGER.debug("about to update transaction {} ", transaction.getId());
                    transaction = billTransactionService.saveUpdate(transaction, xCurrentAppUserDto);
                    //send to service
                    //update billTransaction
                    LOGGER.debug("sending call back directly");
                    Optional<CallBackResponse> callBackResponseOptional = xBillerServiceService
                            .sendCallBack(callBackRequest, foundService.get());


                    if(callBackResponseOptional.isPresent()){
                        LOGGER.debug("finished sending a successful callback response");
                    }else{

                        LOGGER.error("callback failed, updating transaction to failed state");
                        transaction.setExternalServiceResponseMessage("Unable to contact callback server");
                        transaction.setExternalServiceResponseStatus(false);
                        billTransactionService.saveUpdate(transaction, xCurrentAppUserDto);
                    }

                }catch (Exception e){

                    LOGGER.error(e.getMessage());
                }
            }

        }
        return true;
    }

    @Override
    public List<BillTransactionDto> getAllPaidUnfufilledServiceRequests(Biller biller) {

        List<BillTransaction> transactions =
                billTransactionService.getRepository().findAllPaidUnfufilledServiceRequests(biller);

        List<BillTransactionDto> foundTransactions = (List<BillTransactionDto>) billTransactionService.entities2DTOs(transactions);

        foundTransactions =
                foundTransactions.stream().map(this::addPaidTransactionDetails).collect(Collectors.toList());

        return foundTransactions;
    }

    public boolean updateBillTransactionForOfflinePayment(String billReferenceNumber, XCurrentAppUserDto xCurrentAppUserDto) {

        LOGGER.debug("Bill Reference Number passed for Offline payment {}", billReferenceNumber);

        if (billReferenceNumber == null || billReferenceNumber.isEmpty())
            return false;

        // Fetch the BillTransaction for the supplied Bill Reference Number
        Optional<BillTransaction> billTransactionOptional = billTransactionService
                .getRepository()
                .findBillTransactionByBillReference(billReferenceNumber);

        LOGGER.debug("Was Bill Transaction found? {}", (billTransactionOptional.isPresent())?"Yes":"No");

        if(billTransactionOptional.isPresent()) {
            // Fetch the Payment Status for Paid Offline
            Optional<PaymentStatus> paymentStatusOptional =
                    paymentStatusService.findByID(AppConstant.PaymentStatus.PAID_OFFLINE);

            LOGGER.debug("Found Paid Offline Status? {}", paymentStatusOptional.isPresent());

            if(!paymentStatusOptional.isPresent())
                return false;

            // Update the status of the bill Payment
            BillTransaction bt = billTransactionOptional.get();
            bt.setPaymentStatus(paymentStatusOptional.get());

            LOGGER.debug("About changing BillTransaction Status Paid Offline");
            try {
                billTransactionService.saveUpdate(bt, xCurrentAppUserDto);
                LOGGER.debug("Offline Payment for the BillTransaction Status was Successfully updated!");
            } catch (Exception e) {

                LOGGER.debug("Offline Payment for the BillTransaction Status was not successfully updated!");
                e.printStackTrace();
                return false;
            }
            // Give a success status report
            return true;
        }

        return false;
    }

    @Override
    public BillTransactionDto addPaidTransactionDetails(BillTransactionDto billTransactionDto) {

        LOGGER.debug("adding paid details to the mix");

        Optional<BillTransaction> billTransactionOptional =
                billTransactionService.findByID(billTransactionDto.getId());

        if (billTransactionOptional.get().getPaymentStatus().getId().equals(AppConstant.PaymentStatus.PAID)) {

            //find the last payment date and add it to the dto
            Pageable pageable = new PageRequest(0, 1);
            Page<Payment> payments = paymentService
                    .getRepository().getLastPaymentForTransaction(billTransactionOptional.get(),
                            pageable);


            if(payments.getTotalPages() > 0){
                Payment payment = payments.getContent().get(0);
                LOGGER.debug("last payment made is this {} ", payment);

                billTransactionDto.setDatePaid(payment.getPaymentDate());
            }else{

                LOGGER.debug("this bill transaction id has no payment {} ",
                        billTransactionDto.getId());
                billTransactionDto.setDatePaid(ZonedDateTime.now());
            }


        }


        return billTransactionDto;
    }

    @Override
    public Optional<List<BillTransaction>> getPaidBillTransactionHistory(String userId) {
        Optional<List<BillTransaction>> billTransactions = billTransactionService
                .getRepository()
                .findByPaidBillWithUserId(userId, AppConstant.PaymentStatus.PAID);
        return billTransactions;
    }

    @Override
    public Optional<List<BillTransaction>> getUnPaidBillByUser(String userId) {
        Optional<List<BillTransaction>> billTransactions = billTransactionService
                .getRepository()
                .findByPaidBillWithUserId(userId, AppConstant.PaymentStatus.NOT_PAID);
        return billTransactions;
    }

}