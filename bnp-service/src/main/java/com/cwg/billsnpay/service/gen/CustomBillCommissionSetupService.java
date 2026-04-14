package com.cwg.billsnpay.service.gen;

import com.cwg.billsnpay.domain.CustomBillCommissionSetup;
import com.cwg.billsnpay.dto.domain.CustomBillCommissionSetupDto;
import com.cwg.billsnpay.repository.CustomBillCommissionSetupRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;

/**
 * @author : Clement Nosariemen Ojo
 * @email *: clement.ojo@live.com, clement.ojo@cwlgroup.com
 * @date **: November 26, 2016  09:53 AM
 * -------------------------------------------------------------
 */
@Transactional
public interface CustomBillCommissionSetupService extends AbstractService<CustomBillCommissionSetup, String> {

	
	CustomBillCommissionSetupRepository getRepository();

	CustomBillCommissionSetup getNewWithDefaults();


	CustomBillCommissionSetupDto entity2DTO(CustomBillCommissionSetup entity);

	Collection<CustomBillCommissionSetupDto> entities2DTOs(Collection<CustomBillCommissionSetup> entities);

	CustomBillCommissionSetup dto2Entity(CustomBillCommissionSetupDto dto);

    Collection<CustomBillCommissionSetup> dtos2Entities(Collection<CustomBillCommissionSetupDto> dtos);
} 