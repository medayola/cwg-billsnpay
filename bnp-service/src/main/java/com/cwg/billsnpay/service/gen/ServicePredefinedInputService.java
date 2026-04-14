package com.cwg.billsnpay.service.gen;

import com.cwg.billsnpay.domain.ServicePredefinedInput;
import com.cwg.billsnpay.dto.domain.ServicePredefinedInputDto;
import com.cwg.billsnpay.repository.ServicePredefinedInputRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;

/**
 * @author : Clement Nosariemen Ojo
 * @email *: clement.ojo@live.com, clement.ojo@cwlgroup.com
 * @date **: November 26, 2016  09:53 AM
 * -------------------------------------------------------------
 */
@Transactional
public interface ServicePredefinedInputService extends AbstractService<ServicePredefinedInput, String> {

	
	ServicePredefinedInputRepository getRepository();

	ServicePredefinedInput getNewWithDefaults();


	ServicePredefinedInputDto entity2DTO(ServicePredefinedInput entity);

	Collection<ServicePredefinedInputDto> entities2DTOs(Collection<ServicePredefinedInput> entities);

	ServicePredefinedInput dto2Entity(ServicePredefinedInputDto dto);

    Collection<ServicePredefinedInput> dtos2Entities(Collection<ServicePredefinedInputDto> dtos);
} 