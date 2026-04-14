package com.cwg.billsnpay.service.gen;

import com.cwg.billsnpay.domain.BillerSettlementStrategy;
import com.cwg.billsnpay.dto.domain.BillerSettlementStrategyDto;
import com.cwg.billsnpay.repository.BillerSettlementStrategyRepository;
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
public interface BillerSettlementStrategyService extends AbstractService<BillerSettlementStrategy, String> {


	BillerSettlementStrategyRepository getRepository();

	BillerSettlementStrategy getNewWithDefaults();


	BillerSettlementStrategyDto entity2DTO(BillerSettlementStrategy entity);

	Collection<BillerSettlementStrategyDto> entities2DTOs(Collection<BillerSettlementStrategy> entities);

	BillerSettlementStrategy dto2Entity(BillerSettlementStrategyDto dto);

    Collection<BillerSettlementStrategy> dtos2Entities(Collection<BillerSettlementStrategyDto> dtos);
} 