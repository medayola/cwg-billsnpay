package com.cwg.billsnpay.service.gen;

import com.cwg.billsnpay.domain.Biller;
import com.cwg.billsnpay.dto.domain.BillerDto;
import com.cwg.billsnpay.repository.BillerRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;

/**
 * @author : Clement Nosariemen Ojo
 * @email *: clement.ojo@live.com, clement.ojo@cwlgroup.com
 * @date **: November 26, 2016  09:53 AM
 * -------------------------------------------------------------
 */
@Transactional
public interface BillerService extends AbstractService<Biller, String> {

	
	BillerRepository getRepository();

	Biller getNewWithDefaults();


	BillerDto entity2DTO(Biller entity);

	Collection<BillerDto> entities2DTOs(Collection<Biller> entities);

	Biller dto2Entity(BillerDto dto);

    Collection<Biller> dtos2Entities(Collection<BillerDto> dtos);
} 