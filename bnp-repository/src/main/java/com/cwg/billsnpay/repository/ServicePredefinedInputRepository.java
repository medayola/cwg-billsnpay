package com.cwg.billsnpay.repository;


import com.cwg.billsnpay.domain.Service;
import com.cwg.billsnpay.domain.ServicePredefinedInput;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;


/**
 *	BsServiceRepository by JCodeGenTool v1.2
 * @Author: Chidum Ekwueme
 * @Email: chidumekwueme@gmail.com
 * 
 */
public interface ServicePredefinedInputRepository extends JpaRepository<ServicePredefinedInput, String> {

    @Query("select x from ServicePredefinedInput x where x.service = ?1 order by x.amount asc ")
    List<ServicePredefinedInput> findByService(Service service);
    
} 