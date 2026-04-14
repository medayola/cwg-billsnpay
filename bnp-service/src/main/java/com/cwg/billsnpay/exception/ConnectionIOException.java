package com.cwg.billsnpay.exception;

import lombok.Data;

/**
 * This exception is thrown if the wanted model already exists.
 *
 * @author : Clement Nosariemen Ojo
 * @email *: clement.ojo@live.com, clement.ojo@cwlgroup.com
 * @date **: November 16, 2016  14:43 PM
 * -------------------------------------------------------------
 */
@Data
public class ConnectionIOException extends RuntimeException {

	private String fieldOrClassName;
	private String argumentSupplied;

	public ConnectionIOException(String fieldOrClassName, String argumentSupplied) {
		this.fieldOrClassName = fieldOrClassName;
		this.argumentSupplied = argumentSupplied;
	}

	public ConnectionIOException(String argumentSupplied) {
		this.argumentSupplied = argumentSupplied;
	}
}
