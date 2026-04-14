package com.cwg.billsnpay.service.gen;

import com.cwg.billsnpay.domain.AppCorrespondenceLanguageType;
import com.cwg.billsnpay.dto.domain.AppCorrespondenceLanguageTypeDto;
import com.cwg.billsnpay.repository.AppCorrespondenceLanguageTypeRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;

/**
 * @author : Clement Nosariemen Ojo
 * @email *: clement.ojo@live.com, clement.ojo@cwlgroup.com
 * @date **: November 26, 2016  09:53 AM
 * -------------------------------------------------------------
 */
@Transactional
public interface AppCorrespondenceLanguageTypeService extends AbstractService<AppCorrespondenceLanguageType, String> {

	
	AppCorrespondenceLanguageTypeRepository getRepository();

	AppCorrespondenceLanguageType getNewWithDefaults();


	AppCorrespondenceLanguageTypeDto entity2DTO(AppCorrespondenceLanguageType entity);

	Collection<AppCorrespondenceLanguageTypeDto> entities2DTOs(Collection<AppCorrespondenceLanguageType> entities);

	AppCorrespondenceLanguageType dto2Entity(AppCorrespondenceLanguageTypeDto dto);

    Collection<AppCorrespondenceLanguageType> dtos2Entities(Collection<AppCorrespondenceLanguageTypeDto> dtos);
} 