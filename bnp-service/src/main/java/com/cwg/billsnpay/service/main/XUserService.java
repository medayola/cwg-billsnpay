package com.cwg.billsnpay.service.main;

import com.cwg.billsnpay.domain.*;
import com.cwg.billsnpay.dto.service.AppUserDtoWrapper;
import com.cwg.billsnpay.dto.service.FormattedAddress;
import com.cwg.billsnpay.dto.service.ServiceResponse;
import com.cwg.billsnpay.exception.ModelNotFoundException;
import com.cwg.billsnpay.security.domain.XCurrentAppUserDto;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

/**
 * @author : Clement Nosariemen Ojo
 * @email :: clement.ojo@live.com, clement.ojo@cwlgroup.com
 * @date ::: November 16, 2016  3:16 PM
 * -------------------------------------------------------------
 */
public interface XUserService {


	ServiceResponse sendPasswordResetCode(String email) throws ModelNotFoundException, InterruptedException;

	String generateUserUniqueCode(String userCountry2LetterCode);

	void sendNewUserActivationEmail(AppUser appUser,XCurrentAppUserDto xCurrentAppUserDto);

	AppUser findByEmailOrPhoneNumber(String lowercaseLogin, String lowercaseEmail);

	Optional<AppUser> findOneByEmail(String email);

	AppUser findByEmailOrPhoneNumber(String lowercaseLogin);

	AppUser removeGroup(String groupId, AppUser appUser, XCurrentAppUserDto xCurrentAppUserDto);

	AppUser addGroup(String groupId, AppUser appUser, XCurrentAppUserDto xCurrentAppUserDto);

	String getUserAddress(AppUser appUser);

	FormattedAddress getFormattedUserAddress(AppUser appUser);

	FormattedAddress formattAddress(Address address);

	List<AppUserDtoWrapper> findSystemAdminUsers();

	List<AppGroup> findUserAssignedGroups(String userId);

	List<AppRole> findGroupAssignedRoles(String groupId);

	List<AppUser> findUsersWithRole(String role);


	Optional<Biller> isUserABiller(String userId);


	Optional<AppUserDetail> findByUserId(String userId);


	Optional<Biller> getBillerAdminAssignedBiller(String userId);

	Collection<AppUserLoginHistory> findByAppUserIdAndLoginSuccessful(String userId);

	Optional<AppUser> createAppUser(String email, String password, String phoneNumber,
									String firstName, String middleName, String lastName,
									String fileName, String fileType, String address,
									AppGroup appGroup,
									XCurrentAppUserDto xCurrentAppUserDto);

	Optional<AppUser> createAppUser(String email, String password, String phoneNumber,
									String firstName, String middleName, String lastName,
									String fileName, String fileType,String address,
									AppGroup appGroup, AppUserType appUserType,
									XCurrentAppUserDto xCurrentAppUserDto);


	Optional<AppUser>
	updateUserProfile(String id, String email, String password, String phoneNumber,
									String firstName, String middleName, String lastName,
									String fileName, String fileType,String address,
									XCurrentAppUserDto xCurrentAppUserDto);



	Optional<Address> updateAppUserAddress(AppUser appUser,String address,
									XCurrentAppUserDto xCurrentAppUserDto);




	Optional<AppUser> createQuickUser(String email, String password, String phoneNumber, AppGroup appGroup);

	XCurrentAppUserDto getSystemAsCurrentLoggedInUser();
}
