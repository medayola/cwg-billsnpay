package com.cwg.billsnpay.service.main;

import com.cwg.billsnpay.domain.AlertNotification;
import com.cwg.billsnpay.domain.AppUser;
import com.cwg.billsnpay.dto.service.BillerConsumerUserAccountDto;
import com.cwg.billsnpay.security.domain.XCurrentAppUserDto;

import java.util.Optional;

/**
 * @author : Clement Nosariemen Ojo
 * @email :: clement.ojo@live.com, clement.ojo@cwlgroup.com
 * @date ::: November 17, 2016  4:28 PM
 * -------------------------------------------------------------
 */
public interface XConsumerService {

	/**
	 * This method creates the a user, role(s) and maps the app user
	 * to it's role and it's corresponding consumer
	 *
	 * @param billerConsumerUserAccountDto
	 * @return
	 */
	Optional<AppUser> createConsumerUser(BillerConsumerUserAccountDto billerConsumerUserAccountDto,
	                                     final XCurrentAppUserDto xCurrentAppUserDto);

	boolean updateConsumerUserAddress(final AppUser appUser, final String userAddress,
	                                     final XCurrentAppUserDto xCurrentAppUserDto);



	Optional<AppUser> completeQuickConsumerRegistration(String userId, String phoneNumber, String password);

	Optional<AlertNotification> findAlertNotificationByTokenAndPurpose(String token, String purpose);

	void payABill();
}
