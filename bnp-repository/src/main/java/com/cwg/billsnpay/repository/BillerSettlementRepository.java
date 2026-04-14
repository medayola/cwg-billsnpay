package com.cwg.billsnpay.repository;

import com.cwg.billsnpay.domain.BillerSettlement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

/**
 * added manually
 * @author : Chukwudum Ekwueme
 * @email *: chidumekekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @date **: Jan 24, 2017 3:03:49 AM
 * -------------------------------------------------------------
 */
public interface BillerSettlementRepository extends JpaRepository<BillerSettlement, String> {


    @Query("select b from BillerSettlement b where b.status != 'D' and b.settlementStatus.id = ?1 ")
    List<BillerSettlement> findAllBySettlementStatus(String settlementStatusId);

    @Query("select b from BillerSettlement b where b.settlementReference = ?1 and b.status != 'D' ")
    Optional<BillerSettlement> findBySettlementReference(String settlementReference);
}