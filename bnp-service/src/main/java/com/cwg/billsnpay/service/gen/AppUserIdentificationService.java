package com.cwg.billsnpay.service.gen;

import com.cwg.billsnpay.domain.AppUserIdentification;
import com.cwg.billsnpay.dto.domain.AppUserIdentificationDto;
import com.cwg.billsnpay.repository.AppUserIdentificationRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;

/**
 * @author : Clement Nosariemen Ojo
 * @email *: clement.ojo@live.com, clement.ojo@cwlgroup.com
 * @date **: November 26, 2016  09:53 AM
 * -------------------------------------------------------------
 */
@Transactional
public interface AppUserIdentificationService extends AbstractService<AppUserIdentification, String> {

	
	AppUserIdentificationRepository getRepository();

	AppUserIdentification getNewWithDefaults();


	AppUserIdentificationDto entity2DTO(AppUserIdentification entity);

	Collection<AppUserIdentificationDto> entities2DTOs(Collection<AppUserIdentification> entities);

	AppUserIdentification dto2Entity(AppUserIdentificationDto dto);

    Collection<AppUserIdentification> dtos2Entities(Collection<AppUserIdentificationDto> dtos);
} 