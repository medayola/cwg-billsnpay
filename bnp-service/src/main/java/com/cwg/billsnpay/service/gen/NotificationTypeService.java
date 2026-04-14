package com.cwg.billsnpay.service.gen;

import com.cwg.billsnpay.domain.NotificationType;
import com.cwg.billsnpay.dto.domain.NotificationTypeDto;
import com.cwg.billsnpay.repository.NotificationTypeRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;

/**
 * @author : Clement Nosariemen Ojo
 * @email *: clement.ojo@live.com, clement.ojo@cwlgroup.com
 * @date **: November 26, 2016  09:53 AM
 * -------------------------------------------------------------
 */
@Transactional
public interface NotificationTypeService extends AbstractService<NotificationType, String> {

	
	NotificationTypeRepository getRepository();

	NotificationType getNewWithDefaults();


	NotificationTypeDto entity2DTO(NotificationType entity);

	Collection<NotificationTypeDto> entities2DTOs(Collection<NotificationType> entities);

	NotificationType dto2Entity(NotificationTypeDto dto);

    Collection<NotificationType> dtos2Entities(Collection<NotificationTypeDto> dtos);
} 