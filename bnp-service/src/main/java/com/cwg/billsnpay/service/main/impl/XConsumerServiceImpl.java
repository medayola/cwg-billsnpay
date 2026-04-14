package com.cwg.billsnpay.service.main.impl;

import com.cwg.billsnpay.domain.*;
import com.cwg.billsnpay.domain.xtras.AppConstant;
import com.cwg.billsnpay.dto.service.BillerConsumerUserAccountDto;
import com.cwg.billsnpay.security.domain.XCurrentAppUserDto;
import com.cwg.billsnpay.service.gen.*;
import com.cwg.billsnpay.service.main.XConsumerService;
import com.cwg.billsnpay.service.main.XUserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.inject.Inject;
import java.util.List;
import java.util.Optional;

/**
 * @Author Josiah Adetayo
 * @Email j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * @Created November 11/18/2016 1:08 AM
 */
@Service
@Transactional
public class XConsumerServiceImpl implements XConsumerService {

	private static Logger LOGGER = LoggerFactory.getLogger(XConsumerServiceImpl.class);


	@Inject
	private PasswordEncoder passwordEncoder;
	// User and User Details Services
	@Inject
	private AppUserService appUserService;
	@Inject
	private AppUserDetailService appUserDetailService;
	@Inject
	private AlertNotificationService alertNotificationService;
	// Group User mapping service
	@Inject
	private AppGroupUserService appGroupUserService;
	@Inject
	private AppGroupService appGroupService;
	// App File Path Service
	@Inject
	private AppFilePathService appFilePathService;
	@Inject
	private AppCountryService appCountryService;
	@Inject
	private XUserService xUserService;

	@Inject
	private AppUserAddressService appUserAddressService;


	@Override
	public Optional<AppUser> createConsumerUser(BillerConsumerUserAccountDto billerConsumerUserAccountDto,
	                                            XCurrentAppUserDto xCurrentAppUserDto) {

		//1. Create AppGroup by making the fourth call to the
		//  AppGroup Service with the Consumer Reference
		Optional<AppGroup> appGroup
				= appGroupService.findByID(AppConstant.GroupConstant.CONSUMER);

		//2. Call the createAppUser() on the xUserService and obtain the AppUser object

		Optional<AppUser> user = xUserService.createAppUser(billerConsumerUserAccountDto.getEmail(),
				billerConsumerUserAccountDto.getPassword(),
				billerConsumerUserAccountDto.getPhoneNumber(),
				billerConsumerUserAccountDto.getFirstName(),
				billerConsumerUserAccountDto.getMiddleName(),
				billerConsumerUserAccountDto.getLastName(),
				billerConsumerUserAccountDto.getFileName(),
				billerConsumerUserAccountDto.getFileType(),
				billerConsumerUserAccountDto.getAddressLine1(),
				appGroup.get(),
				xCurrentAppUserDto);

		//Give back the successfully created AppUser
		return user;
	}

	@Override
	public boolean updateConsumerUserAddress(AppUser appUser, String userAddress,
	                                            XCurrentAppUserDto xCurrentAppUserDto) {

		//1. Check if the user already has an address
		LOGGER.debug("User Email {}", appUser.getEmail());
		Optional<List<AppUserAddress>> userAddressOptionalList =
				appUserAddressService.getRepository().findByAppUser(appUser);

		if(userAddressOptionalList.isPresent()) {
			if(userAddressOptionalList.get() == null || userAddressOptionalList.get().isEmpty())
				return false;
		}

		//2. Create the new Address by calling the updateAppUserAddress
		Optional<Address> addressOptional  = xUserService.updateAppUserAddress(appUser, userAddress, xCurrentAppUserDto);

		if(addressOptional.isPresent()) {
			if(addressOptional.get() != null)
				return true;
		}

		//Give back the unsuccessfully address update
		return false;
	}



	@Override
	public Optional<AppUser> completeQuickConsumerRegistration(String userId, final String phoneNumber, String password) {

		final Optional<AppUser> appUser = appUserService.findByID(userId);

		LOGGER.debug("finished finding by consumer group");

		appUser.ifPresent(appUser1 -> {

			appUser1.setPassword(passwordEncoder.encode(password));

			try {
				appUserService.saveUpdate(appUser1,null);
			} catch (Exception e) {
				e.printStackTrace();
			}
		});
		LOGGER.debug("finished creating quick consumer");

		//delete the old alertNotification
		final Optional<AlertNotification> alertNotification = alertNotificationService.getRepository()
				.findByValueHolderAndPurpose(userId,
						AppConstant.UserAccountNotificationType.FIRST_TIME_LOGIN.name());

		LOGGER.debug("finished finding the old alertNotification");

		alertNotification.ifPresent(alertNotification1 -> {
			alertNotificationService.delete(alertNotification1);
		});
		LOGGER.debug("finished deleting the old alertNotification");

		return appUser;
	}

	@Override
	public Optional<AlertNotification> findAlertNotificationByTokenAndPurpose(String token, String purpose) {
		LOGGER.debug("TokenAndPurpose(token {}, purpose {})",token,purpose);
		final Optional<AlertNotification> tokenAndPurpose
				= alertNotificationService.getRepository().findByTokenAndPurpose(token, purpose);
		LOGGER.debug("tokenAndPurpose {}", tokenAndPurpose);
		return tokenAndPurpose;

	}

	@Override
	public void payABill() {

	}
}
