package com.cwg.billsnpay.dto.service;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.io.Serializable;

/**
 * @author : Clement Nosariemen Ojo
 * @email :: clement.ojo@live.com, clement.ojo@cwlgroup.com
 * @date ::: November 24, 2016  10:18 PM
 * -------------------------------------------------------------
 */
@Data
@Builder
@AllArgsConstructor
public class ConsumerDashBoardStatDto implements Serializable{

	private long newBillsCount;
	private long overDueBillsCount;
	private long upcomingBillsCount;
}
