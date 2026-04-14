package com.cwg.billsnpay.service.gen;

import com.cwg.billsnpay.domain.BillLineItemChangeHistory;
import com.cwg.billsnpay.dto.domain.BillLineItemChangeHistoryDto;
import com.cwg.billsnpay.repository.BillLineItemChangeHistoryRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;

/**
 * @author : Clement Nosariemen Ojo
 * @email *: clement.ojo@live.com, clement.ojo@cwlgroup.com
 * @date **: November 26, 2016  09:53 AM
 * -------------------------------------------------------------
 */
@Transactional
public interface BillLineItemChangeHistoryService extends AbstractService<BillLineItemChangeHistory, String> {

	
	BillLineItemChangeHistoryRepository getRepository();

	BillLineItemChangeHistory getNewWithDefaults();


	BillLineItemChangeHistoryDto entity2DTO(BillLineItemChangeHistory entity);

	Collection<BillLineItemChangeHistoryDto> entities2DTOs(Collection<BillLineItemChangeHistory> entities);

	BillLineItemChangeHistory dto2Entity(BillLineItemChangeHistoryDto dto);

    Collection<BillLineItemChangeHistory> dtos2Entities(Collection<BillLineItemChangeHistoryDto> dtos);
} 