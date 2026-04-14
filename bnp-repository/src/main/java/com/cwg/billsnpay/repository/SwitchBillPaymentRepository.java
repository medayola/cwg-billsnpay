package com.cwg.billsnpay.repository;

import com.cwg.billsnpay.domain.SwitchBillPayment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

/**
* @author : Clement Nosariemen Ojo
* @email *: clement.ojo@live.com, clement.ojo@cwlgroup.com
* @date **: November 20, 2016  08:31 AM
* -------------------------------------------------------------
*/
public interface SwitchBillPaymentRepository extends JpaRepository<SwitchBillPayment, String> {

    Optional<SwitchBillPayment> findBySwitchTransactionId(String transactionId);

    @Query("select a from SwitchBillPayment a " +
            "where a.billTransactionRef = ?1 " +
            "order by a.createdDate desc ")
    Optional<List<SwitchBillPayment>> findSwitchTransactionByBillRef(String transactionId);

    @Query("select a from SwitchBillPayment a " +
            "where a.billTransactionRef = ?1 " +
            "order by a.createdDate desc ")
    List<SwitchBillPayment> findSuccessfulPaymentByRef(String transactionReference);
}