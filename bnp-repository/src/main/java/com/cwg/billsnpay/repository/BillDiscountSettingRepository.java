package com.cwg.billsnpay.repository;

import com.cwg.billsnpay.domain.Bill;
import com.cwg.billsnpay.domain.BillDiscountSetting;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

/**
 * @author : Clement Nosariemen Ojo
 * @email *: clement.ojo@live.com, clement.ojo@cwlgroup.com
 * @date **: November 16, 2016  08:53 PM
 * -------------------------------------------------------------
 */
public interface BillDiscountSettingRepository extends JpaRepository<BillDiscountSetting, String> {

    @Query("select x from BillDiscountSetting x where x.active = ?2 and x.bill = ?1 and x.status <> 'D' ")
    List<BillDiscountSetting> findActiveDiscountByBill(Bill bill, boolean active);

}