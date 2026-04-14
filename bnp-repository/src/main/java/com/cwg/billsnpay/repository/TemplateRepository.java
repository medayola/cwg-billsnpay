package com.cwg.billsnpay.repository;


import com.cwg.billsnpay.domain.Biller;
import com.cwg.billsnpay.domain.Template;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;


/**
 *	BsTemplateRepository by JCodeGenTool v1.2
 * @Author: Chidum Ekwueme
 * @Email: chidumekwueme@gmail.com
 * 
 */
public interface TemplateRepository extends JpaRepository<Template, String> {

    /**
     * gets the templates depending on type and if the default flags is one
     * used for system templates
     * @param templateTypeId
     * @param billerId
     * @return
     */

    @Query("select x from Template x where " +
            "(x.templateType.id = ?1 and x.biller.id = ?2) or " +
            "( x.templateType.id = ?1 and x.defaultFlag = 'Y') ")
    List<Template> getTemplateByType(String templateTypeId, String billerId);

    List<Template> findTemplateByBillerAndName(Biller biller, String name);

    @Query("select x from Template x where x.templateType.id = ?1 and x.defaultFlag = 'Y' ")
    List<Template> getDefaultByTemplateType(String templateTypeId);

    @Query("select x from Template x where x.biller = ?1 and x.status <> 'D'")
    List<Template> findTemplateByBiller(Biller biller);
} 