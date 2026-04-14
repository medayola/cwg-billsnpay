package com.cwg.billsnpay.service.gen;

import com.cwg.billsnpay.domain.AppUserAddress;
import com.cwg.billsnpay.dto.domain.AppUserAddressDto;
import com.cwg.billsnpay.repository.AppUserAddressRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;

/**
 * @author : Clement Nosariemen Ojo
 * @email *: clement.ojo@live.com, clement.ojo@cwlgroup.com
 * @date **: November 26, 2016  09:53 AM
 * -------------------------------------------------------------
 */
@Transactional
public interface AppUserAddressService extends AbstractService<AppUserAddress, String> {

	
	AppUserAddressRepository getRepository();

	AppUserAddress getNewWithDefaults();


	AppUserAddressDto entity2DTO(AppUserAddress entity);

	Collection<AppUserAddressDto> entities2DTOs(Collection<AppUserAddress> entities);

	AppUserAddress dto2Entity(AppUserAddressDto dto);

    Collection<AppUserAddress> dtos2Entities(Collection<AppUserAddressDto> dtos);
} 