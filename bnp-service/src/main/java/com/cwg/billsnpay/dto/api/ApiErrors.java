package com.cwg.billsnpay.dto.api;

import lombok.Builder;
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
@Builder
public class ApiErrors {
	private int errorCount;
	private List<ApiError> apiErrorList = new ArrayList<>();

	public ApiErrors() {
	}

	public void addError(ApiError apiError){
		apiErrorList.add(apiError);
		errorCount = apiErrorList.size();
	}

	public ApiErrors(int errorCount, List<ApiError> apiErrorList) {
		this.errorCount = errorCount;
		this.apiErrorList = apiErrorList;
	}
}
