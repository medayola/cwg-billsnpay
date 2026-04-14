package com.cwg.billsnpay.repository;

import com.cwg.billsnpay.domain.NotificationType;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * @author : Clement Nosariemen Ojo
 * @email *: clement.ojo@live.com, clement.ojo@cwlgroup.com
 * @date **: November 16, 2016  08:53 PM
 * -------------------------------------------------------------
 */
public interface NotificationTypeRepository extends JpaRepository<NotificationType, String> {
}