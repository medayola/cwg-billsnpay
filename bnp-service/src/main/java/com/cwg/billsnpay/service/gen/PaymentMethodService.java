package com.cwg.billsnpay.service.gen;

import com.cwg.billsnpay.domain.PaymentMethod;
import com.cwg.billsnpay.dto.domain.PaymentMethodDto;
import com.cwg.billsnpay.repository.PaymentMethodRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;

/**
 * @author : Clement Nosariemen Ojo
 * @email *: clement.ojo@live.com, clement.ojo@cwlgroup.com
 * @date **: November 26, 2016  09:53 AM
 * -------------------------------------------------------------
 */
@Transactional
public interface PaymentMethodService extends AbstractService<PaymentMethod, String> {

	
	PaymentMethodRepository getRepository();

	PaymentMethod getNewWithDefaults();


	PaymentMethodDto entity2DTO(PaymentMethod entity);

	Collection<PaymentMethodDto> entities2DTOs(Collection<PaymentMethod> entities);

	PaymentMethod dto2Entity(PaymentMethodDto dto);

    Collection<PaymentMethod> dtos2Entities(Collection<PaymentMethodDto> dtos);
} 