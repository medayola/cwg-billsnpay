package com.cwg.billsnpay.service.gen;

import com.cwg.billsnpay.domain.NotificationJob;
import com.cwg.billsnpay.dto.domain.NotificationJobDto;
import com.cwg.billsnpay.repository.NotificationJobRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;

/**
 * @author : Clement Nosariemen Ojo
 * @email *: clement.ojo@live.com, clement.ojo@cwlgroup.com
 * @date **: November 26, 2016  09:53 AM
 * -------------------------------------------------------------
 */
@Transactional
public interface NotificationJobService extends AbstractService<NotificationJob, String> {

	
	NotificationJobRepository getRepository();

	NotificationJob getNewWithDefaults();


	NotificationJobDto entity2DTO(NotificationJob entity);

	Collection<NotificationJobDto> entities2DTOs(Collection<NotificationJob> entities);

	NotificationJob dto2Entity(NotificationJobDto dto);

    Collection<NotificationJob> dtos2Entities(Collection<NotificationJobDto> dtos);
} 