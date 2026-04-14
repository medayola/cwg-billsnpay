package com.cwg.billsnpay.repository;

import com.cwg.billsnpay.domain.AppGroup;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

/**
 * @author : Clement Nosariemen Ojo
 * @email *: clement.ojo@live.com, clement.ojo@cwlgroup.com
 * @date **: November 16, 2016  08:53 PM
 * -------------------------------------------------------------
 */
public interface AppGroupRepository extends JpaRepository<AppGroup, String> {


    @Query("select g from AppGroup g where g.status != 'D' and g.name not in ('Consumer', 'Biller', 'Mobile Client', 'Mobile Users' ) ")
    List<AppGroup> findAllSystemGroups();
}