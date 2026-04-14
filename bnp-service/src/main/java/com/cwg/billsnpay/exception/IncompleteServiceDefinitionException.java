package com.cwg.billsnpay.exception;

import lombok.Data;

/**
 * This exception is thrown if the wanted domain object is not found.
 *
 * @author .: Clement Nosariemen Ojo
 * @email ..: clement.ojo@live.com, clement.ojo@cwlgroup.com
 * @created : Jul 3, 2015 6:12:12 PM
 */
@Data
public class IncompleteServiceDefinitionException extends RuntimeException {

	private String className;
	private String argumentSupplied;

	public IncompleteServiceDefinitionException(String className, String argumentSupplied) {
		this.className = className;
		this.argumentSupplied = argumentSupplied;
	}

	public IncompleteServiceDefinitionException(String argumentSupplied) {
		this.argumentSupplied = argumentSupplied;
	}

}


