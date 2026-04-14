package com.cwg.billsnpay.service.gen;

import com.cwg.billsnpay.domain.AppUserLoginHistory;
import com.cwg.billsnpay.dto.domain.AppUserLoginHistoryDto;
import com.cwg.billsnpay.repository.AppUserLoginHistoryRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;

/**
 * @author : Clement Nosariemen Ojo
 * @email *: clement.ojo@live.com, clement.ojo@cwlgroup.com
 * @date **: November 26, 2016  09:53 AM
 * -------------------------------------------------------------
 */
@Transactional
public interface AppUserLoginHistoryService extends AbstractService<AppUserLoginHistory, String> {

	
	AppUserLoginHistoryRepository getRepository();

	AppUserLoginHistory getNewWithDefaults();


	AppUserLoginHistoryDto entity2DTO(AppUserLoginHistory entity);

	Collection<AppUserLoginHistoryDto> entities2DTOs(Collection<AppUserLoginHistory> entities);

	AppUserLoginHistory dto2Entity(AppUserLoginHistoryDto dto);

    Collection<AppUserLoginHistory> dtos2Entities(Collection<AppUserLoginHistoryDto> dtos);
} 