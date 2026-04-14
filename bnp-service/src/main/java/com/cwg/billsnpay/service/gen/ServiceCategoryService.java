package com.cwg.billsnpay.service.gen;

import com.cwg.billsnpay.domain.ServiceCategory;
import com.cwg.billsnpay.dto.domain.ServiceCategoryDto;
import com.cwg.billsnpay.repository.ServiceCategoryRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;

/**
 * @author : Clement Nosariemen Ojo
 * @email *: clement.ojo@live.com, clement.ojo@cwlgroup.com
 * @date **: November 26, 2016  09:53 AM
 * -------------------------------------------------------------
 */
@Transactional
public interface ServiceCategoryService extends AbstractService<ServiceCategory, String> {

	
	ServiceCategoryRepository getRepository();

	ServiceCategory getNewWithDefaults();


	ServiceCategoryDto entity2DTO(ServiceCategory entity);

	Collection<ServiceCategoryDto> entities2DTOs(Collection<ServiceCategory> entities);

	ServiceCategory dto2Entity(ServiceCategoryDto dto);

    Collection<ServiceCategory> dtos2Entities(Collection<ServiceCategoryDto> dtos);
} 