package com.cwg.billsnpay.security.domain;

import lombok.Data;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.User;

import java.io.Serializable;
import java.time.ZonedDateTime;
import java.util.Collection;
import java.util.List;

/**
 * @author : Clement Nosariemen Ojo
 * @email *: clement.ojo@live.com, clement.ojo@cwlgroup.com
 * @date **: November 16, 2016  14:43 PM
 * -------------------------------------------------------------
 */
@Data
public class XCurrentAppUserDto extends User implements Serializable {


	private static final long serialVersionUID = -1180497821345914350L;

	private String firstName;
	private String lastName;
	private String otherName;
	private String customSessionId;

	private String groupId;
	private String groupName;

	private String imei;
	private boolean imeiChanged;

	private String currentUserId;

	private String login;
	private String twoLetterCountryCode;
	private String phoneNumber;
	private List<String> internationalPhoneNumberWithDialingCodeList;//for countries with dialing code 1-787, 1-939
	private String locale;
	private ZonedDateTime lastLoginTime;


	public XCurrentAppUserDto(String username, String password,
	                          Collection<? extends GrantedAuthority> authorities) {
		super(username, password, authorities);
	}

	public XCurrentAppUserDto(String username, String password,
	                          boolean enabled, boolean accountNonExpired,
	                          boolean credentialsNonExpired, boolean accountNonLocked,
	                          Collection<? extends GrantedAuthority> authorities) {
		super(username, password, enabled, accountNonExpired, credentialsNonExpired,
				accountNonLocked, authorities);
	}

	public XCurrentAppUserDto(String username, String password,
	                          boolean enabled, boolean accountNonExpired,
	                          boolean credentialsNonExpired, boolean accountNonLocked,
	                          Collection<? extends GrantedAuthority> authorities,
	                          String firstName, String lastName,
	                          String otherName, String groupId, String groupName,
	                          String imei, boolean imeiChanged,
	                          String customSessionId, String currentUserId,
	                          String twoLetterCountryCode, String phoneNumber,
	                          List<String> internationalPhoneNumberWithDialingCodeList,
	                          String locale, ZonedDateTime lastLoginTime) {
		super(username,
				password,
				enabled,
				accountNonExpired,
				credentialsNonExpired,
				accountNonLocked,
				authorities);

		this.login = username;
		this.firstName = firstName;
		this.lastName = lastName;
		this.otherName = otherName;
		this.groupId = groupId;
		this.groupName = groupName;
		this.imei = imei;
		this.imeiChanged = imeiChanged;
		this.customSessionId = customSessionId;
		this.currentUserId = currentUserId;
		this.twoLetterCountryCode = twoLetterCountryCode;
		this.phoneNumber = phoneNumber;
		this.internationalPhoneNumberWithDialingCodeList = internationalPhoneNumberWithDialingCodeList;
		this.locale = locale;
		this.lastLoginTime = lastLoginTime;

		//LOGGER.debug("this CurrentAppUserDto {}", this.toString());

	}

	public XCurrentAppUserDto(String username, String password,
	                          Collection<? extends GrantedAuthority> authorities,
	                          String currentUserId) {
		super(username, password, authorities);
		this.currentUserId = currentUserId;

	}
}
