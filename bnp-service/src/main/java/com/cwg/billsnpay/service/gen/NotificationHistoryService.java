package com.cwg.billsnpay.service.gen;

import com.cwg.billsnpay.domain.NotificationHistory;
import com.cwg.billsnpay.dto.domain.NotificationHistoryDto;
import com.cwg.billsnpay.repository.NotificationHistoryRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;

/**
 * @author : Clement Nosariemen Ojo
 * @email *: clement.ojo@live.com, clement.ojo@cwlgroup.com
 * @date **: November 26, 2016  09:53 AM
 * -------------------------------------------------------------
 */
@Transactional
public interface NotificationHistoryService extends AbstractService<NotificationHistory, String> {

	
	NotificationHistoryRepository getRepository();

	NotificationHistory getNewWithDefaults();


	NotificationHistoryDto entity2DTO(NotificationHistory entity);

	Collection<NotificationHistoryDto> entities2DTOs(Collection<NotificationHistory> entities);

	NotificationHistory dto2Entity(NotificationHistoryDto dto);

    Collection<NotificationHistory> dtos2Entities(Collection<NotificationHistoryDto> dtos);
} 