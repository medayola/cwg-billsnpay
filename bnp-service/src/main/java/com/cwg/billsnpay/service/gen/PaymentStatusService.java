package com.cwg.billsnpay.service.gen;

import com.cwg.billsnpay.domain.PaymentStatus;
import com.cwg.billsnpay.dto.domain.PaymentStatusDto;
import com.cwg.billsnpay.repository.PaymentStatusRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;

/**
 * @author : Clement Nosariemen Ojo
 * @email *: clement.ojo@live.com, clement.ojo@cwlgroup.com
 * @date **: November 26, 2016  09:53 AM
 * -------------------------------------------------------------
 */
@Transactional
public interface PaymentStatusService extends AbstractService<PaymentStatus, String> {

	
	PaymentStatusRepository getRepository();

	PaymentStatus getNewWithDefaults();


	PaymentStatusDto entity2DTO(PaymentStatus entity);

	Collection<PaymentStatusDto> entities2DTOs(Collection<PaymentStatus> entities);

	PaymentStatus dto2Entity(PaymentStatusDto dto);

    Collection<PaymentStatus> dtos2Entities(Collection<PaymentStatusDto> dtos);
} 