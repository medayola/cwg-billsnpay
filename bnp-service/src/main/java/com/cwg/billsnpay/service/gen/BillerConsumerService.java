package com.cwg.billsnpay.service.gen;

import com.cwg.billsnpay.domain.BillerConsumer;
import com.cwg.billsnpay.dto.domain.BillerConsumerDto;
import com.cwg.billsnpay.repository.BillerConsumerRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;

/**
 * @author : Clement Nosariemen Ojo
 * @email *: clement.ojo@live.com, clement.ojo@cwlgroup.com
 * @date **: November 26, 2016  09:53 AM
 * -------------------------------------------------------------
 */
@Transactional
public interface BillerConsumerService extends AbstractService<BillerConsumer, String> {

	
	BillerConsumerRepository getRepository();

	BillerConsumer getNewWithDefaults();


	BillerConsumerDto entity2DTO(BillerConsumer entity);

	Collection<BillerConsumerDto> entities2DTOs(Collection<BillerConsumer> entities);

	BillerConsumer dto2Entity(BillerConsumerDto dto);

    Collection<BillerConsumer> dtos2Entities(Collection<BillerConsumerDto> dtos);
} 