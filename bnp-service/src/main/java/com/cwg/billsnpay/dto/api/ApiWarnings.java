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
public class ApiWarnings {
	private int warningCount;
	private List<ApiWarning> apiWarningList = new ArrayList<>();

	public ApiWarnings() {
	}

	public void addApiWarning(ApiWarning apiWarning){
		apiWarningList.add(apiWarning);
		warningCount = apiWarningList.size();
	}

	public ApiWarnings(int warningCount, List<ApiWarning> apiWarningList) {
		this.warningCount = warningCount;
		this.apiWarningList = apiWarningList;
	}
}
