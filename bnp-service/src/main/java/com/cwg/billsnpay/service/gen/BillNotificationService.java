package com.cwg.billsnpay.service.gen;

import com.cwg.billsnpay.domain.BillNotification;
import com.cwg.billsnpay.dto.domain.BillNotificationDto;
import com.cwg.billsnpay.repository.BillNotificationRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;

/**
 * @author : Clement Nosariemen Ojo
 * @email *: clement.ojo@live.com, clement.ojo@cwlgroup.com
 * @date **: November 26, 2016  09:53 AM
 * -------------------------------------------------------------
 */
@Transactional
public interface BillNotificationService extends AbstractService<BillNotification, String> {

	
	BillNotificationRepository getRepository();

	BillNotification getNewWithDefaults();


	BillNotificationDto entity2DTO(BillNotification entity);

	Collection<BillNotificationDto> entities2DTOs(Collection<BillNotification> entities);

	BillNotification dto2Entity(BillNotificationDto dto);

    Collection<BillNotification> dtos2Entities(Collection<BillNotificationDto> dtos);
} 