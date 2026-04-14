package com.cwg.billsnpay.web.controller;

import lombok.Data;
import org.hibernate.validator.constraints.NotEmpty;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import javax.inject.Inject;

/**
 * author   : Clement Nosariemen Ojo
 * email    : clement.ojo@live.com, clement.ojo@cwlgroup.com
 * date     : September 28, 2016  3:11 PM
 * -------------------------------------------------------------
 */
@Component
@Data
public class LoginController extends AbstractBaseBackingBean {

	private static final Logger LOGGER = LoggerFactory.getLogger(LoginController.class);
	@NotEmpty(message = "username not empty")
	private String username;
	@NotEmpty(message = "password not empty")
	private String password;
	private String loginError = "";
	/**********************************************************************/

	@Inject
	private AuthenticationManager authenticationManager;

	void resetFields() {
		LOGGER.debug("in clearFields");
		username = password = loginError = "";

	}


	public String login() {

		LOGGER.debug("in LoginController.login() - should be called by jsf button action attribute");

		Authentication auth;

		Authentication request = new UsernamePasswordAuthenticationToken(username, password);

		try {
			//	delegates @see CustomAuthenticationProvider
			if (request != null) {
				LOGGER.info("request!=null request!=null request!=null request!=null");
			} else {
				LOGGER.info("request == null");
			}
			auth = authenticationManager.authenticate(request);
			if (auth != null) {
				LOGGER.info("auth!=null auth!=null auth!=null auth!=null");
			} else {
				LOGGER.info("auth == null");
			}

		} catch (AuthenticationException authEx) {

			resetFields();
			LOGGER.error("AuthenticationException authEx {}", authEx.getMessage());
			if (authEx.getMessage() != null) {
				loginError = authEx.getMessage();
			}

			loginError ="Invalid Username/Password";
			return "/login?faces-redirect=true&status=error";

		} catch (Exception authEx) {

			resetFields();
			LOGGER.error("Exception authEx {}", authEx.getMessage());
			if (authEx.getMessage() != null) {
				LOGGER.debug("setting loginerror {}", authEx.getMessage());
				loginError = authEx.getMessage();
			}
			loginError = "invalid Username/Password";
            return "/login?faces-redirect=true&status=error";

		}
		resetFields();
		SecurityContextHolder.getContext().setAuthentication(auth);

		LOGGER.info("authentication was successful");
		return homeUrl;
	}
}
