package com.cwg.billsnpay.repository;


import com.cwg.billsnpay.domain.BillerBackdrop;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

/**
 *	BsBillerBackdropRepository by JCodeGenTool v1.2
 * @Author: Chidum Ekwueme
 * @Email: chidumekwueme@gmail.com
 * 
 */
public interface BillerBackdropRepository extends JpaRepository<BillerBackdrop, String> {

    @Query("select x from BillerBackdrop x where x.biller.id = ?1 ")
    List<BillerBackdrop> findBackDropsByBillerID(String billerId);

}