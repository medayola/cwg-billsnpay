package com.cwg.billsnpay.service.gen;

import com.cwg.billsnpay.domain.BillTransaction;
import com.cwg.billsnpay.dto.domain.BillTransactionDto;
import com.cwg.billsnpay.repository.BillTransactionRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;

/**
 * @author : Clement Nosariemen Ojo
 * @email *: clement.ojo@live.com, clement.ojo@cwlgroup.com
 * @date **: November 26, 2016  09:53 AM
 * -------------------------------------------------------------
 */
@Transactional
public interface BillTransactionService extends AbstractService<BillTransaction, String> {

	
	BillTransactionRepository getRepository();

	BillTransaction getNewWithDefaults();


	BillTransactionDto entity2DTO(BillTransaction entity);

	Collection<BillTransactionDto> entities2DTOs(Collection<BillTransaction> entities);

	BillTransaction dto2Entity(BillTransactionDto dto);

    Collection<BillTransaction> dtos2Entities(Collection<BillTransactionDto> dtos);
} 