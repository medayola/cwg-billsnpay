package com.cwg.billsnpay.repository;

import com.cwg.billsnpay.domain.Bill;
import com.cwg.billsnpay.domain.BillItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * @author : Clement Nosariemen Ojo
 * @email *: clement.ojo@live.com, clement.ojo@cwlgroup.com
 * @date **: November 16, 2016  08:53 PM
 * -------------------------------------------------------------
 */
public interface BillItemRepository extends JpaRepository<BillItem, String> {

    Optional<List<BillItem>> findByBill(Bill bill);

    @Query("select sum(a.amount) from BillItem a " +
            "where a.bill = ?1 ")
    Optional<BigDecimal> computeTotalBillItemByBill(Bill bill);

    @Query("select a.name from BillItem a where a.bill.id = ?1 ")
    Object[] findBillItemNamesForBill(String billId);

}