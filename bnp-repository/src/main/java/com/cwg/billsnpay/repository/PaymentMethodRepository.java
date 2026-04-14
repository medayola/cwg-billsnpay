package com.cwg.billsnpay.repository;

import com.cwg.billsnpay.domain.PaymentMethod;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

/**
 * @author : Clement Nosariemen Ojo
 * @email *: clement.ojo@live.com, clement.ojo@cwlgroup.com
 * @date **: November 16, 2016  08:53 PM
 * -------------------------------------------------------------
 */
public interface PaymentMethodRepository extends JpaRepository<PaymentMethod, String> {
    @Query("select a from PaymentMethod a " +
            "left join fetch a.appFilePath ")
    Optional<List<PaymentMethod>> findAllPaymentMethodWithFilePathRef();


    @Query("select a from PaymentMethod a where a not in (select p.paymentMethod from " +
            "PaymentMethodSupportedCurrency p) ")
    List<PaymentMethod> findAllPaymentMethodsWithoutSupportingCurrency();


    @Query("select count (a) from PaymentMethod a where a not in (select p.paymentMethod from " +
            "PaymentMethodSupportedCurrency p) ")
    int getCountIncompletePaymentMethodSetup();

}