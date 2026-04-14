package com.cwg.billsnpay.service.gen;

import com.cwg.billsnpay.domain.AppUserDetail;
import com.cwg.billsnpay.dto.domain.AppUserDetailDto;
import com.cwg.billsnpay.repository.AppUserDetailRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;

/**
 * @author : Clement Nosariemen Ojo
 * @email *: clement.ojo@live.com, clement.ojo@cwlgroup.com
 * @date **: November 26, 2016  09:53 AM
 * -------------------------------------------------------------
 */
@Transactional
public interface AppUserDetailService extends AbstractService<AppUserDetail, String> {

	
	AppUserDetailRepository getRepository();

	AppUserDetail getNewWithDefaults();


	AppUserDetailDto entity2DTO(AppUserDetail entity);

	Collection<AppUserDetailDto> entities2DTOs(Collection<AppUserDetail> entities);

	AppUserDetail dto2Entity(AppUserDetailDto dto);

    Collection<AppUserDetail> dtos2Entities(Collection<AppUserDetailDto> dtos);
} 