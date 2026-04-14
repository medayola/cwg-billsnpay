package com.cwg.billsnpay.service.main.impl;

import com.cwg.billsnpay.domain.*;
import com.cwg.billsnpay.domain.Currency;
import com.cwg.billsnpay.domain.xtras.AppConstant;
import com.cwg.billsnpay.dto.domain.SentNotificationDto;
import com.cwg.billsnpay.dto.service.*;
import com.cwg.billsnpay.exception.CurrencyConversionRateNotFoundException;
import com.cwg.billsnpay.security.domain.XCurrentAppUserDto;
import com.cwg.billsnpay.service.gen.*;
import com.cwg.billsnpay.service.main.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.inject.Inject;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

import static com.cwg.billsnpay.domain.xtras.AppConstant.SentNotificationConstants.NOTIFICATION_TYPE_EMAIL;

/**
 * @author .: Chukwudum Ekwueme
 * @email ..: chidumekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @created : 01 24,2017 5:13 AM
 */

@Service
@Transactional
public class XSettlementServiceImpl implements XSettlementService {

    private static Logger LOGGER = LoggerFactory.getLogger(XSettlementServiceImpl.class);

    @Inject
    private BillerService billerService;

    @Inject
    private BillerSettlementStrategyService billerSettlementStrategyService;

    @Inject
    private BillerSettlementService billerSettlementService;

    @Inject
    private BillerSettlementPaymentService billerSettlementPaymentService;

    @Inject
    private SettlementStrategyService settlementStrategyService;

    @Inject
    private SettlementStatusService settlementStatusService;

    @Inject
    private SettlementModeService settlementModeService;

    @Inject
    private XUserService xUserService;

    @Inject
    private PaymentService paymentService;

    @Inject
    private XPaymentService xPaymentService;

    @Inject
    private XNotificationService xNotificationService;

    @Inject
    private XBillTransactionService xBillTransactionService;

    @Inject
    private CurrencyService currencyService;



    @Override
    public List<BillerSettlement> getPendingBillerSettlements() {
        return billerSettlementService.getRepository()
                .findAllBySettlementStatus(AppConstant.SettlementStatus.OPEN);
    }

    @Override
    public GenericServiceResponseDto performBillerSettlement(PerformBillerSettlementDto performBillerSettlementDto,
                                                             XCurrentAppUserDto xCurrentAppUserDto) {

        GenericServiceResponseDto serviceResponseDto =
                GenericServiceResponseDto.builder().isSuccessful(true)
                        .responseDescription("successfully settled biller").build();

        //find the settlement record
        LOGGER.debug("about to perform settlement on the following bill settlement record {} ",
                performBillerSettlementDto);


        Optional<BillerSettlement> foundBillerSettlement =
                billerSettlementService.findByID(performBillerSettlementDto.getBillerSettlementId());

        if(foundBillerSettlement.isPresent()){

            if(AppConstant.SettlementStatus.SETTLED.equals(foundBillerSettlement.get()
                    .getSettlementStatus().getId())){

                LOGGER.debug("Settlement already carried out previously");
                serviceResponseDto.setSuccessful(false);
                serviceResponseDto.setResponseDescription("Settlement already carried out previously");

            }else{


                LOGGER.debug("updating settlement record");

                //check if the reference has already been used
                Optional<BillerSettlement> billerSettlement = billerSettlementService.getRepository()
                        .findBySettlementReference(performBillerSettlementDto.getSettlementReference());

                if(billerSettlement.isPresent()){

                    serviceResponseDto.setSuccessful(false);
                    serviceResponseDto.setResponseDescription("Settlement Reference already exists, please select another");

                    LOGGER.error("settlement reference {} has already been used", performBillerSettlementDto.getSettlementReference());
                    return serviceResponseDto;
                }
                //TODO remove hardcoding later when we have more modes
                Optional<SettlementMode> settlementMode
                                    = settlementModeService.findByID(AppConstant.SettlementMode.BANK_TRANSFER);

                //find settlement status settled and apply
                Optional<SettlementStatus> settlementStatus
                        = settlementStatusService.findByID(AppConstant.SettlementStatus.SETTLED);

                BillerSettlement billerSettlementToUpdate = foundBillerSettlement.get();

                billerSettlementToUpdate.setSettlementDate(ZonedDateTime.now());
                billerSettlementToUpdate.setDescription(performBillerSettlementDto.getDescription());
                billerSettlementToUpdate.setSettlementMode(settlementMode.get());
                billerSettlementToUpdate.setSettlementReference(performBillerSettlementDto.getSettlementReference());
                billerSettlementToUpdate.setSettlementStatus(settlementStatus.get());
                billerSettlementToUpdate.setSettledBy(xCurrentAppUserDto.getCurrentUserId());

                try{

                    LOGGER.debug("about to update the settelment record to settled");
                    BillerSettlement updatedRecord
                                 = billerSettlementService.saveUpdate(billerSettlementToUpdate, xCurrentAppUserDto);

                    //send mail here to the user

                    //first get breakdown
                    BillerSettlementBreakdownDto billerSettlementBreakdownDto =
                                        getSettlementTransactionBreakdown(billerSettlementToUpdate);




                    try{

                        List<BillerSettlementReportDetailsDto> transactionDetails = new ArrayList<>();
                        transactionDetails.add(billerSettlementBreakdownDto.getBillerSettlementReportDetailsDto());
                        List<String> mailRecipient = new ArrayList<>();
                        mailRecipient.add(billerSettlementToUpdate.getBiller().getAppUser().getEmail());

                        DateTimeFormatter format = DateTimeFormatter
                                .ofPattern("MMM d yyyy");



                        Map<String, Object> extraObject = new HashMap<>();
                        extraObject.put("firstName",billerSettlementToUpdate.getBiller().getAppUser().getAppUserDetail().getFirstName());
                        extraObject.put("settlementDate", billerSettlementToUpdate.getSettlementDate().format(format));
                        extraObject.put("transactionDetails", transactionDetails);

                        //add this object for notification history tracking
                        SentNotificationDto sentNotificationDto
                                = SentNotificationDto.builder()
                                .recipientAddress(mailRecipient.toString())
                                .billerId(billerSettlementToUpdate.getBiller().getId())
                                .notificationPurpose("Settlement Receipt")
                                .messageType(NOTIFICATION_TYPE_EMAIL)
                                .build();


                        XGenericMailDto xGenericMailDto = XGenericMailDto.builder()
                                .messageId("ebpp")
                                .countryId("")
                                .emailBody("Dear Customer, ")
                                .emailSubject("Settlement Receipt")
                                .emailRecipients(mailRecipient)
                                .sentNotificationDto(sentNotificationDto)
                                .extraObject(extraObject)
                                .notificationTemplateType(AppConstant.NotificationTemplateType
                                        .SETTLEMENT_RECEIPT)
                                .build();

                        LOGGER.debug("sending settlement receipt to user ");
                        xNotificationService.sendMail(xGenericMailDto);


                    }catch (Exception e){

                        LOGGER.error(e.getMessage());
                    }




                }catch (Exception e){

                    LOGGER.error(e.getMessage());
                    serviceResponseDto.setSuccessful(false);
                    serviceResponseDto.setResponseDescription("Unable to update record");
                }

            }


        }else{

            LOGGER.debug("invalid biller settlement record passed");
            serviceResponseDto.setSuccessful(false);
            serviceResponseDto.setResponseDescription("Invalid Settlement record");
        }

        return serviceResponseDto;
    }

    @Override
    public Optional<SettlementReportDto> generateSettlementReport(String settlementStatus) {

        //get all open generated settlement jobs
        LOGGER.debug("generateSettlementReport() called");

         List<BillerSettlement> billerSettlements = billerSettlementService.getRepository()
                                                            .findAllBySettlementStatus(settlementStatus);

        if(billerSettlements.size() < 1){

            LOGGER.debug("no biller settlements found");
            return Optional.empty();
        }

       //build report items
        ArrayList<BillerSettlementSummaryDto> billerSettlementSummaryDtos =
                new ArrayList<>();

        ArrayList<BillerSettlementReportDetailsDto> billerSettlementReportDetailsDtos =
                new ArrayList<>();

        LOGGER.debug("size of settlement found is {} ", billerSettlements.size());

        for(BillerSettlement billerSettlement : billerSettlements){

            BillerSettlementBreakdownDto billerSettlementBreakdownDto
                                 = getSettlementTransactionBreakdown(billerSettlement);
            billerSettlementReportDetailsDtos.add(billerSettlementBreakdownDto.getBillerSettlementReportDetailsDto());
            billerSettlementSummaryDtos.add(billerSettlementBreakdownDto.getBillerSettlementSummaryDto());

        }

        //aggregate report data and send
        SettlementReportDto settlementReportDto =
                SettlementReportDto.builder()
                        .billerSettlementSummaryDtos(billerSettlementSummaryDtos)
                        .billerSettlementReportDetailsDtos(billerSettlementReportDetailsDtos)
                        .build();

        LOGGER.debug("report is {} ", settlementReportDto);

        return Optional.of(settlementReportDto);

    }

    @Override
    public BillerSettlementBreakdownDto getSettlementTransactionBreakdown(BillerSettlement billerSettlement){

        DecimalFormat decimalFormat = new DecimalFormat("###,##0.00");
        DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("MMM d yyyy hh:mm:ss");


       BillerSettlementBreakdownDto billerSettlementBreakdownDto =
               BillerSettlementBreakdownDto.builder().build();


        LOGGER.debug("generating report for settlement {} ", billerSettlement.getId());
        //build a summary settlement report
        BillerSettlementSummaryDto billerSettlementSummaryDto =
                BillerSettlementSummaryDto.builder()
                        .formattedDate(billerSettlement.getCreatedDate().format(dateTimeFormatter))
                        .createdDate(billerSettlement.getCreatedDate())
                        .billerSettlementId(billerSettlement.getId())
                        .settlementReference(billerSettlement.getSettlementReference())
                        .settlementMode((billerSettlement.getSettlementMode() == null) ? null : billerSettlement.getSettlementMode().getName())
                        .settlementModeId((billerSettlement.getSettlementMode() == null) ? null : billerSettlement.getSettlementMode().getId())
                        .settledDate((billerSettlement.getSettlementDate()))
                        .formattedSettledDate((billerSettlement.getSettlementDate() == null) ? null : billerSettlement.getSettlementDate().format(dateTimeFormatter))
                        .accountName((billerSettlement.getBiller().getAccountName() != null)? billerSettlement.getBiller().getAccountName() : "NO ACCOUNT ON FILE")
                        .accountNumber((billerSettlement.getBiller().getAccountNumber() != null)?billerSettlement.getBiller().getAccountNumber() : "NO ACCOUNT ON FILE" )
                        .bank((billerSettlement.getBiller().getBank() != null) ? billerSettlement.getBiller().getBank().getName() : "NO ACCOUNT ON FILE")

                        .billerName(billerSettlement.getBiller().getName())
                        .settlementAmount(decimalFormat.format(billerSettlement.getSettlementAmount()))
                        .build();

        if(billerSettlement.getSettledBy() != null){

            LOGGER.debug("about to search for the user that settled whose id is {} ",
                    billerSettlement.getSettledBy());

            Optional<AppUserDetail> appUserDetail =
                             xUserService.findByUserId(billerSettlement.getSettledBy());

            if(appUserDetail.isPresent()){

                LOGGER.debug("found the settled user with id {} ", appUserDetail.get().getId());

                billerSettlementSummaryDto.setSettledBy(appUserDetail.get().getId());
                billerSettlementSummaryDto
                        .setSettledByFullName(appUserDetail.get().getFirstName()+ " " +
                        appUserDetail.get().getLastName());
            }

        }


        //add it to the list of summary
        billerSettlementBreakdownDto.setBillerSettlementSummaryDto(billerSettlementSummaryDto);

        //build the tran details for a biller
        ArrayList<BillerReportTransactionDto> transactionDtos
                = new ArrayList<>();


        BigDecimal totalRevenueFromBiller = new BigDecimal(0);

        //first get the specific details
        List<BillerSettlementPayment> billerSettlementPayments =
                billerSettlementPaymentService.getRepository()
                        .findByBillerSettlementId(billerSettlement.getId());

        //by default im settling in naira for now
        Optional<Currency> naira = currencyService.findByID(AppConstant.Currency.NAIRA);

        String currencySymbol = (naira.isPresent()) ? naira.get().getSymbol() : "NGN";

        for(BillerSettlementPayment billerSettlementPayment : billerSettlementPayments){

            BillerReportTransactionDto billerReportTransactionDto
                    = BillerReportTransactionDto.builder()
                    .settlementAmount(currencySymbol + decimalFormat.format(billerSettlementPayment.getCalculatedSettlementAmount()))
                    .amountPaid(billerSettlementPayment.getPayment().getBillTransaction().getTransactionCurrencySymbol()
                            + decimalFormat.format(billerSettlementPayment.getPayment().getAmountPaid()))
                    .calculatedProcessingFee(currencySymbol + decimalFormat.format(billerSettlementPayment.getCalculatedProcessingCharge()))
                    .cwgRevenue(currencySymbol + decimalFormat.format(billerSettlementPayment.getCalculatedEarnings()))
                    .tranDate(dateTimeFormatter.format(billerSettlementPayment.getPayment().getPaymentDate()))
                    .transactionReference(billerSettlementPayment.getPayment().getPaymentReference())
                    .customerName(billerSettlementPayment.getPayment().getBillTransaction().getNameOnReciept())
                    .build();

            transactionDtos.add(billerReportTransactionDto);

            totalRevenueFromBiller = totalRevenueFromBiller.add(billerSettlementPayment.getCalculatedEarnings());
        }

        //build and add to the list of transaction detail summary
        billerSettlementBreakdownDto.setBillerSettlementReportDetailsDto(BillerSettlementReportDetailsDto.builder()
                .billerName(billerSettlement.getBiller().getName())
                .transactions(transactionDtos)
                .totalCwgRevenueFromBiller(currencySymbol + decimalFormat.format(totalRevenueFromBiller))
                .totalOwedSettlementAmount(currencySymbol + decimalFormat.format(billerSettlement.getSettlementAmount()))
                .build());

        return billerSettlementBreakdownDto;


    }


    @Override
    public void generateBillerSettlementRecord(Biller biller, ZonedDateTime beforeDate)
            throws CurrencyConversionRateNotFoundException{

        //get the open settlement status from the database
        Optional<SettlementStatus> open =
                settlementStatusService.findByID(AppConstant.SettlementStatus.OPEN);


        List<Payment> payments = paymentService.getRepository()
                .findBillerPaymentsNotGeneratedAndBeforeSpecifiedDate(biller.getId(),
                        beforeDate);

        LOGGER.debug("payments found for biller is {} ", payments.size());

        //if they are logged payments for the biller, generate a new settlement record
        if(payments.size() > 0 ){

            LOGGER.debug("payments found for biller {} ", biller.getName());

            //initializing a settlement record table
            LOGGER.debug("created the biller setlement for {} ", biller.getName());
            BillerSettlement billerSettlement =
                    billerSettlementService.saveNew(BillerSettlement.builder()
                            .status(AppConstant.NEW_ENTITY)
                            .biller(biller)
                            .settlementStatus(open.get())
                            .build(), xUserService.getSystemAsCurrentLoggedInUser());

            LOGGER.debug("about to calculate expected payout");

            BigDecimal expectedPayout = new BigDecimal(0);

            for(Payment payment : payments){

                //amount user paid is
                BigDecimal amountPaid = payment.getAmountPaid();

                //will calculate the cwg expected charge
                BigDecimal cwgRawCharge = new BigDecimal(0);



                //if no revenue type is set or if it is of type convenience fee, get the custom defined convenience fee amount
                if(payment.getBillTransaction().getBill().getSysRevenueType() == null ||
                        AppConstant.SysRevenueType.REVENUE_TYPE_CONVENIENCE_FEE.equals(payment.getBillTransaction().getBill()
                        .getSysRevenueType().getId())){

                    LOGGER.debug("revenue type for bill {} is of convenience fee will determine the convenience fee ",
                            payment.getBillTransaction().getBill().getId());

                    //search for the custom convenience fees if they exist for thus particular bill

                    //no custom convenience fee was specified
                    if(payment.getCustomBillConvenienceFee() == null) {

                        //TODO: bug here is that the system default might have changed on the calculation of this hence will get an error
                        LOGGER.debug("no custom fee was set up will assume system default");
                        //get the default convenience charge for the system in the bill transaction currency
                        cwgRawCharge = xBillTransactionService.getConvinienceCharge(payment.getBillTransaction().getTransactionCurrency()).getAmount();

                    }
                    //using this cause a custom convenience charge was set up
                    else {

                        //get the first one for now cause there should never be more than one custom convenience fee existing
                        LOGGER.debug("custom convenience fee was set up, will find and use to update");
                        cwgRawCharge = payment.getCustomBillConvenienceFee().getConvenienceAmount();
                    }

                    LOGGER.debug("using {} as the cwg transaction charge for this bill transaction {} ",
                            cwgRawCharge, payment.getBillTransaction().getId());

                }
                //this is for revenue type commission, will calculate the raw charge based on the set revenue percentage
                else if(AppConstant.SysRevenueType.REVENUE_TYPE_COMMISSION.equals(payment.getBillTransaction().getBill()
                        .getSysRevenueType().getId())){

                    if(payment.getCustomBillCommissionSetup() == null){

                        LOGGER.error("commission revenue was specified with no commission strategy captured during payment");
                        throw new CurrencyConversionRateNotFoundException("Invalid commission set up ");

                    }

                    //check if

                    //calculate the commission
                    cwgRawCharge = (payment.getCustomBillCommissionSetup().getCommissionPercentage()
                            .divide(new BigDecimal(100), BigDecimal.ROUND_HALF_EVEN))
                            //use the amount payable here and not the discounted amount
                            .multiply(payment.getBillTransaction().getAmountPayable()).setScale(2,
                            BigDecimal.ROUND_HALF_EVEN);

                    LOGGER.debug("this is the calculated commission {} ", cwgRawCharge);

                    //check if a commission was used to pay
                  /*  if(payment.getBillDiscountSetting() != null){

                        LOGGER.debug("discount was applied will get the current discount figure and subtract from calculated cwg commision as cwg bears " +
                                "the discount amount");
                        BigDecimal calculatedDiscount = (payment.getBillDiscountSetting().getDiscountPercentage().divide(new BigDecimal(100)))
                                .multiply(payment.getBillTransaction().getAmountPayable());

                        //remove the discount from the cwg revenue as the discount is what will be used
                        cwgRawCharge = cwgRawCharge.subtract(calculatedDiscount).setScale(2, BigDecimal.ROUND_HALF_EVEN);

                    }*/
                    //


                }


                //get the amount payment with the currency chosen
                //this hack is for donation in dollar
                //get the default convenience charge for the system in the bill transaction currency
              //  BigDecimal convinienceCharge = xBillTransactionService.getConvinienceCharge(payment.getBillTransaction().getTransactionCurrency()).getAmount();


                //convert all currency to naira
                //TODO: please check this hack later on in life, cause  I am sure there are errors here

                //check if the payment currency is not in naira, else convert all values to naira
                if(!payment.getBillTransaction().getTransactionCurrency().getId()
                        .equals(AppConstant.Currency.NAIRA)){

                    LOGGER.debug("about to convert the amounts {}{}, {}{} to naira value",
                            payment.getBillTransaction().getTransactionCurrency().getSymbol(),
                            amountPaid,
                            payment.getBillTransaction().getTransactionCurrency().getSymbol(),
                            cwgRawCharge);

                    amountPaid = xPaymentService.convertAmountToNaira(amountPaid,
                            payment.getBillTransaction().getTransactionCurrency());

                    cwgRawCharge = xPaymentService.convertAmountToNaira(cwgRawCharge,
                            payment.getBillTransaction().getTransactionCurrency());

                    LOGGER.debug("equivalent naira values NGN {} , NGN {} ", amountPaid, cwgRawCharge);
                }

                //find what payment method was used to determine charges
                BigDecimal processingFee = xPaymentService.calculateSwitchCharges(payment.getPaymentMethod().getId(),
                        amountPaid);
                BigDecimal billAmountLessConvinienceCharge = new BigDecimal(0);
                BigDecimal amountRemittedByProcessor  = amountPaid.subtract(processingFee);
                BigDecimal processingFeeBillerOnly = new BigDecimal(0);
                BigDecimal amountToBeRemittedToBiller = new BigDecimal(0);
                BigDecimal expectedIncome = new BigDecimal(0);

                if(AppConstant.SysRevenueType.REVENUE_TYPE_COMMISSION.equals(payment.getBillTransaction().getBill()
                        .getSysRevenueType().getId())){

                    LOGGER.debug("using this strategy as the processing fee will be borne by cwg");

                    amountToBeRemittedToBiller = payment.getBillTransaction().getAmountPayable()
                            .subtract(cwgRawCharge).setScale(2, BigDecimal.ROUND_HALF_EVEN);

                    expectedIncome =
                            amountRemittedByProcessor
                                    .subtract(amountToBeRemittedToBiller);


                }else{



                    billAmountLessConvinienceCharge = amountPaid.subtract(cwgRawCharge);

                    //calculate amount expected by biller
                    processingFeeBillerOnly =
                            xPaymentService.calculateSwitchCharges(payment.getPaymentMethod().getId(),
                                    billAmountLessConvinienceCharge);
                    //calculate the amount to be remitted to the biller
                    amountToBeRemittedToBiller = billAmountLessConvinienceCharge.subtract(processingFeeBillerOnly);
                    expectedIncome = amountRemittedByProcessor.subtract(amountToBeRemittedToBiller);

                }



                LOGGER.debug("amount payable {} , amount payed {} , amount remitted by switch {} , " +
                                "amount to be remitted to biller {} , expected earnings {} , switch earnings {} ",
                        billAmountLessConvinienceCharge,
                        amountPaid, amountRemittedByProcessor,
                        amountToBeRemittedToBiller, expectedIncome, processingFee);


                LOGGER.debug("about to save new billerSettlementPayment record");
                //save a new billtransaction payment record
                billerSettlementPaymentService.saveNew(BillerSettlementPayment.builder()
                                .status(AppConstant.NEW_ENTITY)
                                .billerSettlement(billerSettlement)
                                .payment(payment)
                                .calculatedEarnings(expectedIncome)
                                .calculatedProcessingCharge(processingFee)
                                .calculatedSettlementAmount(amountToBeRemittedToBiller)
                                .build(),
                        xUserService.getSystemAsCurrentLoggedInUser());

                expectedPayout = expectedPayout.add(amountToBeRemittedToBiller);
            }


            LOGGER.debug("total expected payouts is {} ", expectedPayout);

            //update the settlement record with the amount
            billerSettlement.setSettlementAmount(expectedPayout);
            try{

                LOGGER.debug("updating the parent record to hold the value of expected payout");

                billerSettlementService.saveUpdate(billerSettlement,
                        xUserService.getSystemAsCurrentLoggedInUser());
            }catch (Exception e){

                LOGGER.error("could not update the parent record with the total payout");
            }

        }

    }

    @Override
    public List<Biller> getValidT1BillerCandidates() {

        LOGGER.debug("about to generate settlement schedule at {} ", ZonedDateTime.now());

        //TODO: get all billers in the system using pageable method to reduce load

        LOGGER.debug("finding all billers with the strategy SettlementStrategy.T_PLUS_ONE");
        List<Biller> billerList =
                billerService.getRepository()
                        .findBillersBySettlementStrategy(AppConstant
                                .SettlementStrategy.T_PLUS_ONE);

        LOGGER.debug("billers with PLUS ONE strategy found : {} ", billerList.size());
        LOGGER.debug("finding all the billers who don't yet have a strategy attached to them");

        //this is for legacy billers who are not created with a settlement strategy, default to t plus one
        //next find all billers that dont have a sett
        List<Biller> billersWithoutStrategies =
                billerService.getRepository().findBillersWithoutSettlementStrategy();

        LOGGER.debug("billers without any strategy found : {} ", billersWithoutStrategies.size());


        //fix those users and give them the sys default strategy
        if(billersWithoutStrategies.size() > 0){

            //add all the billers without strategies as assuming default strategy for them
            billerList.addAll(billersWithoutStrategies);

            //find the default strategy
            Optional<SettlementStrategy> defaultStrategy =
                    settlementStrategyService.findByID(AppConstant.SettlementStrategy.T_PLUS_ONE);

            for(Biller biller : billersWithoutStrategies){

                //create a default strategy for the biller
                billerSettlementStrategyService
                        .saveNew(BillerSettlementStrategy.builder()
                                .biller(biller)
                                .status(AppConstant.NEW_ENTITY)
                                .settlementStrategy(defaultStrategy.get())
                                .build(),
                                xUserService.getSystemAsCurrentLoggedInUser());
            }

        }

        LOGGER.debug("about to find all the payments for each biller who are in the t plus one strategy");

        //since it is t+1 calculate the upper date limit which would be transactions that happened yesterday only



        return billerList;

    }
}
