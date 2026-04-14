package com.cwg.billsnpay.service.gen;

import com.cwg.billsnpay.domain.AppCountry;
import com.cwg.billsnpay.dto.domain.AppCountryDto;
import com.cwg.billsnpay.repository.AppCountryRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;

/**
 * @author : Clement Nosariemen Ojo
 * @email *: clement.ojo@live.com, clement.ojo@cwlgroup.com
 * @date **: November 26, 2016  09:53 AM
 * -------------------------------------------------------------
 */
@Transactional
public interface AppCountryService extends AbstractService<AppCountry, String> {

	
	AppCountryRepository getRepository();

	AppCountry getNewWithDefaults();


	AppCountryDto entity2DTO(AppCountry entity);

	Collection<AppCountryDto> entities2DTOs(Collection<AppCountry> entities);

	AppCountry dto2Entity(AppCountryDto dto);

    Collection<AppCountry> dtos2Entities(Collection<AppCountryDto> dtos);
} 