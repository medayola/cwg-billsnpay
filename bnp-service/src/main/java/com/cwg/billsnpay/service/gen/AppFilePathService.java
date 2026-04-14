package com.cwg.billsnpay.service.gen;

import com.cwg.billsnpay.domain.AppFilePath;
import com.cwg.billsnpay.dto.domain.AppFilePathDto;
import com.cwg.billsnpay.repository.AppFilePathRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;

/**
 * @author : Clement Nosariemen Ojo
 * @email *: clement.ojo@live.com, clement.ojo@cwlgroup.com
 * @date **: November 26, 2016  09:53 AM
 * -------------------------------------------------------------
 */
@Transactional
public interface AppFilePathService extends AbstractService<AppFilePath, String> {

	
	AppFilePathRepository getRepository();

	AppFilePath getNewWithDefaults();


	AppFilePathDto entity2DTO(AppFilePath entity);

	Collection<AppFilePathDto> entities2DTOs(Collection<AppFilePath> entities);

	AppFilePath dto2Entity(AppFilePathDto dto);

    Collection<AppFilePath> dtos2Entities(Collection<AppFilePathDto> dtos);
} 