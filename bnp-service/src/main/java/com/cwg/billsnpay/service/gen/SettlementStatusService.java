package com.cwg.billsnpay.service.gen;

import com.cwg.billsnpay.domain.SettlementStatus;
import com.cwg.billsnpay.dto.domain.SettlementStatusDto;
import com.cwg.billsnpay.repository.SettlementStatusRepository;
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
public interface SettlementStatusService extends AbstractService<SettlementStatus, String> {

	
	SettlementStatusRepository getRepository();

	SettlementStatus getNewWithDefaults();


	SettlementStatusDto entity2DTO(SettlementStatus entity);

	Collection<SettlementStatusDto> entities2DTOs(Collection<SettlementStatus> entities);

	SettlementStatus dto2Entity(SettlementStatusDto dto);

    Collection<SettlementStatus> dtos2Entities(Collection<SettlementStatusDto> dtos);
} 