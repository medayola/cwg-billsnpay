package com.cwg.billsnpay.service.gen;

import com.cwg.billsnpay.domain.UploadBatchHistory;
import com.cwg.billsnpay.dto.domain.UploadBatchHistoryDto;
import com.cwg.billsnpay.repository.UploadBatchHistoryRepository;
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
public interface UploadBatchHistoryService extends AbstractService<UploadBatchHistory, String> {


	UploadBatchHistoryRepository getRepository();

	UploadBatchHistory getNewWithDefaults();


	UploadBatchHistoryDto entity2DTO(UploadBatchHistory entity);

	Collection<UploadBatchHistoryDto> entities2DTOs(Collection<UploadBatchHistory> entities);

	UploadBatchHistory dto2Entity(UploadBatchHistoryDto dto);

    Collection<UploadBatchHistory> dtos2Entities(Collection<UploadBatchHistoryDto> dtos);
} 