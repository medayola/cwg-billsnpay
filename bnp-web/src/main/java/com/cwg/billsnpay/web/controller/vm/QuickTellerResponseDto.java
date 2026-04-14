package com.cwg.billsnpay.web.controller.vm;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.io.Serializable;

/**
 * @author : Clement Nosariemen Ojo
 * @email :: clement.ojo@live.com, clement.ojo@cwlgroup.com
 * @date ::: November 20, 2016  11:57 AM
 * -------------------------------------------------------------
 */
@Data
@Builder
@AllArgsConstructor
public class QuickTellerResponseDto implements Serializable{

	//txnref=1234567&payRef=&refRef=238477494594&cardNum=0&apprAmt=0

	private String txnref;
	private String payRef;
	private String cardNum;
	private String apprAmt;
}
