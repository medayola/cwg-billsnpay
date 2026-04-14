package com.cwg.billsnpay.repository;

import com.cwg.billsnpay.domain.BillAppFilePath;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

/**
 * @author : Clement Nosariemen Ojo
 * @email *: clement.ojo@live.com, clement.ojo@cwlgroup.com
 * @date **: November 16, 2016  08:53 PM
 * -------------------------------------------------------------
 */
public interface BillAppFilePathRepository extends JpaRepository<BillAppFilePath, String> {

    @Query("select b from BillAppFilePath b where b.bill.id = ?1 ")
    List<BillAppFilePath> findAllByBillId(String billId);

}