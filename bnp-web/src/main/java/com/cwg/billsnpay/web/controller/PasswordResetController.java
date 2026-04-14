package com.cwg.billsnpay.web.controller;

import com.cwg.billsnpay.domain.AlertNotification;
import com.cwg.billsnpay.domain.AppUser;
import com.cwg.billsnpay.domain.xtras.EncDec;
import com.cwg.billsnpay.dto.service.ServiceResponse;
import com.cwg.billsnpay.exception.ModelNotFoundException;
import com.cwg.billsnpay.service.gen.AlertNotificationService;
import com.cwg.billsnpay.service.gen.AppUserService;
import com.cwg.billsnpay.service.main.XUserService;
import com.cwg.billsnpay.web.controller.vm.PasswordResetVm;
import lombok.Getter;
import lombok.Setter;
import org.primefaces.context.RequestContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import javax.inject.Inject;
import java.util.Optional;

import static com.cwg.billsnpay.domain.xtras.AppConstant.NotificationTemplateType.PASSWORD_RESET;

/**
 * @author : Clement Nosariemen Ojo
 * @email :: clement.ojo@live.com, clement.ojo@cwlgroup.com
 * @date ::: December 05, 2016  12:26 PM
 * -------------------------------------------------------------
 */
@Component
@Scope("view")
public class PasswordResetController extends AbstractBaseBackingBean {


	private static final long serialVersionUID = -9069605677927614869L;

	private static final Logger LOGGER = LoggerFactory.getLogger(PasswordResetController.class);

	//@formatter:off
	@Getter @Setter private String email;

	@Getter @Setter private PasswordResetVm passwordResetVm;

	@Inject private XUserService xUserService;
	@Inject private AppUserService appUserService;
	@Inject private AlertNotificationService alertNotificationService;
	@Inject private PasswordEncoder passwordEncoder;
	//@formatter:on

	@PostConstruct
	public void init() {
		LOGGER.debug("about to init");
		initNew();
		LOGGER.debug("completed init");
	}

	private void initNew() {
		email = new String();
		passwordResetVm = PasswordResetVm.builder().build();
	}


	public void initChangePassword() {
		String encUserId = passwordResetVm.getEncUserId();
		LOGGER.debug("encUserId is {} ", encUserId);
		if (encUserId == null) {
			FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
					"", "Oops! Something went wrong, please verify your email address and try again."));

			addErrorMessage("An invalid link was supplied. Please use the link in email and try again.");
			redirect("/password-reset.srf");
		}
		String userId = EncDec.INSTANCE.decodeAndDecrypt(encUserId);
		Optional<AlertNotification> alertNotificationOptional =
				alertNotificationService.getRepository().findByValueHolderAndPurpose(userId, PASSWORD_RESET.name());

		if (!alertNotificationOptional.isPresent()) {
			addErrorMessage("An invalid link was supplied. Please use the link in the email and try again.");
			redirect("/password-reset.srf");
		}
		Optional<AppUser> appUserOptional = appUserService.findByID(userId);
		if (appUserOptional.isPresent()) {
			AppUser appUser = appUserOptional.get();
			this.passwordResetVm.setEmail(appUser.getEmail());
		}


	}

	public void processPasswordChangeComplete() {
		LOGGER.debug("passwordResetVm {}", passwordResetVm);

		if (!passwordResetVm.getConfirmPassword().equals(passwordResetVm.getPassword())) {
			addErrorMessage("You must enter same value for password and confirm password");
			return;
		}
		//check passwordResetcode valid
		Optional<AlertNotification> alertNotificationOptional =
				alertNotificationService.getRepository().findByTokenAndPurpose(passwordResetVm.getPasswordResetCode(),
						PASSWORD_RESET.name());

		if (!alertNotificationOptional.isPresent()) {
			LOGGER.error("no user with email {} was found with password reset code {}",
					passwordResetVm.getEmail(), passwordResetVm.getPasswordResetCode());
			passwordResetVm.setPasswordResetCode("");
			addErrorMessage("Invalid password reset code, Please try again");
			return;
		}

		AlertNotification alertNotification = alertNotificationOptional.get();
		String userId = alertNotification.getValueHolder();

		Optional<AppUser> appUserOptional = appUserService.findByID(userId);
		if (appUserOptional.isPresent()) {
			AppUser appUser = appUserOptional.get();
			appUser.setPassword(passwordEncoder.encode(passwordResetVm.getPassword()));
			try {
				appUserService.saveNew(appUser, null);

				alertNotificationService.delete(alertNotification);
				LOGGER.debug("Password reset was successfully completed");

				//clear
				passwordResetVm.setPasswordResetCode("");
				RequestContext.getCurrentInstance().execute("passwordResetSuccessful();");
//				addInfoMessage("Password reset was successfully completed");
//				redirect("/login.srf");
			} catch (Exception e) {
				LOGGER.error("An error occurred while trying to reset password {}", e.getLocalizedMessage());
				addErrorMessage("An error occurred while trying to reset password");
				e.printStackTrace();
			}
		}

	}


	public void submit() {

		LOGGER.debug("email {}", email);

		try {
			email = email.toLowerCase();
			Optional<AppUser> foundUser =
					xUserService.findOneByEmail(email);


			ServiceResponse serviceResponse = xUserService.sendPasswordResetCode(email);

			email = "";

			if (serviceResponse.isRequestSuccessful()) {
				LOGGER.debug("this email was found");

				FacesContext.getCurrentInstance().addMessage(null,
						new FacesMessage(FacesMessage.SEVERITY_INFO, "Success!!!",
								"A mail has been sent to your email address. " +
										"Please follow the instructions in the email to continue."));

//				RequestContext.getCurrentInstance().execute("emailFound();");
			} else {
				LOGGER.debug("this email was not found");
				FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
						"",
						"Oops! Something went wrong, please verify your email address and try again."));
//				RequestContext.getCurrentInstance().execute("emailNotFound();");
			}
		} catch (ModelNotFoundException e) {
			FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
					"", "Oops! Something went wrong. " + e.getArgumentSupplied()));
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
}
