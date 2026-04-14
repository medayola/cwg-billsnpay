package com.cwg.billsnpay.service.gen;

import com.cwg.billsnpay.domain.AppContinent;
import com.cwg.billsnpay.dto.domain.AppContinentDto;
import com.cwg.billsnpay.repository.AppContinentRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;

/**
 * @author : Clement Nosariemen Ojo
 * @email *: clement.ojo@live.com, clement.ojo@cwlgroup.com
 * @date **: November 26, 2016  09:53 AM
 * -------------------------------------------------------------
 */
@Transactional
public interface AppContinentService extends AbstractService<AppContinent, String> {

	
	AppContinentRepository getRepository();

	AppContinent getNewWithDefaults();


	AppContinentDto entity2DTO(AppContinent entity);

	Collection<AppContinentDto> entities2DTOs(Collection<AppContinent> entities);

	AppContinent dto2Entity(AppContinentDto dto);

    Collection<AppContinent> dtos2Entities(Collection<AppContinentDto> dtos);
} 