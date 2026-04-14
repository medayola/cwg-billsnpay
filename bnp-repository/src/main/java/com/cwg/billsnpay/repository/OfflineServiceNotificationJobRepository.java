package com.cwg.billsnpay.repository;

import com.cwg.billsnpay.domain.OfflineServiceNotificationJob;
import com.cwg.billsnpay.domain.Service;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 *	OfflineServiceNotificationJobRepository by JCodeGenTool v1.2
 * @Author: Chidum Ekwueme
 * @Email: chidumekwueme@gmail.com
 */

public interface OfflineServiceNotificationJobRepository extends JpaRepository<OfflineServiceNotificationJob, String> {


    Optional<OfflineServiceNotificationJob> findByService(Service service);

}