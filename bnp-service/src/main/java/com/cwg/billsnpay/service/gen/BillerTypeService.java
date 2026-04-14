package com.cwg.billsnpay.service.gen;

import com.cwg.billsnpay.domain.BillerType;
import com.cwg.billsnpay.dto.domain.BillerTypeDto;
import com.cwg.billsnpay.repository.BillerTypeRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;

/**
 * @author : Clement Nosariemen Ojo
 * @email *: clement.ojo@live.com, clement.ojo@cwlgroup.com
 * @date **: November 26, 2016  09:53 AM
 * -------------------------------------------------------------
 */
@Transactional
public interface BillerTypeService extends AbstractService<BillerType, String> {

	
	BillerTypeRepository getRepository();

	BillerType getNewWithDefaults();


	BillerTypeDto entity2DTO(BillerType entity);

	Collection<BillerTypeDto> entities2DTOs(Collection<BillerType> entities);

	BillerType dto2Entity(BillerTypeDto dto);

    Collection<BillerType> dtos2Entities(Collection<BillerTypeDto> dtos);
} 