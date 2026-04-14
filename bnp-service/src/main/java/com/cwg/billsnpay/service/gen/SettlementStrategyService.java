package com.cwg.billsnpay.service.gen;

import com.cwg.billsnpay.domain.SettlementStrategy;
import com.cwg.billsnpay.dto.domain.SettlementStrategyDto;
import com.cwg.billsnpay.repository.SettlementStrategyRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;

/**
 * added manually
 * @author : Chukwudum Ekwueme
 * @email *: chidumekekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @date **: Jan 24, 2017 3:03:49 AM
 * -------------------------------------------------------------
 */
@Transactional
public interface SettlementStrategyService extends AbstractService<SettlementStrategy, String> {


	SettlementStrategyRepository getRepository();

	SettlementStrategy getNewWithDefaults();


	SettlementStrategyDto entity2DTO(SettlementStrategy entity);

	Collection<SettlementStrategyDto> entities2DTOs(Collection<SettlementStrategy> entities);

	SettlementStrategy dto2Entity(SettlementStrategyDto dto);

    Collection<SettlementStrategy> dtos2Entities(Collection<SettlementStrategyDto> dtos);
} 