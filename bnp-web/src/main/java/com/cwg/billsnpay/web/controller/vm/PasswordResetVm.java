package com.cwg.billsnpay.web.controller.vm;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

/**
 * @author : Clement Nosariemen Ojo
 * @email :: clement.ojo@live.com, clement.ojo@cwlgroup.com
 * @date ::: December 08, 2016  8:41 AM
 * -------------------------------------------------------------
 */
@Data
@Builder
@AllArgsConstructor
public class PasswordResetVm {

	private String encUserId;

	@NotNull(message = "Password reset code cannot be empty")
	@Size(min = 4, max = 5, message = "Password reset code must be between 4 and 5 digits")
	private String passwordResetCode;


	@NotNull(message = "Password cannot be empty")
	@Size(min = 4, max = 15, message = "Password must be between 4 and 15 characters")
	private String password;


	@NotNull(message = "Confirm Password cannot be empty")
	@Size(min = 4, max = 15, message = "Confirm Password must be between 4 and 15 characters")
	private String confirmPassword;

	private String email;

}
