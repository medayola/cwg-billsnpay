package com.cwg.billsnpay.repository;

import com.cwg.billsnpay.domain.AppLga;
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
public interface AppLgaRepository extends JpaRepository<AppLga, String> {

    @Query("select a from AppLga a where a.appStateProvince = ?1 order by a.name ASC ")
    List<AppLga> findAllAppLgaByStateProvince(AppStateProvince appStateProvince);
}