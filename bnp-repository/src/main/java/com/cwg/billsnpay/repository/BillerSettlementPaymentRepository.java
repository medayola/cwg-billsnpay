package com.cwg.billsnpay.repository;

import com.cwg.billsnpay.domain.BillerSettlementPayment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.math.BigDecimal;
import java.time.ZonedDateTime;
import java.util.List;
/**
 * added manually
 * @author : Chukwudum Ekwueme
 * @email *: chidumekekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @date **: Jan 24, 2017 3:03:49 AM
 * -------------------------------------------------------------
 */
public interface BillerSettlementPaymentRepository extends JpaRepository<BillerSettlementPayment, String> {

    @Query("select b from BillerSettlementPayment b where b.billerSettlement.id = ?1 and b.status <> 'D' ")
    List<BillerSettlementPayment> findByBillerSettlementId(String billerSettlementId);

    @Query("select sum(x.calculatedEarnings) from BillerSettlementPayment x where x.payment.createdDate between ?1 and ?2")
    BigDecimal getTotalEarningsWithinRange(ZonedDateTime startTime, ZonedDateTime endTime);
}

