package com.cwg.billsnpay.service.gen;

import com.cwg.billsnpay.domain.ProcessingFeeBurdenBearerType;
import com.cwg.billsnpay.dto.domain.ProcessingFeeBurdenBearerTypeDto;
import com.cwg.billsnpay.repository.ProcessingFeeBurdenBearerTypeRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;

/**
 * @author : Clement Nosariemen Ojo
 * @email *: clement.ojo@live.com, clement.ojo@cwlgroup.com
 * @date **: November 26, 2016  09:53 AM
 * -------------------------------------------------------------
 */
@Transactional
public interface ProcessingFeeBurdenBearerTypeService extends AbstractService<ProcessingFeeBurdenBearerType, String> {

	
	ProcessingFeeBurdenBearerTypeRepository getRepository();

	ProcessingFeeBurdenBearerType getNewWithDefaults();


	ProcessingFeeBurdenBearerTypeDto entity2DTO(ProcessingFeeBurdenBearerType entity);

	Collection<ProcessingFeeBurdenBearerTypeDto> entities2DTOs(Collection<ProcessingFeeBurdenBearerType> entities);

	ProcessingFeeBurdenBearerType dto2Entity(ProcessingFeeBurdenBearerTypeDto dto);

    Collection<ProcessingFeeBurdenBearerType> dtos2Entities(Collection<ProcessingFeeBurdenBearerTypeDto> dtos);
} 