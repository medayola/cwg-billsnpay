package com.cwg.billsnpay.service.gen;

import com.cwg.billsnpay.domain.Address;
import com.cwg.billsnpay.dto.domain.AddressDto;
import com.cwg.billsnpay.repository.AddressRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;

/**
 * @author : Clement Nosariemen Ojo
 * @email *: clement.ojo@live.com, clement.ojo@cwlgroup.com
 * @date **: November 26, 2016  09:53 AM
 * -------------------------------------------------------------
 */
@Transactional
public interface AddressService extends AbstractService<Address, String> {

	
	AddressRepository getRepository();

	Address getNewWithDefaults();


	AddressDto entity2DTO(Address entity);

	Collection<AddressDto> entities2DTOs(Collection<Address> entities);

	Address dto2Entity(AddressDto dto);

    Collection<Address> dtos2Entities(Collection<AddressDto> dtos);
} 