package com.cwg.billsnpay.service.gen;

import com.cwg.billsnpay.domain.UploadBatchConsumer;
import com.cwg.billsnpay.dto.domain.UploadBatchConsumerDto;
import com.cwg.billsnpay.repository.UploadBatchConsumerRepository;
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
public interface UploadBatchConsumerService extends AbstractService<UploadBatchConsumer, String> {


	UploadBatchConsumerRepository getRepository();

	UploadBatchConsumer getNewWithDefaults();


	UploadBatchConsumerDto entity2DTO(UploadBatchConsumer entity);

	Collection<UploadBatchConsumerDto> entities2DTOs(Collection<UploadBatchConsumer> entities);

	UploadBatchConsumer dto2Entity(UploadBatchConsumerDto dto);

    Collection<UploadBatchConsumer> dtos2Entities(Collection<UploadBatchConsumerDto> dtos);
} 