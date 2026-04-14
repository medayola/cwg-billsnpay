package com.cwg.billsnpay.repository;

import com.cwg.billsnpay.domain.Bill;
import com.cwg.billsnpay.domain.Currency;
import com.cwg.billsnpay.domain.CustomBillConvenienceFee;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * @author : Chukwudum Ekwueme
 * @email *: chidumekekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @date **: 9/6/17 3:12 PM
 * -------------------------------------------------------------
 */

public interface CustomBillConvenienceFeeRepository extends JpaRepository<CustomBillConvenienceFee, String> {

    List<CustomBillConvenienceFee> findByCurrencyAndBillAndActive(Currency currency, Bill bill, boolean active);
}
