package com.cwg.billsnpay.repository;


import com.cwg.billsnpay.domain.CurrencyConversionRate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;


/**
 *	PsCurrencyConversionRateRepository by JCodeGenTool v1.2
 * @Author: Chidum Ekwueme
 * @Email: chidumekwueme@gmail.com
 * 
 */
public interface CurrencyConversionRateRepository extends JpaRepository<CurrencyConversionRate, String> {


    @Query("select x from CurrencyConversionRate x where x.baseCurrency.id = ?1 and x.targetCurrency.id = ?2 and x.status <> 'D'")
    List<CurrencyConversionRate> findRatesByBaseIdAndTargetID(String baseCurrencyId, String targetCurrencyId);

}