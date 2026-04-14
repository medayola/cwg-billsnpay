package com.cwg.billsnpay.service.gen;

import com.cwg.billsnpay.domain.OfflineServiceNotificationJob;
import com.cwg.billsnpay.dto.domain.OfflineServiceNotificationJobDto;
import com.cwg.billsnpay.repository.OfflineServiceNotificationJobRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;

/**
 * @author : Clement Nosariemen Ojo
 * @email *: clement.ojo@live.com, clement.ojo@cwlgroup.com
 * @date **: November 26, 2016  09:53 AM
 * -------------------------------------------------------------
 */
@Transactional
public interface OfflineServiceNotificationJobService extends AbstractService<OfflineServiceNotificationJob, String> {

	
	OfflineServiceNotificationJobRepository getRepository();

	OfflineServiceNotificationJob getNewWithDefaults();


	OfflineServiceNotificationJobDto entity2DTO(OfflineServiceNotificationJob entity);

	Collection<OfflineServiceNotificationJobDto> entities2DTOs(Collection<OfflineServiceNotificationJob> entities);

	OfflineServiceNotificationJob dto2Entity(OfflineServiceNotificationJobDto dto);

    Collection<OfflineServiceNotificationJob> dtos2Entities(Collection<OfflineServiceNotificationJobDto> dtos);
} 