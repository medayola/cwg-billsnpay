package com.cwg.billsnpay.service.gen;

import com.cwg.billsnpay.domain.BillerSettlement;
import com.cwg.billsnpay.dto.domain.BillerSettlementDto;
import com.cwg.billsnpay.repository.BillerSettlementRepository;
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
public interface BillerSettlementService extends AbstractService<BillerSettlement, String> {


	BillerSettlementRepository getRepository();

	BillerSettlement getNewWithDefaults();


	BillerSettlementDto entity2DTO(BillerSettlement entity);

	Collection<BillerSettlementDto> entities2DTOs(Collection<BillerSettlement> entities);

	BillerSettlement dto2Entity(BillerSettlementDto dto);

    Collection<BillerSettlement> dtos2Entities(Collection<BillerSettlementDto> dtos);
} 