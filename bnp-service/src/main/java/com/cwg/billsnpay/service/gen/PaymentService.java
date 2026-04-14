package com.cwg.billsnpay.service.gen;

import com.cwg.billsnpay.domain.Payment;
import com.cwg.billsnpay.dto.domain.PaymentDto;
import com.cwg.billsnpay.repository.PaymentRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;

/**
 * @author : Clement Nosariemen Ojo
 * @email *: clement.ojo@live.com, clement.ojo@cwlgroup.com
 * @date **: November 26, 2016  09:53 AM
 * -------------------------------------------------------------
 */
@Transactional
public interface PaymentService extends AbstractService<Payment, String> {

	
	PaymentRepository getRepository();

	Payment getNewWithDefaults();


	PaymentDto entity2DTO(Payment entity);

	Collection<PaymentDto> entities2DTOs(Collection<Payment> entities);

	Payment dto2Entity(PaymentDto dto);

    Collection<Payment> dtos2Entities(Collection<PaymentDto> dtos);
} 