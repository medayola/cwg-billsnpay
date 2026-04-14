package com.cwg.billsnpay.service.gen;

import com.cwg.billsnpay.domain.CustomBillConvenienceFee;
import com.cwg.billsnpay.dto.domain.CustomBillConvenienceFeeDto;
import com.cwg.billsnpay.repository.CustomBillConvenienceFeeRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;

/**
 * @author : Clement Nosariemen Ojo
 * @email *: clement.ojo@live.com, clement.ojo@cwlgroup.com
 * @date **: November 26, 2016  09:53 AM
 * -------------------------------------------------------------
 */
@Transactional
public interface CustomBillConvenienceFeeService extends AbstractService<CustomBillConvenienceFee, String> {

	
	CustomBillConvenienceFeeRepository getRepository();

	CustomBillConvenienceFee getNewWithDefaults();


	CustomBillConvenienceFeeDto entity2DTO(CustomBillConvenienceFee entity);

	Collection<CustomBillConvenienceFeeDto> entities2DTOs(Collection<CustomBillConvenienceFee> entities);

	CustomBillConvenienceFee dto2Entity(CustomBillConvenienceFeeDto dto);

    Collection<CustomBillConvenienceFee> dtos2Entities(Collection<CustomBillConvenienceFeeDto> dtos);
} 