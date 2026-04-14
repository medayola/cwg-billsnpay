package com.cwg.billsnpay.service.gen;

import com.cwg.billsnpay.domain.AppGroupRole;
import com.cwg.billsnpay.dto.domain.AppGroupRoleDto;
import com.cwg.billsnpay.repository.AppGroupRoleRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;

/**
 * @author : Clement Nosariemen Ojo
 * @email *: clement.ojo@live.com, clement.ojo@cwlgroup.com
 * @date **: November 26, 2016  09:53 AM
 * -------------------------------------------------------------
 */
@Transactional
public interface AppGroupRoleService extends AbstractService<AppGroupRole, String> {

	
	AppGroupRoleRepository getRepository();

	AppGroupRole getNewWithDefaults();


	AppGroupRoleDto entity2DTO(AppGroupRole entity);

	Collection<AppGroupRoleDto> entities2DTOs(Collection<AppGroupRole> entities);

	AppGroupRole dto2Entity(AppGroupRoleDto dto);

    Collection<AppGroupRole> dtos2Entities(Collection<AppGroupRoleDto> dtos);
} 