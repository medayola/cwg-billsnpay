package com.cwg.billsnpay.exception;

/**
 * This exception is thrown if the image type submitted is invalid.
 *
 * @author : Clement Nosariemen Ojo
 * @email *: clement.ojo@live.com, clement.ojo@cwlgroup.com
 * @date **: November 16, 2016  14:43 PM
 * -------------------------------------------------------------
 */
public class BillerServiceOfflineException extends RuntimeException {

	public BillerServiceOfflineException(String message) {
		super(message);
	}

}