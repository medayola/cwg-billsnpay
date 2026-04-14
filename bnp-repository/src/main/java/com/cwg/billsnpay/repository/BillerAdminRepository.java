package com.cwg.billsnpay.repository;

import com.cwg.billsnpay.domain.BillerAdmin;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

/**
 * added manually
 * @author : Chukwudum Ekwueme
 * @email *: chidumekekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @date **: Jan 24, 2017 3:03:49 AM
 * -------------------------------------------------------------
 */
public interface BillerAdminRepository extends JpaRepository<BillerAdmin, String> {

    @Query("select a from BillerAdmin a where a.appUser.id = ?1 and a.status != 'D' ")
    List<BillerAdmin> findBillerAdminByUserId(String userId);


    @Query("select a from BillerAdmin a where a.biller.id = ?1 and a.status != 'D' ")
    List<BillerAdmin> findBillerAdminByBillerId(String billerId);
}