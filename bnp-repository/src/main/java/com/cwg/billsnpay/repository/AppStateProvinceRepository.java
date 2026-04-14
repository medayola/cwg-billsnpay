package com.cwg.billsnpay.repository;

import com.cwg.billsnpay.domain.AppCountry;
import com.cwg.billsnpay.domain.AppStateProvince;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

/**
 * @author : Clement Nosariemen Ojo
 * @email *: clement.ojo@live.com, clement.ojo@cwlgroup.com
 * @date **: November 16, 2016  08:53 PM
 * -------------------------------------------------------------
 */
public interface AppStateProvinceRepository extends JpaRepository<AppStateProvince, String> {

    @Query("select a from AppStateProvince a where a.appCountry = ?1 order by a.name ASC ")
    List<AppStateProvince> findAllByAppCountry(AppCountry appCountry);
}