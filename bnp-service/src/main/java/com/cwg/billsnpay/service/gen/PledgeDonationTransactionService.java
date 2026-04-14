package com.cwg.billsnpay.service.gen;

import com.cwg.billsnpay.domain.PledgeDonationTransaction;
import com.cwg.billsnpay.dto.domain.PledgeDonationTransactionDto;
import com.cwg.billsnpay.repository.PledgeDonationTransactionRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;

/**
 * added manually
 * @author : Chukwudum Ekwueme
 * @email *: chidumekekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @date **: Jan 24, 2017 3:03:49 AM
 * -------------------------------------------------------------
 */
@Transactional
public interface PledgeDonationTransactionService extends AbstractService<PledgeDonationTransaction, String> {


	PledgeDonationTransactionRepository getRepository();

	PledgeDonationTransaction getNewWithDefaults();


	PledgeDonationTransactionDto entity2DTO(PledgeDonationTransaction entity);

	Collection<PledgeDonationTransactionDto> entities2DTOs(Collection<PledgeDonationTransaction> entities);

	PledgeDonationTransaction dto2Entity(PledgeDonationTransactionDto dto);

    Collection<PledgeDonationTransaction> dtos2Entities(Collection<PledgeDonationTransactionDto> dtos);
} 