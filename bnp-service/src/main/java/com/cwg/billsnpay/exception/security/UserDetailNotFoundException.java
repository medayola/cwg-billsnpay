package com.cwg.billsnpay.exception.security;

import org.springframework.security.core.AuthenticationException;

/**
 * @author : Clement Nosariemen Ojo
 * @email *: clement.ojo@live.com, clement.ojo@cwlgroup.com
 * @date **: November 16, 2016  14:43 PM
 * -------------------------------------------------------------
 */
public class UserDetailNotFoundException extends AuthenticationException {

	public UserDetailNotFoundException(String msg) {
		super(msg);
	}

	public UserDetailNotFoundException(String msg, Throwable t) {
		super(msg, t);
	}
}
