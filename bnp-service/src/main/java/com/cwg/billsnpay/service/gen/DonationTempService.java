package com.cwg.billsnpay.service.gen;

import com.cwg.billsnpay.domain.DonationTemp;
import com.cwg.billsnpay.dto.domain.DonationTempDto;
import com.cwg.billsnpay.repository.DonationTempRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;

/**
 * @author : Clement Nosariemen Ojo
 * @email *: clement.ojo@live.com, clement.ojo@cwlgroup.com
 * @date **: November 26, 2016  09:53 AM
 * -------------------------------------------------------------
 */
@Transactional
public interface DonationTempService extends AbstractService<DonationTemp, String> {

	
	DonationTempRepository getRepository();

	DonationTemp getNewWithDefaults();


	DonationTempDto entity2DTO(DonationTemp entity);

	Collection<DonationTempDto> entities2DTOs(Collection<DonationTemp> entities);

	DonationTemp dto2Entity(DonationTempDto dto);

    Collection<DonationTemp> dtos2Entities(Collection<DonationTempDto> dtos);
} 