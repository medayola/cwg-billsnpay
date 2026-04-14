package com.cwg.billsnpay.service.main;

import com.cwg.billsnpay.domain.*;
import com.cwg.billsnpay.dto.domain.BillTransactionDto;
import com.cwg.billsnpay.dto.domain.UploadBatchDto;
import com.cwg.billsnpay.dto.service.*;
import com.cwg.billsnpay.exception.ServiceTransactionCallBackException;
import com.cwg.billsnpay.security.domain.XCurrentAppUserDto;

import java.math.BigDecimal;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.Optional;

/**
 * @Author Josiah Adetayo
 * @Email j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * @Created November 11/23/2016 9:12 AM
 */
public interface XBillTransactionService {


    void resendUserActivationEmails();

    BigDecimal getBillCommissionPercentage(Bill bill, Currency currency);

    Charge getBillConvenienceCharge(Bill bill, Currency currency);

    Optional<UserDonorPledge> withdrawPledge(String pledgeId, XCurrentAppUserDto xCurrentAppUserDto);

    List<BillTransactionDto> getAllPaidUnfufilledServiceRequests(Biller biller);

    boolean processAllBillPendingServiceTransactions(Biller biller, XCurrentAppUserDto xCurrentAppUserDto);

    /**
     * This method creates the Bill Transaction
     * @param uploadedBillTemplateDto
     * @return
     */

    List<UploadedFileRowDto> uploadBillTransactions(UploadedBillTemplateDto uploadedBillTemplateDto, UploadBatchDto uploadBatchDto, XCurrentAppUserDto xCurrentAppUserDto);

    Optional<BillTransaction> findBillTransactionByRef(final String billTransactionRef);

    Optional<CustomBillDtoWrapper> findBillTransactionBreakdown(final String billTransactionId);

    UploadedFileRowDto createQuickBillTransaction(UploadedBillTemplateDto uploadedBillTemplateDto,QuickBillDto quickBillDto, XCurrentAppUserDto xCurrentAppUserDto);

    Optional<List<BillTransaction>> getPaidBillTransactionHistory(String userId);

    Optional<BillTransaction> createServiceBillTransaction(ServiceTemp serviceTemp);

    Optional<BillTransaction> createDonationBillTransaction(MakeADonationDto makeADonationDto);

    Optional<List<BillTransaction>> getUnPaidBillByUser(String userId);

    void logPledgeDonationTransaction(UserDonorPledge userDonorPledge, BillTransaction billTransaction);

    ConsumerDashBoardStatDto getConsumerDashBoardStatDto(String userId);

    Charge getConvinienceCharge(Currency currency);

    Optional<BillTransaction> findBillTransaction(String billTransactionId);

    Optional<List<BillItem>> getAllBillItemByBill(Bill bill);

    boolean logServiceTransactionCallBack(ServiceCallBackRequestDto serviceCallBackRequestDto) throws ServiceTransactionCallBackException;


    long getPaidBillByBiller(String billerId);

    long getUnPaidBillByBiller(String billerId);

    
    BigDecimal getTotalPaidTransactionVolumeByBiller(String billerId);

    BigDecimal getTotalUnPaidTransactionVolumeByBiller(String billerId);

    Optional<List<BillTransaction>> findAllPaidBillByBiller(String billerId);

    Optional<List<BillTransaction>> findAllUnPaidBillByBiller(String billerId);

    Optional<List<BillTransaction>> findAllPartPaymentBillByBiller(String billerId);

    Optional<List<BillTransaction>> findAllOfflinePaymentBillByBiller(String billerId);

    Optional<List<BillTransaction>> findAllCancelledTransaction();

    List<BillTransactionDto> findAllPaidTransactionsByBillId(String billId);

    Optional<BillerConsumerTransactionDto> getBillTransactionByBiller(String billerId);

    Optional<UserDonorPledge> createSingleDonationPledge(DonationTemp donationTemp,
                                                         ZonedDateTime generationDate,
                                                         XCurrentAppUserDto xCurrentAppUserDto);
    BigDecimal getDiscountedAmount(BillDiscountSetting billDiscountSetting, BigDecimal amount);

    boolean cancelBillTransaction(final String billReferenceNumber, XCurrentAppUserDto xCurrentAppUserDto);

    BillTransactionDto addPaidTransactionDetails(BillTransactionDto billTransactionDto);

    boolean updateBillTransactionForOfflinePayment(final String billReferenceNumber, XCurrentAppUserDto xCurrentAppUserDto);
}
