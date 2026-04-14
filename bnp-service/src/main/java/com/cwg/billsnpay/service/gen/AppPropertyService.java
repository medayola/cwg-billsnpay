package com.cwg.billsnpay.service.gen;

import com.cwg.billsnpay.domain.AppProperty;
import com.cwg.billsnpay.dto.domain.AppPropertyDto;
import com.cwg.billsnpay.repository.AppPropertyRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;

/**
 * @author : Clement Nosariemen Ojo
 * @email *: clement.ojo@live.com, clement.ojo@cwlgroup.com
 * @date **: November 26, 2016  09:53 AM
 * -------------------------------------------------------------
 */
@Transactional
public interface AppPropertyService extends AbstractService<AppProperty, String> {

	
	AppPropertyRepository getRepository();

	AppProperty getNewWithDefaults();


	AppPropertyDto entity2DTO(AppProperty entity);

	Collection<AppPropertyDto> entities2DTOs(Collection<AppProperty> entities);

	AppProperty dto2Entity(AppPropertyDto dto);

    Collection<AppProperty> dtos2Entities(Collection<AppPropertyDto> dtos);
} 