package com.cwg.billsnpay.security.authproviders;

import com.cwg.billsnpay.domain.*;
import com.cwg.billsnpay.domain.xtras.AppConstant;
import com.cwg.billsnpay.domain.xtras.ID;
import com.cwg.billsnpay.exception.UserNotFoundException;
import com.cwg.billsnpay.security.domain.XCurrentAppUserDto;
import com.cwg.billsnpay.service.gen.AppUserLoginHistoryService;
import com.cwg.billsnpay.service.main.XBillerService;
import com.cwg.billsnpay.service.main.XUserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.inject.Inject;
import javax.servlet.http.HttpServletRequest;
import java.time.ZonedDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * author   : Clement Nosariemen Ojo
 * email    : clement.ojo@live.com, clement.ojo@cwlgroup.com
 * date     : September 25, 2016  10:47 PM
 * -------------------------------------------------------------
 */
@Service
public class XUserDetailsService implements UserDetailsService {

	private static final Logger LOGGER = LoggerFactory.getLogger(XUserDetailsService.class);

	//@formatter:off
	@Inject private XUserService xUserService;
	//@formatter:on

	@Inject
	private PasswordEncoder passwordEncoder;

	@Inject
	private AppUserLoginHistoryService appUserLoginHistoryService;

	@Inject
	private HttpServletRequest httpServletRequest;

	@Inject
	private XBillerService xBillerService;


	@Override
	@Transactional
	public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
		LOGGER.info("UserDetails loadUserByUsername(String username) {}", username);

		String lowercaseLogin = username.toLowerCase(Locale.ENGLISH);

		AppUser appUser = xUserService.findByEmailOrPhoneNumber(lowercaseLogin);
		if (appUser == null) {

			LOGGER.error("Query returned no results for user using email '{}'", lowercaseLogin);

			throw new UserNotFoundException("User with id '{" + lowercaseLogin + "}' was not found");

		} else {
			LOGGER.info("Query returned results for user using id '{}'", lowercaseLogin);
		}

		LOGGER.info("app user with username {} was found ", lowercaseLogin);

		AppUserDetail appUserDetail = xUserService.findByUserId(appUser.getId())
				.map(appUserDetail1 -> {
					LOGGER.info("app user with username {} has user details");
					return appUserDetail1;
				})
				.orElseThrow(
						() -> new
								UsernameNotFoundException("User with id '{" + lowercaseLogin + "}' " +
								"was not found"));
		LOGGER.info("app user with username {} has user details ", lowercaseLogin);


		if (appUserDetail.getAppCountry() == null) {
			LOGGER.error("Query returned no results for users app country with user-id '{}'", lowercaseLogin);
			throw new UsernameNotFoundException("Invalid User Setup. User with id '{" + lowercaseLogin + "}' has no country of residence");
		}
		LOGGER.info("app user with username {} has a country of residence ", lowercaseLogin);

		final String id = appUserDetail.getAppCountry().getId();
		LOGGER.info("country-id {}", id);

		final String twoLetterCountryCode = appUserDetail.getAppCountry().getTwoLetterCode();
		LOGGER.info("two-letter-country-code {}", twoLetterCountryCode);

		final String internationalPhoneNumberWithDialingCode =
				appUserDetail.getAppCountry().getDialingCode() + appUserDetail.getPhoneNumber();

		LOGGER.info("international-phone-number-with-dialing-code {}", internationalPhoneNumberWithDialingCode);

		final List<String> internationalPhoneNumberWithDialingCodeList = Arrays.asList(internationalPhoneNumberWithDialingCode);

		final String locale = null;

		LOGGER.info("app user with international-phone-number-with-dialing-code-list {}", internationalPhoneNumberWithDialingCodeList);

		//No thread-bound request found: Are you referring to request attributes outside of an actual web request,
		// or processing a request outside of the originally receiving thread?
		//final String requestedSessionId = httpServletRequest.getRequestedSessionId();

		final String requestedSessionId = null;


		ZonedDateTime lastLoginTime = ZonedDateTime.now();
		LOGGER.debug("lastLoginTime {}",lastLoginTime);
		LOGGER.debug("appUser.getId() {}",appUser.getId());

		List<AppUserLoginHistory> appUserLoginHistories
				= (List<AppUserLoginHistory>) xUserService
				.findByAppUserIdAndLoginSuccessful(appUser.getId());

		LOGGER.debug("appUserLoginHistories {}",appUserLoginHistories.isEmpty());
		LOGGER.debug("appUserLoginHistories {}",appUserLoginHistories.size());


		if (!appUserLoginHistories.isEmpty()) {
			final Optional<AppUserLoginHistory> appUserLoginHistoryOptional = appUserLoginHistories.stream().findFirst();

			if (appUserLoginHistoryOptional.isPresent()) {
				final ZonedDateTime loginTime = appUserLoginHistoryOptional.get().getLoginTime();
				lastLoginTime = loginTime;
			}
		}

		//LOGGER.info("requestedSessionId {}",requestedSessionId);
		/**
		 * String username, String password,
		 boolean enabled, boolean accountNonExpired,
		 boolean credentialsNonExpired, boolean accountNonLocked,
		 Collection<? extends GrantedAuthority> authorities,
		 String firstName, String lastName,
		 String otherName, String groupId, String groupName,
		 boolean imeiChanged,
		 String customSessionId, String currentUserId,
		 String twoLetterCountryCode, String phoneNumber,
		 List<String>  internationalPhoneNumberWithDialingCode, String locale
		 */
		XCurrentAppUserDto xCurrentAppUserDto = new XCurrentAppUserDto(
				lowercaseLogin, appUser.getPassword(),
				appUserDetail.isAccountEnabled(), appUserDetail.isAccountNotExpired(),
				appUserDetail.isCredentialsNotExpired(), appUserDetail.isAccountNotLocked(),
				loadGroupAuthorities(appUser.getId()),
				appUserDetail.getFirstName(), appUserDetail.getLastName(),
				appUserDetail.getOtherName(), null, null,
				appUserDetail.getImei(), false,
				requestedSessionId, appUser.getId(),
				twoLetterCountryCode, appUserDetail.getPhoneNumber(),
				internationalPhoneNumberWithDialingCodeList,
				locale,lastLoginTime
		);
		LOGGER.info("finally leaving with x-current-app-user-dto {}", xCurrentAppUserDto);
		return xCurrentAppUserDto;
	}

	public List<GrantedAuthority> loadGroupAuthorities(String userId) {

		List<GrantedAuthority> grantAuthList = new ArrayList<>();
		List<AppGroup> memberGroupList = xUserService.findUserAssignedGroups(userId);

		for (AppGroup group : memberGroupList) {
			grantAuthList.addAll(findRolesAttachedToGroup(group.getId()));
		}

		grantAuthList.addAll(findSpecialRolesAttachedToUser(userId));

		return grantAuthList;
	}

	private List<GrantedAuthority> findSpecialRolesAttachedToUser(final String userId){

		LOGGER.debug("getting all special user authorities");
		List<GrantedAuthority> grantAuthList = new ArrayList<>();
		//check if user is a biller
		Optional<Biller> foundBiller = xUserService.isUserABiller(userId);
		if(foundBiller.isPresent()){

			if(foundBiller.get().getAppUser().getId().equals(userId)){
				//user is a root biller
				grantAuthList.add(new SimpleGrantedAuthority(AppConstant.RoleConstant.ROLE_ROOT_BILLER));

			}

			if(foundBiller.get().getBillerType() != null){

				if(foundBiller.get().getBillerType().getId().equals(AppConstant.BillerType.NGO)){

					grantAuthList.add(new SimpleGrantedAuthority(AppConstant.RoleConstant.ROLE_NGO));
				}
			}
		}


		return grantAuthList;
	}
	private List<GrantedAuthority> findRolesAttachedToGroup(final String groupId) {
		List<AppRole> roleList = xUserService.findGroupAssignedRoles(groupId);

		List<GrantedAuthority> grantAuthList = roleList.stream()
				.map(appRole -> new SimpleGrantedAuthority(appRole.getName()))
				.collect(Collectors.toList());

		return grantAuthList;
	}

	public Authentication doAuthentication(String username, String password) {

		XCurrentAppUserDto applicationUser = (XCurrentAppUserDto) loadUserByUsername(username);

		AppUserLoginHistory currentUserLoginHistory = new AppUserLoginHistory();

		LOGGER.info(" XCurrentAppUserDto applicationUser  {}", applicationUser);

		Optional<String> imei = Optional.ofNullable(httpServletRequest.getHeader("X-Auth-IMEI"));

		if (imei.isPresent()) {
			LOGGER.info(" **************** imei - {}" + imei);//as this is an api call
			currentUserLoginHistory.setApplication("Mobile");
			currentUserLoginHistory.setLoginType("Mobile application");
//            currentUserLoginHistory.setImei(imei.get());
		} else {
			LOGGER.info(" **************** this is a web request-");//as this is an api call
			currentUserLoginHistory.setApplication("Web");
			currentUserLoginHistory.setApplication("");

			currentUserLoginHistory.setLoginType("Web application");
			currentUserLoginHistory.setRemoteAddress("");

			String loginUrl = (httpServletRequest.getRequestURL() != null) ? httpServletRequest.getRequestURL().toString() : "";
			currentUserLoginHistory.setLoginUrl(loginUrl);

		}

		currentUserLoginHistory.setLoginTime(ZonedDateTime.now());
		currentUserLoginHistory.setId(ID.generateUUIDString());
		String userAgent = httpServletRequest.getHeader("User-Agent");
		currentUserLoginHistory.setOperatingSystem(userAgent);

		String requestedSessionId = httpServletRequest.getRequestedSessionId();

		currentUserLoginHistory.setSessionId(requestedSessionId);

		AppUser appUser = xUserService.findByEmailOrPhoneNumber(username);

		//LOGGER.info("appUser ssss {}",appUser);

		if (applicationUser != null) {
			try {
				LOGGER.info("applicationUser was found");
				if (!applicationUser.isAccountNonExpired()) {
					throw new BadCredentialsException("This user has been locked out as the account is expired. " +
							"Please contact administrator");
				}
			//	LOGGER.info("password {},  applicationUser.getPassword() .... {} ", password, applicationUser.getPassword());
				if (!passwordEncoder.matches(password, applicationUser.getPassword())) {

					LOGGER.info("!passwordEncoder.matches(password) {}", applicationUser);
					throw new BadCredentialsException("Bad Credentials - Invalid user name or password");
				} else {

					if (applicationUser.getAuthorities().size() == 0) {
						LOGGER.info("User with email '{}' has no authorities and will be treated as 'not found'", username);
						throw new UsernameNotFoundException("User with email '{" + username + "}' has no permissions");
					}
					LOGGER.info("this user has passed all checks, updating his failedCount to nought\n");

					//User user = (User) applicationUser;
					//AppUser appUser = xUserService.getRepository().findByUserName(username);
					//AppUserDetail appUserDetails = appUser.getAppUserDetail();

					List<GrantedAuthority> grantedAuthorities = loadGroupAuthorities(appUser.getId());

					//AppGroup appGroup = appUserGroupService.getRepository().findUserAssignedGroups(appUser.getId()).get(0);

					boolean imeiChanged = true;
					if (imei.isPresent()) {
						String imeiFromMobile = imei.get();
						//check with the user-id if this is the same imei the user last logged in with....
						List<AppUserLoginHistory> userLoginHistory
								= (List<AppUserLoginHistory>) xUserService
								.findByAppUserIdAndLoginSuccessful(appUser.getId());

						AppUserLoginHistory loginHistory;
						if (!userLoginHistory.isEmpty()) {
							loginHistory = userLoginHistory.get(0);
							System.err.println("------------------ " + loginHistory);
						} else {
							imeiChanged = false;
							LOGGER.info("former userLoginHistory.isEmpty()");
						}
					}

					currentUserLoginHistory.setLoginStatus("User with {" + username + "} logged in successfully ");
					currentUserLoginHistory.setAppUser(appUser);
					currentUserLoginHistory.setLoginSuccessful(true);
					currentUserLoginHistory.setBrowser(userAgent);

					appUserLoginHistoryService.saveNew(currentUserLoginHistory, applicationUser);


					LOGGER.info("leaving happily CustomUserDetailsService UsernamePasswordAuthenticationToken " +
							"doAuthentication(String username, String password) ");
					return new UsernamePasswordAuthenticationToken(applicationUser,
							password, grantedAuthorities);
				}
			} catch (UserNotFoundException e) {
				LOGGER.error("UserNotFoundException e {}", e.getMessage());
				e.printStackTrace();
				currentUserLoginHistory.setLoginStatus(e.getMessage());
				currentUserLoginHistory.setAppUser(appUser);
				currentUserLoginHistory.setLoginSuccessful(false);
				currentUserLoginHistory.setBrowser(userAgent);
				appUserLoginHistoryService.saveNew(currentUserLoginHistory, applicationUser);

				throw new BadCredentialsException("Bad Credentials - Invalid user name or password");
			} catch (BadCredentialsException e) {
				LOGGER.error("BadCredentialsException e {}", e.getMessage());
				e.printStackTrace();
				currentUserLoginHistory.setLoginStatus("User with {" + username + "} could not log in successfully ");
				currentUserLoginHistory.setAppUser(appUser);
				currentUserLoginHistory.setLoginSuccessful(false);
				currentUserLoginHistory.setBrowser(userAgent);
				appUserLoginHistoryService.saveNew(currentUserLoginHistory, applicationUser);

				throw new BadCredentialsException("Bad Credentials - Invalid user name or password");
			} catch (Exception e) {
				LOGGER.error("Exception e {}", e.getMessage());
				e.printStackTrace();
				currentUserLoginHistory.setLoginStatus("User with {" + username + "} could not log in successfully ");
				currentUserLoginHistory.setAppUser(appUser);
				currentUserLoginHistory.setLoginSuccessful(false);
				currentUserLoginHistory.setBrowser(userAgent);
				appUserLoginHistoryService.saveNew(currentUserLoginHistory, applicationUser);

				throw new BadCredentialsException("No user details record found for this user " + username);
			}
		} else {
			LOGGER.info("Authenticating user with email= {}", username.replaceFirst("@.*", "@***"));
			currentUserLoginHistory.setLoginStatus("User with {" + username + "} could not log successfully ");
			currentUserLoginHistory.setAppUser(appUser);
			currentUserLoginHistory.setLoginSuccessful(false);
			currentUserLoginHistory.setBrowser(userAgent);
			appUserLoginHistoryService.saveNew(currentUserLoginHistory, applicationUser);

			throw new BadCredentialsException("Invalid username or password");

		}

	}
}
