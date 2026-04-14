package com.cwg.billsnpay.service.gen;

import com.cwg.billsnpay.domain.SwitchBillPayment;
import com.cwg.billsnpay.dto.domain.SwitchBillPaymentDto;
import com.cwg.billsnpay.repository.SwitchBillPaymentRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;

/**
 * @author : Clement Nosariemen Ojo
 * @email *: clement.ojo@live.com, clement.ojo@cwlgroup.com
 * @date **: November 26, 2016  09:53 AM
 * -------------------------------------------------------------
 */
@Transactional
public interface SwitchBillPaymentService extends AbstractService<SwitchBillPayment, String> {

	
	SwitchBillPaymentRepository getRepository();

	SwitchBillPayment getNewWithDefaults();


	SwitchBillPaymentDto entity2DTO(SwitchBillPayment entity);

	Collection<SwitchBillPaymentDto> entities2DTOs(Collection<SwitchBillPayment> entities);

	SwitchBillPayment dto2Entity(SwitchBillPaymentDto dto);

    Collection<SwitchBillPayment> dtos2Entities(Collection<SwitchBillPaymentDto> dtos);
} 