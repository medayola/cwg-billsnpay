package com.cwg.billsnpay.service.gen;

import com.cwg.billsnpay.domain.AppIdentificationType;
import com.cwg.billsnpay.dto.domain.AppIdentificationTypeDto;
import com.cwg.billsnpay.repository.AppIdentificationTypeRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;

/**
 * @author : Clement Nosariemen Ojo
 * @email *: clement.ojo@live.com, clement.ojo@cwlgroup.com
 * @date **: November 26, 2016  09:53 AM
 * -------------------------------------------------------------
 */
@Transactional
public interface AppIdentificationTypeService extends AbstractService<AppIdentificationType, String> {

	
	AppIdentificationTypeRepository getRepository();

	AppIdentificationType getNewWithDefaults();


	AppIdentificationTypeDto entity2DTO(AppIdentificationType entity);

	Collection<AppIdentificationTypeDto> entities2DTOs(Collection<AppIdentificationType> entities);

	AppIdentificationType dto2Entity(AppIdentificationTypeDto dto);

    Collection<AppIdentificationType> dtos2Entities(Collection<AppIdentificationTypeDto> dtos);
} 