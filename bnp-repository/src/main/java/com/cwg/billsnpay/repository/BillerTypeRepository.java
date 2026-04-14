package com.cwg.billsnpay.repository;

import com.cwg.billsnpay.domain.BillerType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
/**
 * @author : Clement Nosariemen Ojo
 * @email *: clement.ojo@live.com, clement.ojo@cwlgroup.com
 * @date **: November 16, 2016  08:53 PM
 * -------------------------------------------------------------
 */
public interface BillerTypeRepository extends JpaRepository<BillerType, String> {

    @Query("select x from BillerType x where x.status != 'D' order by x.name asc " )
    List<BillerType> findAll();
}