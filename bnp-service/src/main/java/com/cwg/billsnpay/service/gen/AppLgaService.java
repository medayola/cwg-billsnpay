package com.cwg.billsnpay.service.gen;

import com.cwg.billsnpay.domain.AppLga;
import com.cwg.billsnpay.domain.AppStateProvince;
import com.cwg.billsnpay.dto.domain.AppLgaDto;
import com.cwg.billsnpay.repository.AppLgaRepository;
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
public interface AppLgaService extends AbstractService<AppLga, String> {

	
	AppLgaRepository getRepository();

	AppLga getNewWithDefaults();

	List<AppLga> findAllByStateProvince(AppStateProvince appStateProvince);

	AppLgaDto entity2DTO(AppLga entity);

	Collection<AppLgaDto> entities2DTOs(Collection<AppLga> entities);

	AppLga dto2Entity(AppLgaDto dto);

    Collection<AppLga> dtos2Entities(Collection<AppLgaDto> dtos);
} 