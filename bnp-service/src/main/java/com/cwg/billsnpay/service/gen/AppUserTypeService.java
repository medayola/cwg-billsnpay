package com.cwg.billsnpay.service.gen;

import com.cwg.billsnpay.domain.AppUserType;
import com.cwg.billsnpay.dto.domain.AppUserTypeDto;
import com.cwg.billsnpay.repository.AppUserTypeRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;

/**
 * @author : Clement Nosariemen Ojo
 * @email *: clement.ojo@live.com, clement.ojo@cwlgroup.com
 * @date **: November 26, 2016  09:53 AM
 * -------------------------------------------------------------
 */
@Transactional
public interface AppUserTypeService extends AbstractService<AppUserType, String> {

	
	AppUserTypeRepository getRepository();

	AppUserType getNewWithDefaults();


	AppUserTypeDto entity2DTO(AppUserType entity);

	Collection<AppUserTypeDto> entities2DTOs(Collection<AppUserType> entities);

	AppUserType dto2Entity(AppUserTypeDto dto);

    Collection<AppUserType> dtos2Entities(Collection<AppUserTypeDto> dtos);
} 