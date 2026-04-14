package com.cwg.billsnpay.service.gen;

import com.cwg.billsnpay.domain.AppRole;
import com.cwg.billsnpay.dto.domain.AppRoleDto;
import com.cwg.billsnpay.repository.AppRoleRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;

/**
 * @author : Clement Nosariemen Ojo
 * @email *: clement.ojo@live.com, clement.ojo@cwlgroup.com
 * @date **: November 26, 2016  09:53 AM
 * -------------------------------------------------------------
 */
@Transactional
public interface AppRoleService extends AbstractService<AppRole, String> {

	
	AppRoleRepository getRepository();

	AppRole getNewWithDefaults();


	AppRoleDto entity2DTO(AppRole entity);

	Collection<AppRoleDto> entities2DTOs(Collection<AppRole> entities);

	AppRole dto2Entity(AppRoleDto dto);

    Collection<AppRole> dtos2Entities(Collection<AppRoleDto> dtos);
} 