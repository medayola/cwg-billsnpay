package com.cwg.billsnpay.repository;

import com.cwg.billsnpay.domain.Bill;
import com.cwg.billsnpay.domain.Currency;
import com.cwg.billsnpay.domain.CustomBillCommissionSetup;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * @author : Chukwudum Ekwueme
 * @email *: chidumekekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @date **: 9/6/17 3:13 PM
 * -------------------------------------------------------------
 */

public interface CustomBillCommissionSetupRepository extends JpaRepository<CustomBillCommissionSetup, String> {


    List<CustomBillCommissionSetup> findByBillAndCurrencyAndActive(Bill bill, Currency currency, boolean active);
}
