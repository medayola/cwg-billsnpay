package com.cwg.billsnpay.service.gen;

import com.cwg.billsnpay.domain.ConsumerBillBreakDownPreference;
import com.cwg.billsnpay.dto.domain.ConsumerBillBreakDownPreferenceDto;
import com.cwg.billsnpay.repository.ConsumerBillBreakDownPreferenceRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;

/**
 * @author : Clement Nosariemen Ojo
 * @email *: clement.ojo@live.com, clement.ojo@cwlgroup.com
 * @date **: November 26, 2016  09:53 AM
 * -------------------------------------------------------------
 */
@Transactional
public interface ConsumerBillBreakDownPreferenceService extends AbstractService<ConsumerBillBreakDownPreference, String> {

	
	ConsumerBillBreakDownPreferenceRepository getRepository();

	ConsumerBillBreakDownPreference getNewWithDefaults();


	ConsumerBillBreakDownPreferenceDto entity2DTO(ConsumerBillBreakDownPreference entity);

	Collection<ConsumerBillBreakDownPreferenceDto> entities2DTOs(Collection<ConsumerBillBreakDownPreference> entities);

	ConsumerBillBreakDownPreference dto2Entity(ConsumerBillBreakDownPreferenceDto dto);

    Collection<ConsumerBillBreakDownPreference> dtos2Entities(Collection<ConsumerBillBreakDownPreferenceDto> dtos);
} 