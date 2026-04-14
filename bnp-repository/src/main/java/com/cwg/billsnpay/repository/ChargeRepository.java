package com.cwg.billsnpay.repository;

import com.cwg.billsnpay.domain.Charge;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

/**
 * @author : Josiah Adetayo
 * @email *: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * @date **: November 16, 2016  08:53 PM
 * -------------------------------------------------------------
 */
public interface ChargeRepository extends JpaRepository<Charge, String> {

    @Query("select a from Charge a " +
            "left join fetch a.biller b " +
            "where b.id = ?1")
    Optional<List<Charge>> findChargesByBillerId(final String billerId);

    @Query("select a from Charge a " +
            "left join fetch a.biller b " +
            "where b.id = ?1 and a.name = ?2 ")
    Optional<Charge> findChargeByBillerIdAndName(String billerId, String name);

    @Query("select a from Charge a where a.hidden = ?1 and a.currency.id = ?2 ")
    List<Charge> findHiddenByCurrencyId(boolean hiddenStatus, String currencyId);

    Optional<List<Charge>> findByHidden(boolean status);
}