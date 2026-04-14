package com.cwg.billsnpay.repository;

import com.cwg.billsnpay.domain.AppRole;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

/**
 * @author : Clement Nosariemen Ojo
 * @email *: clement.ojo@live.com, clement.ojo@cwlgroup.com
 * @date **: November 16, 2016  08:53 PM
 * -------------------------------------------------------------
 */
public interface AppRoleRepository extends JpaRepository<AppRole, String> {

    @Query("select x from AppRole x where x.name = ?1 and x.status != 'D' ")
    AppRole findAppRoleByName(String name);

}