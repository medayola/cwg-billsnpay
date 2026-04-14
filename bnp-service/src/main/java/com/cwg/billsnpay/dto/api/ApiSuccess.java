package com.cwg.billsnpay.dto.api;

import lombok.Data;

/**
 * @author : Clement Nosariemen Ojo
 * @email *: clement.ojo@live.com, clement.ojo@cwlgroup.com
 * @date **: November 16, 2016  14:43 PM
 * -------------------------------------------------------------
 */
@Data
public class ApiSuccess {
	private String code = "";
	private String message = "";

	public ApiSuccess() {
	}

	public ApiSuccess(String code, String message) {
		if (code == null) code = "0";
		this.code = code;
		this.message = message;
	}
}