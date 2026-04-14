package com.cwg.billsnpay.service.main;

import com.cwg.billsnpay.domain.Biller;
import com.cwg.billsnpay.domain.Template;
import com.cwg.billsnpay.dto.service.CreateTemplateDto;
import com.cwg.billsnpay.security.domain.XCurrentAppUserDto;

import java.util.List;
import java.util.Map;
import java.util.Optional;


/**
 * @author .: Chukwudum Ekwueme
 * @email ..: chidumekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @created : 5/16/17 1:07 PM
 */
public interface XTemplateService {

    Optional<String> process(Template template, Map<String, Object> map);


    Optional<Template> getSystemTemplate(String templateTypeId);


    List<Template> getTemplatesByBiller(String billerId) throws Exception;


    Optional<Template> createTemplate(Biller biller, CreateTemplateDto createTemplateDto , XCurrentAppUserDto xCurrentAppUserDto)
            throws Exception;
}
