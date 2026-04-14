package com.cwg.billsnpay.repository;

import com.cwg.billsnpay.domain.BillTransaction;
import com.cwg.billsnpay.domain.Biller;
import com.cwg.billsnpay.domain.Payment;
import com.cwg.billsnpay.dto.service.BillerTransactionCountDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.math.BigDecimal;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.Optional;
/**
 * @author : Clement Nosariemen Ojo
 * @email *: clement.ojo@live.com, clement.ojo@cwlgroup.com
 * @date **: November 16, 2016  08:53 PM
 * -------------------------------------------------------------
 */
public interface PaymentRepository extends JpaRepository<Payment, String> {

    @Query("select sum(a.amountPaid) from Payment a " +
            "where a.billTransaction.id = ?1 ")
    Optional<BigDecimal> findTotalAmountPaidByBillTransaction(String btID);

    @Query("select a from Payment a where a.billTransaction = ?1 and a.status != 'D'")
    List<Payment> findByBillTransactionId (BillTransaction billTransaction);

    @Query("select a from Payment a where a.billTransaction = ?1 order by a.createdDate DESC ")
    Page<Payment> getLastPaymentForTransaction(BillTransaction billTransaction, Pageable pageable);

    @Query("select sum(a.amountPaid) from Payment a " +
            "where a.billTransaction.bill.biller.id = ?1 and " +
            "a.billTransaction.paymentStatus.id = ?2 and a.status !='D'")
    Optional<BigDecimal> findPaidTransactionVolumeByBiller(String billerId, String paymentStatusId);

    @Query("select sum (x.amountPaid) from Payment x where x.billTransaction.bill.biller in (?1) and x.createdDate between  ?2 and ?3")
    BigDecimal getSumPaymentsMadeToBillersInRange(List<Biller> billers, ZonedDateTime startTime,
                                             ZonedDateTime endTime);

    @Query("select count(x) from Payment x where x.createdDate between ?1 and ?2")
    int getNumberOfBillsPaidInRange(ZonedDateTime startTime, ZonedDateTime endTime);


    @Query("select a from Payment a " +
            "where a.billTransaction.bill.biller.id = ?1 and " +
            "a not in (select b.payment from BillerSettlementPayment b )" +
            " and a.paymentDate < ?2 and a.status !='D'")
    List<Payment> findBillerPaymentsNotGeneratedAndBeforeSpecifiedDate(String billerId,
                                                                       ZonedDateTime specifiedDate);


    @Query("select new com.cwg.billsnpay.dto.service.BillerTransactionCountDto(count(x)," +
            " x.billTransaction.bill.biller.name) from Payment x where x.createdDate between ?1 and ?2" +
            " group by x.billTransaction.bill.biller.name order by count(x) desc")
    List<BillerTransactionCountDto> getPaymentsByTranCount(ZonedDateTime startTime, ZonedDateTime endTime, Pageable pageable);

}