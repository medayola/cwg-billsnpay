package com.cwg.billsnpay.service.gen;

import com.cwg.billsnpay.domain.UploadBatch;
import com.cwg.billsnpay.dto.domain.UploadBatchDto;
import com.cwg.billsnpay.repository.UploadBatchRepository;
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
public interface UploadBatchService extends AbstractService<UploadBatch, String> {


	UploadBatchRepository getRepository();

	UploadBatch getNewWithDefaults();


	UploadBatchDto entity2DTO(UploadBatch entity);

	Collection<UploadBatchDto> entities2DTOs(Collection<UploadBatch> entities);

	UploadBatch dto2Entity(UploadBatchDto dto);

    Collection<UploadBatch> dtos2Entities(Collection<UploadBatchDto> dtos);
} 