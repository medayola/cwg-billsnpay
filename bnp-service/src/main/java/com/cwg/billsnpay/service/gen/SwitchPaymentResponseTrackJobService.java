package com.cwg.billsnpay.service.gen;

import com.cwg.billsnpay.domain.SwitchPaymentResponseTrackJob;
import com.cwg.billsnpay.dto.domain.SwitchPaymentResponseTrackJobDto;
import com.cwg.billsnpay.repository.SwitchPaymentResponseTrackJobRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;

/**
 * @author : Clement Nosariemen Ojo
 * @email *: clement.ojo@live.com, clement.ojo@cwlgroup.com
 * @date **: November 26, 2016  09:53 AM
 * -------------------------------------------------------------
 */
@Transactional
public interface SwitchPaymentResponseTrackJobService extends AbstractService<SwitchPaymentResponseTrackJob, String> {

	SwitchPaymentResponseTrackJobRepository getRepository();

	SwitchPaymentResponseTrackJob getNewWithDefaults();

	SwitchPaymentResponseTrackJobDto entity2DTO(SwitchPaymentResponseTrackJob entity);

	Collection<SwitchPaymentResponseTrackJobDto> entities2DTOs(Collection<SwitchPaymentResponseTrackJob> entities);

	SwitchPaymentResponseTrackJob dto2Entity(SwitchPaymentResponseTrackJobDto dto);

    Collection<SwitchPaymentResponseTrackJob> dtos2Entities(Collection<SwitchPaymentResponseTrackJobDto> dtos);
} 