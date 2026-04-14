package com.cwg.billsnpay.service.gen;

import com.cwg.billsnpay.domain.ServiceTemp;
import com.cwg.billsnpay.dto.domain.ServiceTempDto;
import com.cwg.billsnpay.repository.ServiceTempRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;

/**
 * @author : Clement Nosariemen Ojo
 * @email *: clement.ojo@live.com, clement.ojo@cwlgroup.com
 * @date **: November 26, 2016  09:53 AM
 * -------------------------------------------------------------
 */
@Transactional
public interface ServiceTempService extends AbstractService<ServiceTemp, String> {

	
	ServiceTempRepository getRepository();

	ServiceTemp getNewWithDefaults();


	ServiceTempDto entity2DTO(ServiceTemp entity);

	Collection<ServiceTempDto> entities2DTOs(Collection<ServiceTemp> entities);

	ServiceTemp dto2Entity(ServiceTempDto dto);

    Collection<ServiceTemp> dtos2Entities(Collection<ServiceTempDto> dtos);
} 