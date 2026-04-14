package com.cwg.billsnpay.service.gen;

import com.cwg.billsnpay.domain.ServiceInputScheme;
import com.cwg.billsnpay.dto.domain.ServiceInputSchemeDto;
import com.cwg.billsnpay.repository.ServiceInputSchemeRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;

/**
 * @author : Clement Nosariemen Ojo
 * @email *: clement.ojo@live.com, clement.ojo@cwlgroup.com
 * @date **: November 26, 2016  09:53 AM
 * -------------------------------------------------------------
 */
@Transactional
public interface ServiceInputSchemeService extends AbstractService<ServiceInputScheme, String> {

	
	ServiceInputSchemeRepository getRepository();

	ServiceInputScheme getNewWithDefaults();


	ServiceInputSchemeDto entity2DTO(ServiceInputScheme entity);

	Collection<ServiceInputSchemeDto> entities2DTOs(Collection<ServiceInputScheme> entities);

	ServiceInputScheme dto2Entity(ServiceInputSchemeDto dto);

    Collection<ServiceInputScheme> dtos2Entities(Collection<ServiceInputSchemeDto> dtos);
} 