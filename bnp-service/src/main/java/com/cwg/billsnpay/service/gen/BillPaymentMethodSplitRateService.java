package com.cwg.billsnpay.service.gen;

import com.cwg.billsnpay.domain.BillPaymentMethodSplitRate;
import com.cwg.billsnpay.dto.domain.BillPaymentMethodSplitRateDto;
import com.cwg.billsnpay.repository.BillPaymentMethodSplitRateRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;

/**
 * @author : Clement Nosariemen Ojo
 * @email *: clement.ojo@live.com, clement.ojo@cwlgroup.com
 * @date **: November 26, 2016  09:53 AM
 * -------------------------------------------------------------
 */
@Transactional
public interface BillPaymentMethodSplitRateService extends AbstractService<BillPaymentMethodSplitRate, String> {

	
	BillPaymentMethodSplitRateRepository getRepository();

	BillPaymentMethodSplitRate getNewWithDefaults();


	BillPaymentMethodSplitRateDto entity2DTO(BillPaymentMethodSplitRate entity);

	Collection<BillPaymentMethodSplitRateDto> entities2DTOs(Collection<BillPaymentMethodSplitRate> entities);

	BillPaymentMethodSplitRate dto2Entity(BillPaymentMethodSplitRateDto dto);

    Collection<BillPaymentMethodSplitRate> dtos2Entities(Collection<BillPaymentMethodSplitRateDto> dtos);
} 