package com.cwg.billsnpay.service.gen;

import com.cwg.billsnpay.domain.AddressType;
import com.cwg.billsnpay.dto.domain.AddressTypeDto;
import com.cwg.billsnpay.repository.AddressTypeRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;

/**
 * @author : Clement Nosariemen Ojo
 * @email *: clement.ojo@live.com, clement.ojo@cwlgroup.com
 * @date **: November 26, 2016  09:53 AM
 * -------------------------------------------------------------
 */
@Transactional
public interface AddressTypeService extends AbstractService<AddressType, String> {

	
	AddressTypeRepository getRepository();

	AddressType getNewWithDefaults();


	AddressTypeDto entity2DTO(AddressType entity);

	Collection<AddressTypeDto> entities2DTOs(Collection<AddressType> entities);

	AddressType dto2Entity(AddressTypeDto dto);

    Collection<AddressType> dtos2Entities(Collection<AddressTypeDto> dtos);
} 