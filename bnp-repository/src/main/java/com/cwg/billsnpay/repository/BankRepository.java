package com.cwg.billsnpay.repository;

import com.cwg.billsnpay.domain.Bank;
import org.springframework.data.jpa.repository.JpaRepository;
/**
* @author : Clement Nosariemen Ojo
* @email *: clement.ojo@live.com, clement.ojo@cwlgroup.com
* @date **: November 19, 2016  01:12 PM
* -------------------------------------------------------------
*/
public interface BankRepository extends JpaRepository<Bank, String> {

}