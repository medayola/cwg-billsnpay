package com.cwg.billsnpay.service.gen;

import com.cwg.billsnpay.domain.AppCountry;
import com.cwg.billsnpay.domain.AppStateProvince;
import com.cwg.billsnpay.dto.domain.AppStateProvinceDto;
import com.cwg.billsnpay.repository.AppStateProvinceRepository;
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
public interface AppStateProvinceService extends AbstractService<AppStateProvince, String> {

	
	AppStateProvinceRepository getRepository();

	AppStateProvince getNewWithDefaults();


	AppStateProvinceDto entity2DTO(AppStateProvince entity);

	Collection<AppStateProvinceDto> entities2DTOs(Collection<AppStateProvince> entities);

	AppStateProvince dto2Entity(AppStateProvinceDto dto);

	List<AppStateProvince> findAllByCountry(AppCountry appCountry);

    Collection<AppStateProvince> dtos2Entities(Collection<AppStateProvinceDto> dtos);
} 