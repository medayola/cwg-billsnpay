package com.cwg.billsnpay.service.gen;

import com.cwg.billsnpay.domain.BillCategory;
import com.cwg.billsnpay.dto.domain.BillCategoryDto;
import com.cwg.billsnpay.repository.BillCategoryRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;

/**
 * @author : Clement Nosariemen Ojo
 * @email *: clement.ojo@live.com, clement.ojo@cwlgroup.com
 * @date **: November 26, 2016  09:53 AM
 * -------------------------------------------------------------
 */
@Transactional
public interface BillCategoryService extends AbstractService<BillCategory, String> {

	
	BillCategoryRepository getRepository();

	BillCategory getNewWithDefaults();


	BillCategoryDto entity2DTO(BillCategory entity);

	Collection<BillCategoryDto> entities2DTOs(Collection<BillCategory> entities);

	BillCategory dto2Entity(BillCategoryDto dto);

    Collection<BillCategory> dtos2Entities(Collection<BillCategoryDto> dtos);
} 