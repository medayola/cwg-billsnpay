package com.cwg.billsnpay.service.gen;

import com.cwg.billsnpay.domain.AppGroup;
import com.cwg.billsnpay.dto.domain.AppGroupDto;
import com.cwg.billsnpay.repository.AppGroupRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.List;
/**
 * @author : Clement Nosariemen Ojo
 * @email *: clement.ojo@live.com, clement.ojo@cwlgroup.com
 * @date **: November 26, 2016  09:53 AM
 * -------------------------------------------------------------
 */
@Transactional
public interface AppGroupService extends AbstractService<AppGroup, String> {

	
	AppGroupRepository getRepository();

	AppGroup getNewWithDefaults();

	List<AppGroupDto> getAllSystemGroups();

	AppGroupDto entity2DTO(AppGroup entity);

	Collection<AppGroupDto> entities2DTOs(Collection<AppGroup> entities);

	AppGroup dto2Entity(AppGroupDto dto);

    Collection<AppGroup> dtos2Entities(Collection<AppGroupDto> dtos);
} 