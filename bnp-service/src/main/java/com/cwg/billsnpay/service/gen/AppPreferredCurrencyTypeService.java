package com.cwg.billsnpay.service.gen;

import com.cwg.billsnpay.domain.AppPreferredCurrencyType;
import com.cwg.billsnpay.dto.domain.AppPreferredCurrencyTypeDto;
import com.cwg.billsnpay.repository.AppPreferredCurrencyTypeRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;

/**
 * @author : Clement Nosariemen Ojo
 * @email *: clement.ojo@live.com, clement.ojo@cwlgroup.com
 * @date **: November 26, 2016  09:53 AM
 * -------------------------------------------------------------
 */
@Transactional
public interface AppPreferredCurrencyTypeService extends AbstractService<AppPreferredCurrencyType, String> {

	
	AppPreferredCurrencyTypeRepository getRepository();

	AppPreferredCurrencyType getNewWithDefaults();


	AppPreferredCurrencyTypeDto entity2DTO(AppPreferredCurrencyType entity);

	Collection<AppPreferredCurrencyTypeDto> entities2DTOs(Collection<AppPreferredCurrencyType> entities);

	AppPreferredCurrencyType dto2Entity(AppPreferredCurrencyTypeDto dto);

    Collection<AppPreferredCurrencyType> dtos2Entities(Collection<AppPreferredCurrencyTypeDto> dtos);
} 