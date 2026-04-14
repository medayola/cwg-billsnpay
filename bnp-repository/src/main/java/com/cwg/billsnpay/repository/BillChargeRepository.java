package com.cwg.billsnpay.repository;

import com.cwg.billsnpay.domain.Bill;
import com.cwg.billsnpay.domain.BillCharge;
import com.cwg.billsnpay.domain.Charge;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

/**
 * @author : Clement Nosariemen Ojo
 * @email *: clement.ojo@live.com, clement.ojo@cwlgroup.com
 * @date **: November 16, 2016  08:53 PM
 * -------------------------------------------------------------
 */
public interface BillChargeRepository extends JpaRepository<BillCharge, String> {
    @Query("select a from BillCharge a " +
            "where a.status != 'D' and a.bill = ?1 ")
    Optional<List<BillCharge>> findBillChargeByBillTemplate(Bill billTemplate);

    @Query("select a.charge from BillCharge a " +
            "where a.status != 'D' and a.bill = ?1 ")
    Optional<List<Charge>> findChargeByBillTemplate(Bill billTemplate);



}