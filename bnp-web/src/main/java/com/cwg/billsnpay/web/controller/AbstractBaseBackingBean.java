package com.cwg.billsnpay.web.controller;

import com.cwg.billsnpay.domain.xtras.AppUtil;
import com.cwg.billsnpay.security.domain.XCurrentAppUserDto;
import com.cwg.billsnpay.web.util.ValidationMessageUtil;
import lombok.Getter;
import lombok.Setter;
import org.primefaces.context.RequestContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.context.SecurityContextHolder;

import javax.faces.application.FacesMessage;
import javax.faces.context.ExternalContext;
import javax.faces.context.FacesContext;
import javax.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.io.Serializable;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.text.MessageFormat;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;

/**
 * author   : Clement Nosariemen Ojo
 * email    : clement.ojo@live.com, clement.ojo@cwlgroup.com
 * date     : September 28, 2016  4:47 PM
 * -------------------------------------------------------------
 */
public abstract class AbstractBaseBackingBean implements Serializable {


	protected static final long serialVersionUID = -7674001307807632397L;
	private static final Logger LOGGER = LoggerFactory.getLogger(AbstractBaseBackingBean.class);

	private final int dialogWidth = 500;
	private final int dialogHeight = 340;

	protected static String PROCESSOR_FAILURE_REASON_KEY = "failure_reason";

	protected static String SHOW_FEEDBACK_KEY = "show.feedback";
	protected static String MAKE_A_DONATION_DTO_KEY = "make.a.donation.dto";

	//@formatter:off
	@Getter @Setter protected ValidationMessageUtil vMsgs;

	protected String getCurrentUrl(){
		try{
			HttpServletRequest request = (HttpServletRequest) FacesContext.getCurrentInstance().getExternalContext().getRequest();
			String url = request.getRequestURL().toString();

			return url;
		}catch (Exception e){
			LOGGER.error(e.getMessage());
			return "";
		}

	}

	public static String KEY_ALERT = "key.application.alert";
	private String APP_BASE = "/app";
	//protected String PAY_QUICKTELLER = APP_BASE+"/pay/pay-quickteller?faces-redirect=true";
	protected String PAYMENT_PROCESSOR = APP_BASE+"/pay/pay-payment-processor?faces-redirect=true";
	protected String PAYMENT_PROCESSOR_URL = APP_BASE+"/pay/pay-payment-processor.srf";
	protected String homeUrl = APP_BASE + "/dashboard?faces-redirect=true";
	private String DIALOG = APP_BASE + "/dialog";
	//@formatter:on

	protected String RETURL_URL_KEY = "return.url.key";

	protected XCurrentAppUserDto currentUser() {
		final Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
		LOGGER.debug("principal {}",principal);

		if(principal instanceof String){
			LOGGER.debug("it means the user principal is anonymousUser");
			XCurrentAppUserDto curUser
					= new XCurrentAppUserDto("a@a.com", "password", AuthorityUtils.NO_AUTHORITIES, "SYSTEM");
			return curUser;
		}

		XCurrentAppUserDto curUser =
				(XCurrentAppUserDto) principal;
		return curUser;
	}

	protected void addInfoMessage(String summary) {
		FacesMessage successMsg = new FacesMessage(FacesMessage.SEVERITY_INFO, summary, null);
		FacesContext.getCurrentInstance().addMessage(null, successMsg);
		FacesContext.getCurrentInstance().getExternalContext().getFlash().setKeepMessages(true);
	}



	public boolean filterByDate(Object value, Object filter, Locale locale) {

		if( filter == null ) {
			return true;
		}

		if( value == null ) {
			return false;
		}

/*        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MMM-yyyy hh:mm:ss:SSS a X")
                .withLocale(Locale.ENGLISH).withZone(ZoneId.of("Asia/Kolkata"));*/
		ZonedDateTime first = (ZonedDateTime)value;
		ZonedDateTime second = ZonedDateTime.ofInstant(((Date)filter).toInstant(),
				ZoneId.systemDefault());


		Comparator<ZonedDateTime> comparator = Comparator.comparing(
				zdt -> zdt.truncatedTo(ChronoUnit.DAYS));
		LOGGER.debug("comparator {} ", comparator.compare(first, second));

		int com = comparator.compare(first, second);

		if(com == 0 ) return true ; else return false;

	}


	protected void addSuccessMessage(String summary) {
		FacesMessage successMsg = new FacesMessage(FacesMessage.SEVERITY_INFO, summary, null);
		FacesContext.getCurrentInstance().addMessage(null, successMsg);
		FacesContext.getCurrentInstance().getExternalContext().getFlash().setKeepMessages(true);

	}

	protected void addErrorMessage(String summary) {
		// display error message - e is instance of Exception
		FacesMessage errMsg = new FacesMessage(FacesMessage.SEVERITY_ERROR, summary, null);
		FacesContext.getCurrentInstance().addMessage(null, errMsg);
		FacesContext.getCurrentInstance().getExternalContext().getFlash().setKeepMessages(true);
	}

	protected void addErrorMessage(String clientId, String summary) {
		if (AppUtil.INSTANCE.stringIsNullOrEmpty(clientId)) {
			LOGGER.error("AppUtil.INSTANCE.stringIsNullOrEmpty(clientId)");
			addErrorMessage(summary);
		}
		FacesMessage errMsg = new FacesMessage(FacesMessage.SEVERITY_ERROR, summary, null);
		FacesContext.getCurrentInstance().addMessage(clientId, errMsg);
		FacesContext.getCurrentInstance().getExternalContext().getFlash().setKeepMessages(true);
	}


	protected void addWarnMessage(String summary) {
		FacesMessage message = new FacesMessage(FacesMessage.SEVERITY_WARN,
				summary, null);

		FacesContext.getCurrentInstance().addMessage(null, message);
		FacesContext.getCurrentInstance().getExternalContext().getFlash().setKeepMessages(true);
	}

	protected String resolveLocalizedMessage(String code, Object[] args) {
		FacesContext facesContext = FacesContext.getCurrentInstance();
		String messageBundleName = facesContext.getApplication().getMessageBundle();
		Locale locale = facesContext.getViewRoot().getLocale();

		LOGGER.info("messageBundleName - " + messageBundleName);
		LOGGER.debug("using current locale - {}", locale);

		ResourceBundle bundle = ResourceBundle.getBundle(messageBundleName, locale);

		LOGGER.info("bundle.getKeys() - " + bundle.getKeys());
		LOGGER.info("code - " + code);

		LOGGER.info("");
		LOGGER.info("args start");
		if (args != null)
			Arrays.asList(args).stream().forEach(System.err::println);
		LOGGER.info("args end");

		try {
			String finalComposedMsg = bundle.getString(code);
			LOGGER.info("finalComposedMsg - {}", finalComposedMsg);

			if (args == null) {
				LOGGER.info("finalComposedMsg - {}", finalComposedMsg);
				return finalComposedMsg;
			}
			finalComposedMsg = MessageFormat.format(finalComposedMsg, args);
			LOGGER.info("finalComposedMsg - " + finalComposedMsg);
			return finalComposedMsg;

		} catch (MissingResourceException e) {
			LOGGER.error("MissingResourceException {}", e.getKey());
			LOGGER.error("MissingResourceException {}", e);
			return '!' + code + '!';
		}

	}


	/****** SETUP DIALOG *****/
	/*************************/
	protected void buildPopUp(String url) {
		LOGGER.info("about starting user pop-up");
		Map<String, Object> options = new HashMap<String, Object>();
		options.put("modal", Boolean.valueOf(true));
		options.put("draggable", Boolean.valueOf(true));
		options.put("resizable", Boolean.valueOf(true));
		options.put("contentWidth", Integer.valueOf(dialogWidth));
		options.put("contentHeight", Integer.valueOf(dialogHeight));
		options.put("includeViewParams", Boolean.valueOf(true));
		RequestContext.getCurrentInstance().openDialog(url, options, null);
		LOGGER.info("about closing user pop-up");
	}

	protected void buildPopUp(String url, int width, int height) {
		LOGGER.info("about starting user pop-up");
		Map<String, Object> options = new HashMap<String, Object>();
		options.put("modal", Boolean.valueOf(true));
		options.put("draggable", Boolean.valueOf(true));
		options.put("resizable", Boolean.valueOf(true));
		if (width == 0) width = dialogWidth;
		options.put("contentWidth", Integer.valueOf(width));
		if (height == 0) height = dialogHeight;
		options.put("contentHeight", Integer.valueOf(height));
		options.put("includeViewParams", Boolean.valueOf(true));
		RequestContext.getCurrentInstance().openDialog(url, options, null);
		LOGGER.info("about closing user pop-up");
	}

	public void addToSession(String key, Object value) {
		if (key != null && value != null)
			FacesContext.getCurrentInstance().getExternalContext()
					.getSessionMap().put(key, value);
	}


	public Object getFromSession(String key) {
		if (key != null) {
			return FacesContext.getCurrentInstance().getExternalContext()
					.getSessionMap().get(key);
		}
		return null;
	}

	protected void redirect(String url) {
		ExternalContext context = FacesContext.getCurrentInstance()
				.getExternalContext();
		try {
			context.redirect(new StringBuilder()
					.append(context.getRequestContextPath()).append(url)
					.toString());
		} catch (IOException e) {
			e.printStackTrace();
		}
	}

	protected String getUrlWithParam(String viewId, Map<String, String> params) {
		StringBuilder sb = new StringBuilder();
		sb.append(viewId);

		String paramSeparator = "?";
		for (Map.Entry nameValue : params.entrySet()) {
			String key = (String) nameValue.getKey();
			String value = (String) nameValue.getValue();
			value = encodeUrlParam(value);
			sb.append(paramSeparator).append(key).append("=").append(value);
			paramSeparator = "&";
		}

		return sb.toString();
	}


	protected String encodeUrl(String url) {
		String encodedUrl = null;
		try {
			encodedUrl = URLEncoder.encode(url, "UTF-8");
		} catch (UnsupportedEncodingException e) {
		}
		return encodedUrl;
	}

	private String encodeUrlParam(String paramString) {
		String encodeUrl = encodeUrl(paramString);
		encodeUrl = stringExists(encodeUrl) ? encodeUrl : "";
		return encodeUrl;
	}

	protected boolean stringExists(String str) {
		return (str != null) && (!str.isEmpty());
	}



	protected void redirect(String viewId, Map<String, String> params) {
		ExternalContext context = FacesContext.getCurrentInstance()
				.getExternalContext();
		try {
			String url = getUrlWithParam(viewId, params);
			context.redirect(new StringBuilder()
					.append(context.getRequestContextPath()).append(url)
					.toString());
		} catch (IOException e) {
			e.printStackTrace();
		}
	}


}
