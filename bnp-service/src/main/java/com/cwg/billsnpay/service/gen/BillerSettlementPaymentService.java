package com.cwg.billsnpay.service.gen;

import com.cwg.billsnpay.domain.BillerSettlementPayment;
import com.cwg.billsnpay.dto.domain.BillerSettlementPaymentDto;
import com.cwg.billsnpay.repository.BillerSettlementPaymentRepository;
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
public interface BillerSettlementPaymentService extends AbstractService<BillerSettlementPayment, String> {


	BillerSettlementPaymentRepository getRepository();

	BillerSettlementPayment getNewWithDefaults();


	BillerSettlementPaymentDto entity2DTO(BillerSettlementPayment entity);

	Collection<BillerSettlementPaymentDto> entities2DTOs(Collection<BillerSettlementPayment> entities);

	BillerSettlementPayment dto2Entity(BillerSettlementPaymentDto dto);

    Collection<BillerSettlementPayment> dtos2Entities(Collection<BillerSettlementPaymentDto> dtos);
} 