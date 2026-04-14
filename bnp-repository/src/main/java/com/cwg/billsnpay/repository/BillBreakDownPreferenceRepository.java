package com.cwg.billsnpay.repository;

import com.cwg.billsnpay.domain.Bill;
import com.cwg.billsnpay.domain.BillBreakDownPreference;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

/**
* @author : Clement Nosariemen Ojo
* @email *: clement.ojo@live.com, clement.ojo@cwlgroup.com
* @date **: November 17, 2016  08:27 PM
* -------------------------------------------------------------
*/
public interface BillBreakDownPreferenceRepository extends JpaRepository<BillBreakDownPreference, String> {
    @Query("select a from BillBreakDownPreference a " +
            "where a.status != 'D' and a.bill = ?1 ")
    Optional<BillBreakDownPreference> findBillBreakDownPreferenceyBillTemplate(Bill billTemplate);
}