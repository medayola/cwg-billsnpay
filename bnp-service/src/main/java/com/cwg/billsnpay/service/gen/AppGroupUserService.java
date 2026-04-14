package com.cwg.billsnpay.service.gen;

import com.cwg.billsnpay.domain.AppGroupUser;
import com.cwg.billsnpay.dto.domain.AppGroupUserDto;
import com.cwg.billsnpay.repository.AppGroupUserRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;

/**
 * @author : Clement Nosariemen Ojo
 * @email *: clement.ojo@live.com, clement.ojo@cwlgroup.com
 * @date **: November 26, 2016  09:53 AM
 * -------------------------------------------------------------
 */
@Transactional
public interface AppGroupUserService extends AbstractService<AppGroupUser, String> {

	
	AppGroupUserRepository getRepository();

	AppGroupUser getNewWithDefaults();


	AppGroupUserDto entity2DTO(AppGroupUser entity);

	Collection<AppGroupUserDto> entities2DTOs(Collection<AppGroupUser> entities);

	AppGroupUser dto2Entity(AppGroupUserDto dto);

    Collection<AppGroupUser> dtos2Entities(Collection<AppGroupUserDto> dtos);
} 