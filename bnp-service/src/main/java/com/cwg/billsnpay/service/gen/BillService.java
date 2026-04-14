package com.cwg.billsnpay.service.gen;

import com.cwg.billsnpay.domain.Bill;
import com.cwg.billsnpay.dto.domain.BillDto;
import com.cwg.billsnpay.repository.BillRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;

/**
 * @author : Clement Nosariemen Ojo
 * @email *: clement.ojo@live.com, clement.ojo@cwlgroup.com
 * @date **: November 26, 2016  09:53 AM
 * -------------------------------------------------------------
 */
@Transactional
public interface BillService extends AbstractService<Bill, String> {

	
	BillRepository getRepository();

	Bill getNewWithDefaults();


	BillDto entity2DTO(Bill entity);

	Collection<BillDto> entities2DTOs(Collection<Bill> entities);

	Bill dto2Entity(BillDto dto);

    Collection<Bill> dtos2Entities(Collection<BillDto> dtos);
} 