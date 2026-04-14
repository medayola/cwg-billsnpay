package com.cwg.billsnpay.service.gen;

import com.cwg.billsnpay.domain.BatchUploadSchedule;
import com.cwg.billsnpay.domain.UploadBatch;
import com.cwg.billsnpay.dto.domain.BatchUploadScheduleDto;
import com.cwg.billsnpay.repository.BatchUploadScheduleRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.Optional;

/**
 * added manually
 * @author : Chukwudum Ekwueme
 * @email *: chidumekekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @date **: Jan 24, 2017 3:03:49 AM
 * -------------------------------------------------------------
 */
@Transactional
public interface BatchUploadScheduleService extends AbstractService<BatchUploadSchedule, String> {


	BatchUploadScheduleRepository getRepository();

	BatchUploadSchedule getNewWithDefaults();

	Optional<BatchUploadSchedule> getLastSuccessfulScheduledUpload(UploadBatch uploadBatch);

	BatchUploadScheduleDto entity2DTO(BatchUploadSchedule entity);

	Collection<BatchUploadScheduleDto> entities2DTOs(Collection<BatchUploadSchedule> entities);

	BatchUploadSchedule dto2Entity(BatchUploadScheduleDto dto);

    Collection<BatchUploadSchedule> dtos2Entities(Collection<BatchUploadScheduleDto> dtos);
} 