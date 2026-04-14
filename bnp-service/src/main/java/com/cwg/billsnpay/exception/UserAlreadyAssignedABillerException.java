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
public class UserAlreadyAssignedABillerException  extends Exception {

	public UserAlreadyAssignedABillerException(String message){
		super(message);
	}

}
