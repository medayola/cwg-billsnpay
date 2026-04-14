package com.cwg.billsnpay.service.main;

import com.cwg.billsnpay.domain.OfflineServiceNotificationJob;
import com.cwg.billsnpay.domain.Service;

import java.util.Optional;

/**
 * @author : Chukwudum Ekwueme
 * @email *: chidumekekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @date **: 11/17/17 11:09 AM
 * -------------------------------------------------------------
 */

public interface XOfflineServiceNotificationJobService {

    Optional<OfflineServiceNotificationJob> createOfflineServiceNotificationJob(Service service);
}
