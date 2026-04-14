package com.cwg.billsnpay.service.gen;

import com.cwg.billsnpay.domain.AppUserTitle;
import com.cwg.billsnpay.dto.domain.AppUserTitleDto;
import com.cwg.billsnpay.repository.AppUserTitleRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;

/**
 * @author : Clement Nosariemen Ojo
 * @email *: clement.ojo@live.com, clement.ojo@cwlgroup.com
 * @date **: November 26, 2016  09:53 AM
 * -------------------------------------------------------------
 */
@Transactional
public interface AppUserTitleService extends AbstractService<AppUserTitle, String> {

	
	AppUserTitleRepository getRepository();

	AppUserTitle getNewWithDefaults();


	AppUserTitleDto entity2DTO(AppUserTitle entity);

	Collection<AppUserTitleDto> entities2DTOs(Collection<AppUserTitle> entities);

	AppUserTitle dto2Entity(AppUserTitleDto dto);

    Collection<AppUserTitle> dtos2Entities(Collection<AppUserTitleDto> dtos);
} 