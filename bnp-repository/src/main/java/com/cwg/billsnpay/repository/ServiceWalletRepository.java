package com.cwg.billsnpay.repository;


import com.cwg.billsnpay.domain.AppUser;
import com.cwg.billsnpay.domain.Service;
import com.cwg.billsnpay.domain.ServiceWallet;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;


/**
 *	BsServiceWalletRepository by JCodeGenTool v1.2
 * @Author: Chidum Ekwueme
 * @Email: chidumekwueme@gmail.com
 * 
 */
public interface ServiceWalletRepository extends JpaRepository<ServiceWallet, String> {


    @Query("select x from ServiceWallet x where x.service = ?1 and " +
            "x.depositBillTransaction.appUser = ?2 and x.usageCount < x.expectedUsageCount ")
    List<ServiceWallet> findAvalilaleServiceWalletByUserDeposit(Service service, AppUser appUser);
} 