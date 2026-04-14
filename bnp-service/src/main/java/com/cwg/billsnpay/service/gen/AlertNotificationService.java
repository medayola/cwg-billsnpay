package com.cwg.billsnpay.service.gen;

import com.cwg.billsnpay.domain.AlertNotification;
import com.cwg.billsnpay.dto.domain.AlertNotificationDto;
import com.cwg.billsnpay.repository.AlertNotificationRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;

/**
 * @author : Clement Nosariemen Ojo
 * @email *: clement.ojo@live.com, clement.ojo@cwlgroup.com
 * @date **: November 26, 2016  09:53 AM
 * -------------------------------------------------------------
 */
@Transactional
public interface AlertNotificationService extends AbstractService<AlertNotification, String> {

	
	AlertNotificationRepository getRepository();

	AlertNotification getNewWithDefaults();


	AlertNotificationDto entity2DTO(AlertNotification entity);

	Collection<AlertNotificationDto> entities2DTOs(Collection<AlertNotification> entities);

	AlertNotification dto2Entity(AlertNotificationDto dto);

    Collection<AlertNotification> dtos2Entities(Collection<AlertNotificationDto> dtos);
} 