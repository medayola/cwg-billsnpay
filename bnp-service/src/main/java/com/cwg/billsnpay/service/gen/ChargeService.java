package com.cwg.billsnpay.service.gen;

import com.cwg.billsnpay.domain.Charge;
import com.cwg.billsnpay.dto.domain.ChargeDto;
import com.cwg.billsnpay.repository.ChargeRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;

/**
 * @author : Clement Nosariemen Ojo
 * @email *: clement.ojo@live.com, clement.ojo@cwlgroup.com
 * @date **: November 26, 2016  09:53 AM
 * -------------------------------------------------------------
 */
@Transactional
public interface ChargeService extends AbstractService<Charge, String> {

	
	ChargeRepository getRepository();

	Charge getNewWithDefaults();


	ChargeDto entity2DTO(Charge entity);

	Collection<ChargeDto> entities2DTOs(Collection<Charge> entities);

	Charge dto2Entity(ChargeDto dto);

    Collection<Charge> dtos2Entities(Collection<ChargeDto> dtos);
} 