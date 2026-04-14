package com.cwg.billsnpay.service.gen;

import com.cwg.billsnpay.domain.BillCharge;
import com.cwg.billsnpay.dto.domain.BillChargeDto;
import com.cwg.billsnpay.repository.BillChargeRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;

/**
 * @author : Clement Nosariemen Ojo
 * @email *: clement.ojo@live.com, clement.ojo@cwlgroup.com
 * @date **: November 26, 2016  09:53 AM
 * -------------------------------------------------------------
 */
@Transactional
public interface BillChargeService extends AbstractService<BillCharge, String> {

	
	BillChargeRepository getRepository();

	BillCharge getNewWithDefaults();


	BillChargeDto entity2DTO(BillCharge entity);

	Collection<BillChargeDto> entities2DTOs(Collection<BillCharge> entities);

	BillCharge dto2Entity(BillChargeDto dto);

    Collection<BillCharge> dtos2Entities(Collection<BillChargeDto> dtos);
} 