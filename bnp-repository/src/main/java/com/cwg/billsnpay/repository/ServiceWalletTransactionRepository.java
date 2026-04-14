package com.cwg.billsnpay.repository;


import com.cwg.billsnpay.domain.Service;
import com.cwg.billsnpay.domain.ServiceWalletTransaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;


/**
 *	BsServiceWalletTransactionRepository by JCodeGenTool v1.2
 * @Author: Chidum Ekwueme
 * @Email: chidumekwueme@gmail.com
 * 
 */
public interface ServiceWalletTransactionRepository extends JpaRepository<ServiceWalletTransaction, String> {


    @Query("select x from ServiceWallet x where x.service = ?1 ")
    List<ServiceWalletTransaction> findTransactionsByService(Service service);

}