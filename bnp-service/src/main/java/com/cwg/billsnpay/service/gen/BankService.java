package com.cwg.billsnpay.service.gen;

import com.cwg.billsnpay.domain.Bank;
import com.cwg.billsnpay.dto.domain.BankDto;
import com.cwg.billsnpay.repository.BankRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;

/**
 * @author : Clement Nosariemen Ojo
 * @email *: clement.ojo@live.com, clement.ojo@cwlgroup.com
 * @date **: November 26, 2016  09:53 AM
 * -------------------------------------------------------------
 */
@Transactional
public interface BankService extends AbstractService<Bank, String> {

	
	BankRepository getRepository();

	Bank getNewWithDefaults();


	BankDto entity2DTO(Bank entity);

	Collection<BankDto> entities2DTOs(Collection<Bank> entities);

	Bank dto2Entity(BankDto dto);

    Collection<Bank> dtos2Entities(Collection<BankDto> dtos);
} 