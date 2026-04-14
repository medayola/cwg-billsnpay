package com.cwg.billsnpay.repository;

import com.cwg.billsnpay.domain.AppCountry;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

/**
 * @author : Clement Nosariemen Ojo
 * @email *: clement.ojo@live.com, clement.ojo@cwlgroup.com
 * @date **: November 16, 2016  08:53 PM
 * -------------------------------------------------------------
 */
public interface AppCountryRepository extends JpaRepository<AppCountry, String> {

    @Query("select a from AppCountry a order by a.name ASC ")
    List<AppCountry> findAll();
}