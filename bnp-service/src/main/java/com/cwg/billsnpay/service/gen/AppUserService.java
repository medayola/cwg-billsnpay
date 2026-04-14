package com.cwg.billsnpay.service.gen;

import com.cwg.billsnpay.domain.AppUser;
import com.cwg.billsnpay.dto.domain.AppUserDto;
import com.cwg.billsnpay.repository.AppUserRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;

/**
 * @author : Clement Nosariemen Ojo
 * @email *: clement.ojo@live.com, clement.ojo@cwlgroup.com
 * @date **: November 26, 2016  09:53 AM
 * -------------------------------------------------------------
 */
@Transactional
public interface AppUserService extends AbstractService<AppUser, String> {

	
	AppUserRepository getRepository();

	AppUser getNewWithDefaults();


	AppUserDto entity2DTO(AppUser entity);

	Collection<AppUserDto> entities2DTOs(Collection<AppUser> entities);

	AppUser dto2Entity(AppUserDto dto);

    Collection<AppUser> dtos2Entities(Collection<AppUserDto> dtos);
} 