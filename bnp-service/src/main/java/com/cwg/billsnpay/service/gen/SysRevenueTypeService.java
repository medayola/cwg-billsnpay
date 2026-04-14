package com.cwg.billsnpay.service.gen;

import com.cwg.billsnpay.domain.SysRevenueType;
import com.cwg.billsnpay.dto.domain.SysRevenueTypeDto;
import com.cwg.billsnpay.repository.SysRevenueTypeRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;

/**
 * @author : Clement Nosariemen Ojo
 * @email *: clement.ojo@live.com, clement.ojo@cwlgroup.com
 * @date **: November 26, 2016  09:53 AM
 * -------------------------------------------------------------
 */
@Transactional
public interface SysRevenueTypeService extends AbstractService<SysRevenueType, String> {

	
	SysRevenueTypeRepository getRepository();

	SysRevenueType getNewWithDefaults();


	SysRevenueTypeDto entity2DTO(SysRevenueType entity);

	Collection<SysRevenueTypeDto> entities2DTOs(Collection<SysRevenueType> entities);

	SysRevenueType dto2Entity(SysRevenueTypeDto dto);

    Collection<SysRevenueType> dtos2Entities(Collection<SysRevenueTypeDto> dtos);
} 