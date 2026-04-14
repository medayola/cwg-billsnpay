package com.cwg.billsnpay.service.gen;

import com.cwg.billsnpay.domain.BillBreakDownPreferenceType;
import com.cwg.billsnpay.dto.domain.BillBreakDownPreferenceTypeDto;
import com.cwg.billsnpay.repository.BillBreakDownPreferenceTypeRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;

/**
 * @author : Clement Nosariemen Ojo
 * @email *: clement.ojo@live.com, clement.ojo@cwlgroup.com
 * @date **: November 26, 2016  09:53 AM
 * -------------------------------------------------------------
 */
@Transactional
public interface BillBreakDownPreferenceTypeService extends AbstractService<BillBreakDownPreferenceType, String> {

	
	BillBreakDownPreferenceTypeRepository getRepository();

	BillBreakDownPreferenceType getNewWithDefaults();


	BillBreakDownPreferenceTypeDto entity2DTO(BillBreakDownPreferenceType entity);

	Collection<BillBreakDownPreferenceTypeDto> entities2DTOs(Collection<BillBreakDownPreferenceType> entities);

	BillBreakDownPreferenceType dto2Entity(BillBreakDownPreferenceTypeDto dto);

    Collection<BillBreakDownPreferenceType> dtos2Entities(Collection<BillBreakDownPreferenceTypeDto> dtos);
} 