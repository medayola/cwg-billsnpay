package com.cwg.billsnpay.web.controller.vm;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import org.hibernate.validator.constraints.Email;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.io.Serializable;

/**
 * @author : Clement Nosariemen Ojo
 * @email :: clement.ojo@live.com, clement.ojo@cwlgroup.com
 * @date ::: December 05, 2016  12:26 PM
 * -------------------------------------------------------------
 * This is a view model for the contact us form
 */
@Data
@Builder
@AllArgsConstructor
public class ContactUsVm implements Serializable{


	private static final long serialVersionUID = 2634298581141255226L;

	@Size(min = 2,message = "Your name must be longer than 2 characters")
	@NotNull(message = "Name must be specified")
	private String name;

	@Email
	@Size(min = 6,message = "Your email must be longer than 7 characters")
	@NotNull(message = "Email must be specified")
	private String email;

	@Size(min = 2,message = "Your phone number must be longer than 6 characters")
	@NotNull(message = "Phone number must be specified")
	private String phone;


	@NotNull(message = "Subject must be specified")
	@Size(min = 2,message = "Your subject must be longer than 2 characters")
	private String subject;

	@NotNull(message = "Please specify a valid message")
	@Size(min = 10, message = "Your message must be longer than 10 characters")
	private String message;
}
