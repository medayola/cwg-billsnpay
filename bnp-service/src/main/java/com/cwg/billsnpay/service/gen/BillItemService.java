package com.cwg.billsnpay.service.gen;

import com.cwg.billsnpay.domain.BillItem;
import com.cwg.billsnpay.dto.domain.BillItemDto;
import com.cwg.billsnpay.repository.BillItemRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;

/**
 * @author : Clement Nosariemen Ojo
 * @email *: clement.ojo@live.com, clement.ojo@cwlgroup.com
 * @date **: November 26, 2016  09:53 AM
 * -------------------------------------------------------------
 */
@Transactional
public interface BillItemService extends AbstractService<BillItem, String> {

	
	BillItemRepository getRepository();

	BillItem getNewWithDefaults();


	BillItemDto entity2DTO(BillItem entity);

	Collection<BillItemDto> entities2DTOs(Collection<BillItem> entities);

	BillItem dto2Entity(BillItemDto dto);

    Collection<BillItem> dtos2Entities(Collection<BillItemDto> dtos);
} 