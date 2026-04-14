package com.cwg.billsnpay.exception;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * @author : Clement Nosariemen Ojo
 * @email *: clement.ojo@live.com, clement.ojo@cwlgroup.com
 * @date **: November 16, 2016  14:43 PM
 * -------------------------------------------------------------
 */
@Data
public class CustomIllegalArgumentException extends IllegalArgumentException {

	private String field;
	private String argumentSupplied;
	private String customMessageCode;
	private List args = new ArrayList<>();

	public CustomIllegalArgumentException(String field, String argumentSupplied) {
		this.field = field;
		this.argumentSupplied = argumentSupplied;
	}

	public CustomIllegalArgumentException(String customMessageCode, List<?> args) {
		this.field = field;
		this.argumentSupplied = argumentSupplied;
		this.customMessageCode = customMessageCode;
		this.args = args;
	}

	public CustomIllegalArgumentException(String field,
	                                      String argumentSupplied,
	                                      String customMessageCode, List<?> args) {
		this.field = field;
		this.argumentSupplied = argumentSupplied;
		this.customMessageCode = customMessageCode;
		this.args = args;
	}


}