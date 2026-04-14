package com.cwg.billsnpay.service.gen;

import com.cwg.billsnpay.domain.SentNotification;
import com.cwg.billsnpay.dto.domain.SentNotificationDto;
import com.cwg.billsnpay.repository.SentNotificationRepository;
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
public interface SentNotificationService extends AbstractService<SentNotification, String> {


	SentNotificationRepository getRepository();

	SentNotification getNewWithDefaults();


	SentNotificationDto entity2DTO(SentNotification entity);

	Collection<SentNotificationDto> entities2DTOs(Collection<SentNotification> entities);

	SentNotification dto2Entity(SentNotificationDto dto);

    Collection<SentNotification> dtos2Entities(Collection<SentNotificationDto> dtos);
} 