package com.cwg.billsnpay.repository;

import com.cwg.billsnpay.domain.AlertNotification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

/**
 * @author : Clement Nosariemen Ojo
 * @email *: clement.ojo@live.com, clement.ojo@cwlgroup.com
 * @date **: November 16, 2016  08:53 PM
 * -------------------------------------------------------------
 */
public interface AlertNotificationRepository extends JpaRepository<AlertNotification, String> {

	@Query("select p from AlertNotification p where p.token = ?1 and p.purpose = ?2")
	Optional<AlertNotification> findByTokenAndPurpose(String token, String purpose);

	@Query("select p from AlertNotification p where p.valueHolder = ?1 and p.purpose = ?2")
	Optional<AlertNotification> findByValueHolderAndPurpose(String valueHolder, String purpose);

	@Query("select p from AlertNotification p where p.purpose = ?1")
	Optional<List<AlertNotification>> findByPurpose(String purpose);


}