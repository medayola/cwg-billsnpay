package com.cwg.billsnpay.repository;


import com.cwg.billsnpay.domain.TemplateType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;


/**
 *	BsTemplateTypeRepository by JCodeGenTool v1.2
 * @Author: Chidum Ekwueme
 * @Email: chidumekwueme@gmail.com
 * 
 */
public interface TemplateTypeRepository extends JpaRepository<TemplateType, String> {

    List<TemplateType> findByIdIn(List<String> ids);
} 