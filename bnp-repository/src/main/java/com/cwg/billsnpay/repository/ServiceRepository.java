package com.cwg.billsnpay.repository;


import com.cwg.billsnpay.domain.Bill;
import com.cwg.billsnpay.domain.Biller;
import com.cwg.billsnpay.domain.Service;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;


/**
 *	BsServiceRepository by JCodeGenTool v1.2
 * @Author: Chidum Ekwueme
 * @Email: chidumekwueme@gmail.com
 * 
 */
public interface ServiceRepository extends JpaRepository<Service, String> {


    @Query("select x from Service x where x.linkedBill = ?1 and x.status <> 'D'")
    List<Service> findServiceByLinkedBillId(Bill linkedBill);

    @Query("select x from Service x where x.bill.biller = ?1 and x.status <> 'D'  ")
    List<Service> findByBillerId(Biller biller);

    @Query("select x from Service x ")
    Page<Service> findAll(Pageable pageable);

    @Query("select x from Service x where lower( x.name) like ?1 or lower(x.bill.biller.name) like ?1 ")
    Page<Service> findAllByNameLike(String name, Pageable pageable);

    @Query("select x from Service  x where x.bill = ?1 and x.status <> 'D'")
    Optional<Service> findServiceByBill(Bill bill);
} 