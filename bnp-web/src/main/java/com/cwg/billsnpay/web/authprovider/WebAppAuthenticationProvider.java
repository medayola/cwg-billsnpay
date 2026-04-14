package com.cwg.billsnpay.web.authprovider;

import com.cwg.billsnpay.domain.xtras.AppUtil;
import com.cwg.billsnpay.security.authproviders.XUserDetailsService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.stereotype.Service;

import javax.inject.Inject;

/**
 * author   : Clement Nosariemen Ojo
 * email    : clement.ojo@live.com, clement.ojo@cwlgroup.com
 * date     : September 28, 2016  4:52 PM
 * -------------------------------------------------------------
 */
@Service
public class WebAppAuthenticationProvider implements AuthenticationProvider {

	private static final Logger LOGGER = LoggerFactory.getLogger(WebAppAuthenticationProvider.class);

	@Inject
	private XUserDetailsService xCustomUserDetailsService;


	/**********************************************************************/

	/**********************************************************************/

	@Override
	public Authentication authenticate(Authentication authentication)
			throws AuthenticationException {

		String username = authentication.getName().trim();
		String password = authentication.getCredentials().toString();

		LOGGER.info(" inside WebAppAuthenticationProvider authenticate(Authentication authentication)" +
				" about trying to authenticate a user with username '{}' ", username);

		if (AppUtil.INSTANCE.stringIsNullOrEmpty(username) && AppUtil.INSTANCE.stringIsNullOrEmpty(password)) {
			LOGGER.error("this user entered an invalid email and password '{}'", username);
			throw new BadCredentialsException("Please enter a valid email and password to proceed");
		}

		return xCustomUserDetailsService.doAuthentication(username, password);
	}

	@Override
	public boolean supports(Class<?> authentication) {
		return authentication.equals(UsernamePasswordAuthenticationToken.class);
	}



}