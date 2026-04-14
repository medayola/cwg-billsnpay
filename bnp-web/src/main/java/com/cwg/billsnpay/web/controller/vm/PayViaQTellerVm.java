package com.cwg.billsnpay.web.controller.vm;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.io.Serializable;

@Data
@Builder
@AllArgsConstructor
public class PayViaQTellerVm implements Serializable{

	//<PaymentCode>687343</PaymentCode>

	private String productId;
	private String payItemId;
	private String amount;

	private String txnref;
	private String currency;

	private String callBackUrl;
	private String hash;

}