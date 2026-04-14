package com.cwg.billsnpay.service.gen;

import com.cwg.billsnpay.domain.BillBreakDownPreference;
import com.cwg.billsnpay.dto.domain.BillBreakDownPreferenceDto;
import com.cwg.billsnpay.repository.BillBreakDownPreferenceRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;

/**
 * @author : Clement Nosariemen Ojo
 * @email *: clement.ojo@live.com, clement.ojo@cwlgroup.com
 * @date **: November 26, 2016  09:53 AM
 * -------------------------------------------------------------
 */
@Transactional
public interface BillBreakDownPreferenceService extends AbstractService<BillBreakDownPreference, String> {

	
	BillBreakDownPreferenceRepository getRepository();

	BillBreakDownPreference getNewWithDefaults();


	BillBreakDownPreferenceDto entity2DTO(BillBreakDownPreference entity);

	Collection<BillBreakDownPreferenceDto> entities2DTOs(Collection<BillBreakDownPreference> entities);

	BillBreakDownPreference dto2Entity(BillBreakDownPreferenceDto dto);

    Collection<BillBreakDownPreference> dtos2Entities(Collection<BillBreakDownPreferenceDto> dtos);
} 