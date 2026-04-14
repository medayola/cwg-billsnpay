package com.cwg.billsnpay.service.gen;

import com.cwg.billsnpay.domain.BillType;
import com.cwg.billsnpay.dto.domain.BillTypeDto;
import com.cwg.billsnpay.repository.BillTypeRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;

/**
 * @author : Clement Nosariemen Ojo
 * @email *: clement.ojo@live.com, clement.ojo@cwlgroup.com
 * @date **: November 26, 2016  09:53 AM
 * -------------------------------------------------------------
 */
@Transactional
public interface BillTypeService extends AbstractService<BillType, String> {

	
	BillTypeRepository getRepository();

	BillType getNewWithDefaults();


	BillTypeDto entity2DTO(BillType entity);

	Collection<BillTypeDto> entities2DTOs(Collection<BillType> entities);

	BillType dto2Entity(BillTypeDto dto);

    Collection<BillType> dtos2Entities(Collection<BillTypeDto> dtos);
} 