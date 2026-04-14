package com.cwg.billsnpay.repository;


import com.cwg.billsnpay.domain.PaymentMethod;
import com.cwg.billsnpay.domain.PaymentMethodSupportedCurrency;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;


/**
 *	PsPaymentMethodSupportedCurrencyRepository by JCodeGenTool v1.2
 * @Author: Chidum Ekwueme
 * @Email: chidumekwueme@gmail.com
 * 
 */
public interface PaymentMethodSupportedCurrencyRepository extends
        JpaRepository<PaymentMethodSupportedCurrency, String> {


@Query("select p.paymentMethod from PaymentMethodSupportedCurrency p where p.currency.id = ?1 and p.status <> 'D' ")
    List<PaymentMethod> findAllPaymentProcessorsSupportingCurrency(String currencyId);
}