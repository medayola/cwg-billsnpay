package com.cwg.billsnpay.service.gen;

import com.cwg.billsnpay.domain.SettlementMode;
import com.cwg.billsnpay.dto.domain.SettlementModeDto;
import com.cwg.billsnpay.repository.SettlementModeRepository;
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
public interface SettlementModeService extends AbstractService<SettlementMode, String> {


	SettlementModeRepository getRepository();

	SettlementMode getNewWithDefaults();


	SettlementModeDto entity2DTO(SettlementMode entity);

	Collection<SettlementModeDto> entities2DTOs(Collection<SettlementMode> entities);

	SettlementMode dto2Entity(SettlementModeDto dto);

    Collection<SettlementMode> dtos2Entities(Collection<SettlementModeDto> dtos);
} 