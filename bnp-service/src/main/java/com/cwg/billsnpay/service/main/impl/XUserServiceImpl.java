package com.cwg.billsnpay.service.main.impl;

import com.cwg.billsnpay.domain.*;
import com.cwg.billsnpay.domain.xtras.AppConstant;
import com.cwg.billsnpay.domain.xtras.ID;
import com.cwg.billsnpay.dto.service.*;
import com.cwg.billsnpay.exception.ModelNotFoundException;
import com.cwg.billsnpay.security.domain.XCurrentAppUserDto;
import com.cwg.billsnpay.service.gen.*;
import com.cwg.billsnpay.service.main.XNotificationService;
import com.cwg.billsnpay.service.main.XUserService;
import com.cwg.billsnpay.util.ServiceUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import javax.inject.Inject;
import java.util.*;

import static com.cwg.billsnpay.domain.xtras.AppConstant.APP_USER.SYSTEM_USER_PASSWORD;
import static com.cwg.billsnpay.domain.xtras.AppConstant.NotificationTemplateType.PASSWORD_RESET;

/**
 * @author : Clement Nosariemen Ojo
 * @email :: clement.ojo@live.com, clement.ojo@cwlgroup.com
 * @date ::: November 16, 2016  3:21 PM
 * -------------------------------------------------------------
 */
@Service
@Transactional
public class XUserServiceImpl implements XUserService {

	private static Logger LOGGER = LoggerFactory.getLogger(XUserServiceImpl.class);

	//@formatter:off
	@Inject private AppUserDetailService appUserDetailService;
	@Inject private AppGroupService appGroupService;
	@Inject private AppGroupUserService appUserGroupService;
	@Inject private AppGroupRoleService roleGroupService;
	@Inject private AppUserLoginHistoryService appUserLoginHistoryService;
	@Inject private PasswordEncoder passwordEncoder;
	@Inject private AppUserService appUserService;
	@Inject private AppFilePathService appFilePathService;
	@Inject private AddressService addressService;
	@Inject private AppUserAddressService appUserAddressService;
	@Inject private AddressTypeService addressTypeService;
	@Inject private AppCountryService appCountryService;
	@Inject private XNotificationService xNotificationService;
	@Inject private ServiceUtil serviceUtil;
	@Inject private AlertNotificationService alertNotificationService;
	@Inject private BillerService billerService;
	@Inject private BillerAdminService billerAdminService;
	//@formatter:on


	@Override
	public FormattedAddress formattAddress(Address address) {


		String addressLine1 = "";
		String addressLine2 = "";
		String addressLine3 = "";

		if(address == null){

			return FormattedAddress.builder().addressLine1(addressLine1)
					.addressLine2(addressLine2).addressLine3(addressLine3).build();
		}

		addressLine1 = address.getAddress1();
		addressLine2 =  new StringBuffer("")
				.append((address.getStreet() != null) ?  address.getStreet() : "")
				.append(" ")
				.append((address.getCity() != null) ? address.getCity() : "")
				.toString();

		addressLine3 = (address.getAppLga() != null) ?
				(address.getAppLga().getAppStateProvince() != null) ?
						address.getAppLga().getAppStateProvince().getName():""
				: "";

		if(addressLine3 != ""){

			addressLine3  = addressLine3 + ", "+ ((address.getAppLga().getAppStateProvince().getAppCountry() != null)? address.getAppLga().getAppStateProvince().getAppCountry().getName() : "");
		}

		return FormattedAddress.builder().addressLine1(addressLine1)
				.addressLine2(addressLine2).addressLine3(addressLine3).build();
	}

	@Override
	public FormattedAddress getFormattedUserAddress(AppUser appUser) {
		String addressLine1 = "";
		String addressLine2 = "";
		String addressLine3 = "";

		if(appUser != null) {

			// Fetch the Consumer Address via the UserAddress(es) association
			Optional<List<AppUserAddress>> appUserAddressOptional = appUserAddressService
					.getRepository()
					.findByAppUser(appUser);

			if(appUserAddressOptional.isPresent()) {

				LOGGER.debug("appUserAddressOptional.isPresent()");

				List<AppUserAddress> appUserAddressList = appUserAddressOptional.get();
				LOGGER.info("********* Found User Address ********");

				if(appUserAddressList.size() < 1){

					LOGGER.error("user {} does not have an address returning an empty string", appUser.getEmail());

					return FormattedAddress.builder().addressLine1("").addressLine2("")
							.addressLine3("").build();
				}

				LOGGER.debug("total number of addresses found for the user is {} ",
						appUserAddressList.size());


				return  formattAddress(appUserAddressList.get(0).getAddress());

			}


		}

		return FormattedAddress.builder().addressLine1(addressLine1)
				.addressLine2(addressLine2).addressLine3(addressLine3).build();

	}

	@Override
	public String getUserAddress(AppUser appUser) {
		return getFormattedUserAddress(appUser).toString();
	}

	@Override
	@Async
	public void sendNewUserActivationEmail(AppUser appUser,XCurrentAppUserDto xCurrentAppUserDto){

		LOGGER.debug("about sending notification to new user about creation, and activation");

		String token = ID.generateUUIDString();
		//create a new user login notification

		LOGGER.debug("finished gen token");
		//save the alert notification for new login users
		alertNotificationService.saveNew(AlertNotification.builder()
				.token(token)
				.checksum("checksum")
				.purpose(AppConstant.UserAccountNotificationType.FIRST_TIME_LOGIN.name())
				.valueHolder(appUser.getId())
				.status(AppConstant.NEW_ENTITY)
				.build(), xCurrentAppUserDto);


		Map<String, String> optionalData = new HashMap<>();

		LOGGER.debug("finished saving alert");
		// Populate the map with the token, and bill transaction
		optionalData.put(XNotificationServiceImpl.OPTIONAL_DATA_KEY_TOKEN, token);

		// Send User Creation Notification
		xNotificationService.sendNotification(
				AppConstant.NotificationType.SYSTEM_NEW_CONSUMER,
				appUser.getId(),
				optionalData);

		LOGGER.debug("finished sending the notification");
	}


	@Override
	public AppUser removeGroup(String groupId, AppUser appUser, XCurrentAppUserDto xCurrentAppUserDto) {


		List<AppGroupUser> foundApUserGroups = appUserGroupService.getRepository().findAppGroupUserByAppGroupUser(appUser.getId(), groupId);
		LOGGER.debug("for each record found delete");

		if(foundApUserGroups.size() > 0){

			LOGGER.debug("deleting all the appUserGroups for the group id {} ", groupId);
			appUserGroupService.delete(foundApUserGroups);

		}
		return appUser;
	}

	@Override
	public AppUser addGroup(String groupId, AppUser appUser, XCurrentAppUserDto xCurrentAppUserDto) {

		List<AppGroupUser> foundApUserGroups = appUserGroupService.getRepository().findAppGroupUserByAppGroupUser(appUser.getId(), groupId);


		if(foundApUserGroups.size() < 1){

			Optional<AppGroup> appGroup = appGroupService.findByID(groupId);
			if(appGroup.isPresent()){

				LOGGER.debug("adding user to group");
				appUserGroupService.saveNew(AppGroupUser.builder()
								.appGroup(appGroup.get())
								.appUser(appUser)
								.status(AppConstant.NEW_ENTITY)
								.build(),
						xCurrentAppUserDto);
			}

		}
		return appUser;
	}

	@Override
	public ServiceResponse sendPasswordResetCode(String email) throws ModelNotFoundException, InterruptedException {

		LOGGER.debug("ServiceResponse sendPasswordResetCode(String email) {} ", email);
		ServiceResponse response = serviceUtil.arrangeInitialResponse();

		/**
		 * arggggghhhhh - java8 - i really need a checked exception
		 */
		/*AppUser appUser = findOneByEmail(email)
				.orElseThrow(
						() -> new ModelNotFoundException("No user was found with email '" + email + "'")
				);*/

		Optional<AppUser> appUserOptional = findOneByEmail(email);
		if (!appUserOptional.isPresent()) {
			throw new ModelNotFoundException("No user was found with email '" + email + "'");
		}

		AppUser appUser = appUserOptional.get();


		LOGGER.debug("an appUser was found");

		final String[] pinCode = new String[1];

		Optional<AlertNotification> notification = alertNotificationService.getRepository()
				.findByValueHolderAndPurpose(appUser.getId(), PASSWORD_RESET.name());

		notification.map(alertNotification -> {

			LOGGER.debug("an old alertNotification was found");
			pinCode[0] = alertNotification.getToken();
			return pinCode[0];

		}).orElseGet(() -> {

			LOGGER.debug("no old alertNotification was found");

			pinCode[0] = generateUserVerificationCode();
			AlertNotification build = AlertNotification.builder()
					.purpose(PASSWORD_RESET.name())
					.token(pinCode[0])
					.valueHolder(appUser.getId())
					.status(AppConstant.NEW_ENTITY)
					.checksum("")
					.build();

			alertNotificationService.saveNew(build, null);
			return pinCode[0];

		});


		//before u save check if an old one exists


		//appUser.setPassword(passwordEncoder.encode(pinCode));

		//appUserService.saveNew(appUser, null);


		AppUserDetail aud = appUser.getAppUserDetail();


		Map map = new HashMap();

		LOGGER.debug("an appUserDetail was found");
		map.put("passwordResetCode", pinCode[0]);
		map.put("requesterFirstName", aud.getFirstName());
		map.put("requesterLastName", aud.getFirstName());
		LOGGER.debug("requesterEncUserId - {}", aud.getIde());
		map.put("requesterEncUserId", aud.getIde());


		XGenericMailDto xGenericMailDto =
				XGenericMailDto.builder()
						.emailBody("this is a dummy")
						.emailRecipients(Arrays.asList(appUser.getEmail()))
						.emailSubject("BillsnPay - Password Reset")
						.messageId(ID.generateUUIDString())
						.notificationTemplateType(PASSWORD_RESET)
						.extraObject(map)
						.build();

		try {
			LOGGER.debug("about sending mail");
			xNotificationService.sendMail(xGenericMailDto);
			LOGGER.debug("finished sending mail");
			response = serviceUtil.arrangeSuccessResponse(response);
		} catch (InterruptedException e) {
			e.printStackTrace();
			LOGGER.error("InterruptedException {}", e);
			response.setRequestSuccessful(false);
			response.setServiceErrors(new ServiceErrors());
		}
		response.setResponseData("Email Sent");
		response = serviceUtil.prepareFinalResponse(response,
				serviceUtil.getServiceErrorsList(), serviceUtil.getServiceWarningsList());

		return response;

	}

	@Override
	public List<AppUser> findUsersWithRole(String role) {

		LOGGER.debug("about to find all users with role {} ",role);
		List<AppUser> appUsers
				= appUserService.getRepository().findUsersByRole(role);

		return appUsers;
	}

	public String generateUserVerificationCode() {
		LOGGER.debug("generateUserVerificationCode");
		long userVerificationCodeInt
				= ID.generateLong();//ensure unique
		String userVerificationCodeStr = String.valueOf(userVerificationCodeInt);

		if (userVerificationCodeStr == null) {
			return generateUserVerificationCode();
		}
		if (userVerificationCodeStr.length() > 5) {
			userVerificationCodeStr = userVerificationCodeStr.substring(0, 5);
		}
		LOGGER.debug("userVerificationCodeStr {}", userVerificationCodeStr);
		return userVerificationCodeStr;
	}

	@Override
	public String generateUserUniqueCode(String userCountry2LetterCode) {

		String userUniqueCode
				= userCountry2LetterCode + ID.generateRandomCharacters(5);//ensure unique

		Optional<AppUser> appUser = appUserService.getRepository().findOneByUniqueCode(userUniqueCode);

		if (appUser.isPresent()) {
			return generateUserUniqueCode(userCountry2LetterCode);
		} else {
			return userUniqueCode;
		}
	}

	@Override
	public Optional<AppUser> findOneByEmail(String email) {
		return appUserService.getRepository().findOneByEmail(email);
	}

	@Override
	public AppUser findByEmailOrPhoneNumber(String lowercaseLogin) {
		return appUserService.getRepository().findByEmailOrPhoneNumber(lowercaseLogin.toLowerCase());
	}

	@Override
	public AppUser findByEmailOrPhoneNumber(String lowercaseLogin, String lowercaseEmail) {

		if(StringUtils.isEmpty(lowercaseEmail)){
			lowercaseEmail = "";
		}

		List<AppUser> appUsers = appUserService.getRepository()
				.findUsersByEmailOrPhoneNumber(lowercaseLogin.toLowerCase(),
				lowercaseEmail.toLowerCase());



		if(appUsers.size() < 1){
			LOGGER.debug("no user found with email {} and phone number {} ", lowercaseEmail, lowercaseLogin);
			return null;
		}else if(appUsers.size() == 1){

			LOGGER.debug("only one user found, returning that user");
			return  appUsers.get(0);

		}else{

			AppUser assumedUser = null;

			for(AppUser appUser : appUsers){

				if(lowercaseEmail.equals(appUser.getEmail())){

					LOGGER.debug("will use this as the user ");
					assumedUser = appUser;
				}
			}
			if(assumedUser == null){

				return appUsers.get(0);
			}

			LOGGER.debug("returning the assumed user to  caller");
			return  assumedUser;
		}
	}

	@Override
	public List<AppUserDtoWrapper> findSystemAdminUsers() {

		List<AppUser> users = appUserService.getRepository()
				.findUserByUserType(AppConstant.AppUserType.SYSTEM_ADMIN);

		List<AppUserDtoWrapper> appUserDtoWrappers = new ArrayList<>();

		for(AppUser appUser : users){

			AppUserDtoWrapper appUserDtoWrapper =
					AppUserDtoWrapper.builder()
							.appUser(appUser)
							.group(findUserAssignedGroups(appUser.getId()).get(0).getName())
							.build();

			appUserDtoWrappers.add(appUserDtoWrapper);

		}

		return appUserDtoWrappers;
	}

	@Override
	public List<AppGroup> findUserAssignedGroups(String userId) {
		return appUserGroupService.getRepository().findUserAssignedGroups(userId);
	}


	@Override
	public Optional<Biller> getBillerAdminAssignedBiller(String userId) {

		LOGGER.debug("about to find biller assigned to userid {} ", userId);

		LOGGER.debug("check to see if the user is a root admin");
		Optional<Biller> foundRootBillerAdmin =
				billerService.getRepository().findBillerByUserId(userId);

		LOGGER.debug("after finding if user is a root admin");

		if(foundRootBillerAdmin.isPresent()) {
			LOGGER.debug("user is a root admin");
			return foundRootBillerAdmin;
		}else {

			LOGGER.debug("user is not a root admin");
		}

		LOGGER.debug("check if user is among the created billerAdmins");

		List<BillerAdmin> foundBillerAdminRecords  =
		billerAdminService.getRepository().findBillerAdminByUserId(userId);

		if(foundBillerAdminRecords.size() > 0){
			//technically there shouldn't be more than one record in this table
			LOGGER.debug("returning the biller record");
			return Optional.of(foundBillerAdminRecords.get(0).getBiller());
		}

		return Optional.empty();
	}

	@Override
	public Optional<Biller> isUserABiller(String userId) {

		//get user group
		LOGGER.debug("finding use detail of user {} ", userId);
		Optional<AppUserDetail> appUserDetailOptional =
				findByUserId(userId);

		if (appUserDetailOptional.isPresent()) {

			//find all user roles
			List<AppGroup> userGroups = this.findUserAssignedGroups(userId);
			boolean isRoleBillerFound = false;
			for (AppGroup appGroup : userGroups) {

				LOGGER.debug("finding all roles attached to a group {} ", appGroup.getId());

				List<AppRole> roles =
						findGroupAssignedRoles(appGroup.getId());

				LOGGER.debug("looping through all roles to find the role for biller");

				for (AppRole role : roles) {

					if (role.getName().equals(AppConstant.RoleConstant.ROLE_BILLER)) {

						LOGGER.debug("user is a biller find the record that makes user a biller");

						return getBillerAdminAssignedBiller(userId);
					}

				}
			}

		} else return Optional.empty();

		return Optional.empty();
	}

	@Override
	public Optional<AppUserDetail> findByUserId(String userId) {
		return appUserDetailService.getRepository().findByUserId(userId);
	}

	@Override
	public List<AppRole> findGroupAssignedRoles(String groupId) {
		return roleGroupService.getRepository().findGroupAssignedRoles(groupId);
	}

	@Override
	public Collection<AppUserLoginHistory> findByAppUserIdAndLoginSuccessful(String userId) {
		return appUserLoginHistoryService.getRepository().findByAppUserIdAndLoginSuccessful(userId);
	}

	/**
	 * over loaded method to account for appuser type that was forgotten
	 * @param email
	 * @param password
	 * @param phoneNumber
	 * @param firstName
	 * @param middleName
	 * @param lastName
	 * @param fileName
	 * @param fileType
	 * @param appGroup
	 * @param appUserType
     * @param xCurrentAppUserDto
     * @return
     */
	@Override
	public Optional<AppUser> createAppUser(String email, String password, String phoneNumber,
										   String firstName, String middleName, String lastName,
										   String fileName, String fileType, String address,
										   AppGroup appGroup,
										   AppUserType appUserType, XCurrentAppUserDto xCurrentAppUserDto) {
		LOGGER.debug("-------- email {}, phoneNumber{}", email, phoneNumber);

		// Retrieve the country of residence
		// The ID - 575ecf9fd8f29 - Represent Nigeria. Please remember to change this
		Optional<AppCountry> appCountry = appCountryService.findByID(AppConstant.CountryConstant.NIGERIA); //

		// 1. Build and Create the App User
		AppUser appUser = AppUser.builder()
				.email(email)
				.password(passwordEncoder.encode(password))
				.uniqueUserCode(generateUserUniqueCode(appCountry.get().getTwoLetterCode()))
				.status(AppConstant.NEW_ENTITY)
				.build();
		// Make first call to save the app user
		AppUser user = appUserService.saveNew(appUser, xCurrentAppUserDto);

		//2. Build and Create the App File Path
		AppFilePath appFilePath = AppFilePath.builder()
				.fileName((fileName == null || fileName.isEmpty()) ? "cwg" : fileName)
				.fileType((fileType == null || fileType.isEmpty()) ? "jpg" : fileType)
				.verified(false)
				.status(AppConstant.NEW_ENTITY)
				.build();
		// Make the second call to save the AppFilePath
		AppFilePath afp = appFilePathService.saveNew(appFilePath, xCurrentAppUserDto);

		//3. Build and Create the App User Details
		AppUserDetail appUserDetail = AppUserDetail.builder()
				.firstName(firstName)
				.lastName(lastName)
				.otherName(middleName)
				.phoneNumber(phoneNumber)
				.appFilePath(afp)
				//user type that was forgotten
				.appUserType(appUserType)
				.appCountry(appCountry.get())
				.accountEnabled(true)
				.accountNotExpired(true)
				.accountNotLocked(true)
				.accessFailCount((short) 0)
				.credentialsNotExpired(true)
				.status(AppConstant.NEW_ENTITY)
				.build();

		appUserDetail.setId(user.getId());
		// Make the third call to save the AppUserDetails
		appUserDetailService.saveNew(appUserDetail, xCurrentAppUserDto);

		//5. Build and Create and Save the AppGroupUser
		AppGroupUser appGroupUser = AppGroupUser.builder()
				.appUser(user)
				.appGroup(appGroup)
				.status(AppConstant.NEW_ENTITY)
				.build();
		// Make the fourth call to save the AppGroupUser Mapping
		appUserGroupService.saveNew(appGroupUser, xCurrentAppUserDto);

		//6. Build the Address Object -- Add LGA and State in the future
		// Fecth the AddressType
		Optional<AddressType> addressTypeOptional = addressTypeService.findByID(AppConstant.AddressType.RESIDENCE);

		Address address1 = Address.builder()
				.address1(address)
				.address2(address)
				.addressType(addressTypeOptional.get())
				.city("")
				.street("")
				.status('N')
				.build();

		// Make a Call to save the address
		Address savedAddress = addressService.saveNew(address1, xCurrentAppUserDto);
		 LOGGER.debug("Finished Saving the user address");

		// 7. Build the AppUserAddress and Map the User to the Address
		AppUserAddress appUserAddress = AppUserAddress.builder()
				.appUser(user)
				.address(savedAddress)
				.currentAddress(true)
				.status('N')
				.build();

		// Make the eight call to save the user-address mapping
		appUserAddressService.saveNew(appUserAddress, xCurrentAppUserDto);

		LOGGER.debug("Done Saving new consumer with all it's accompany details");

		return Optional.of(user);
	}

	@Override
	public Optional<AppUser> updateUserProfile(String id, String email,
											   String password, String phoneNumber,
											   String firstName, String middleName, String lastName,
											   String fileName, String fileType,String address,
											   XCurrentAppUserDto xCurrentAppUserDto) {

		LOGGER.debug("-------- email {}, phoneNumber{}", email, phoneNumber);

		try {
			// 1. Build and Create the App User
			Optional<AppUser> appUser = appUserService.findByID(id);

			if (appUser.isPresent()) {
				AppUserDetail appUserDetail = appUser.get().getAppUserDetail();
				appUserDetail.setFirstName(firstName);
				appUserDetail.setLastName(lastName);
				appUserDetail.setOtherName(middleName);
				appUserDetail.setPhoneNumber(phoneNumber);

				// Make first call to save the app user
				AppUserDetail aud = appUserDetailService.saveUpdate(appUserDetail, xCurrentAppUserDto);

				if(aud != null) {
					//2. Build and Create the App File Path
					if(aud.getAppFilePath() != null){

						LOGGER.debug("found a previous existing file path, will update");
						AppFilePath appFilePath = aud.getAppFilePath();

						appFilePath.setFileName(fileName);
						appFilePath.setFileType(fileType);
						appFilePath.setStatus(AppConstant.NEW_ENTITY);

						AppFilePath afp = appFilePathService
								.saveUpdate(appFilePath, xCurrentAppUserDto);

						LOGGER.debug("updating the app file path");

					}else{

						LOGGER.debug("app profile not found , will create new file");
						AppFilePath newFilePath = AppFilePath
								.builder()
								.status(AppConstant.NEW_ENTITY)
								.fileType(fileType)
								.fileName(fileName)
								.build();

						AppFilePath afp = appFilePathService
								.saveNew(newFilePath, xCurrentAppUserDto);

						aud.setAppFilePath(afp);
						appUserDetailService
								.saveUpdate(aud,xCurrentAppUserDto);

						LOGGER.debug("finished creating app profile");

					}
				}

			}

			LOGGER.debug("Finished updating app user details");

			return appUser;


		}catch (Exception e){

			LOGGER.error(e.getMessage());
			e.printStackTrace();
		}

		return Optional.empty();
	}



	@Override
	public Optional<AppUser> createAppUser(String email, String password, String phoneNumber,
	                                       String firstName, String middleName, String lastName,
	                                       String fileName, String fileType, String address, AppGroup appGroup,
	                                       XCurrentAppUserDto xCurrentAppUserDto) {


		return createAppUser(email, password, phoneNumber, firstName, middleName, lastName, fileName, fileType,
				address, appGroup, null, xCurrentAppUserDto);
	}

	@Override
	public Optional<Address> updateAppUserAddress(AppUser appUser, String address,
										   XCurrentAppUserDto xCurrentAppUserDto){

		//1. Build the Address Object -- Add LGA and State in the future
		// Fetch the AddressType
		Optional<AddressType> addressTypeOptional = addressTypeService.findByID(AppConstant.AddressType.RESIDENCE);

		Address address1 = Address.builder()
				.address1(address)
				.address2(address)
				.addressType(addressTypeOptional.get())
				.city("")
				.street("")
				.status('N')
				.build();

		// Make a Call to save the address
		Address savedAddress = addressService.saveNew(address1, xCurrentAppUserDto);
		LOGGER.debug("Finished Saving the user address");

		// 7. Build the AppUserAddress and Map the User to the Address
		AppUserAddress appUserAddress = AppUserAddress.builder()
				.appUser(appUser)
				.address(savedAddress)
				.currentAddress(true)
				.status('N')
				.build();

		LOGGER.debug("The User with email {} has the address {}", appUserAddress.getAppUser().getEmail(),
				appUserAddress.getAddress().getAddress1());
		// Make the eight call to save the user-address mapping
		AppUserAddress  auA = appUserAddressService.saveNew(appUserAddress, xCurrentAppUserDto);

		LOGGER.debug("Done Saving new consumer with all it's accompany details ");
		return Optional.of(address1);
	}

	@Override
	public Optional<AppUser> createQuickUser(String email, String password, String phoneNumber, AppGroup appGroup) {

		return createAppUser(email, password, phoneNumber,
				"", "", "",
				"", "", "", appGroup,
				null);
	}


	@Override
	public XCurrentAppUserDto getSystemAsCurrentLoggedInUser() {

		XCurrentAppUserDto domainUser =
				new XCurrentAppUserDto(AppConstant.APP_USER.SYSTEM_USER_NAME,
						SYSTEM_USER_PASSWORD, AuthorityUtils.NO_AUTHORITIES, "SYSTEM");

		return domainUser;
		/*return (new XCurrentAppUserDto(AppConstant.APP_USER.SYSTEM_USER_NAME,
				SYSTEM_USER_PASSWORD,
				getSystemGrantedAuthList(), "SYSTEM"));*/
	}

	/*private List<GrantedAuthority> getSystemGrantedAuthList() {
		List<GrantedAuthority> grantAuthList = new ArrayList<>();
		grantAuthList.add(new SimpleGrantedAuthority("API_CLIENT"));
		return grantAuthList;
	}*/
}
