package com.cwg.billsnpay.service.gen;

import com.cwg.billsnpay.domain.AppDistrict;
import com.cwg.billsnpay.dto.domain.AppDistrictDto;
import com.cwg.billsnpay.repository.AppDistrictRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;

/**
 * @author : Clement Nosariemen Ojo
 * @email *: clement.ojo@live.com, clement.ojo@cwlgroup.com
 * @date **: November 26, 2016  09:53 AM
 * -------------------------------------------------------------
 */
@Transactional
public interface AppDistrictService extends AbstractService<AppDistrict, String> {

	
	AppDistrictRepository getRepository();

	AppDistrict getNewWithDefaults();


	AppDistrictDto entity2DTO(AppDistrict entity);

	Collection<AppDistrictDto> entities2DTOs(Collection<AppDistrict> entities);

	AppDistrict dto2Entity(AppDistrictDto dto);

    Collection<AppDistrict> dtos2Entities(Collection<AppDistrictDto> dtos);
} 