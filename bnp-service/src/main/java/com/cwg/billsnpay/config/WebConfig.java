package com.cwg.billsnpay.config;

import com.cwg.billsnpay.config.gson.SuperclassExclusionStrategy;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.MessageSource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.support.ResourceBundleMessageSource;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.multipart.support.StandardServletMultipartResolver;
import org.springframework.web.servlet.ViewResolver;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurerAdapter;
import org.springframework.web.servlet.view.InternalResourceViewResolver;
import org.springframework.web.servlet.view.JstlView;

/**
 * @author : Clement Nosariemen Ojo
 * @email *: clement.ojo@live.com, clement.ojo@cwlgroup.com
 * @date **: August 25, 2016  8:47 PM
 * -------------------------------------------------------------
 * This class is here so that it can be shared by both api & the web server
 */
@Configuration
public class WebConfig extends WebMvcConfigurerAdapter {

	private static final String MESSAGE_SOURCE_BASE_NAME = "i18n/messages";
	private static final String VIEW_RESOLVER_PREFIX = "/WEB-INF/jsp-views/";
	private static final String VIEW_RESOLVER_SUFFIX = ".jsp";
	private static Logger LOGGER = LoggerFactory.getLogger(WebConfig.class);

	@Bean
	public PasswordEncoder passwordEncoder() {
		PasswordEncoder encoder = new BCryptPasswordEncoder();
		return encoder;
	}

	@Bean
	public Gson getGson() {

		Gson gson = new GsonBuilder()
				.disableHtmlEscaping()
				.setPrettyPrinting()
				//http://stackoverflow.com/questions/16476513/class-a-declares-multiple-json-fields
				.addDeserializationExclusionStrategy(new SuperclassExclusionStrategy())
				.addSerializationExclusionStrategy(new SuperclassExclusionStrategy())
				.create();

		return gson;
	}

	@Bean
	public ViewResolver viewResolver() {
		LOGGER.debug("inside viewResolver");
		InternalResourceViewResolver viewResolver = new InternalResourceViewResolver();

		viewResolver.setViewClass(JstlView.class);
		viewResolver.setPrefix(VIEW_RESOLVER_PREFIX);
		viewResolver.setSuffix(VIEW_RESOLVER_SUFFIX);


		LOGGER.debug("leaving viewResolver");
		return viewResolver;
	}

	@Override
	public void addResourceHandlers(ResourceHandlerRegistry registry) {
		LOGGER.debug("about to addResourceHandlers");
		registry.addResourceHandler("/resources/**").addResourceLocations("/resources/");
		LOGGER.debug("finished doing addResourceHandlers");
	}

    /*@Bean
    public MessageSource messageSource() {
        LOGGER.debug("inside messageSource");

        ResourceBundleMessageSource messageSource = new ResourceBundleMessageSource();

        messageSource.setBasename(MESSAGE_SOURCE_BASE_NAME);
        messageSource.setUseCodeAsDefaultMessage(true);
        LOGGER.debug("leaving messageSource");

        return messageSource;
    }*/

	@Bean(name = "messageSource")
	public MessageSource messageSource() {
		LOGGER.debug("************ inside messageSource ************");
		//ReloadableResourceBundleMessageSource messageBundle = new ReloadableResourceBundleMessageSource();
		//messageBundle.setBasename("classpath:"+MESSAGE_SOURCE_BASE_NAME);

		ResourceBundleMessageSource messageBundle = new ResourceBundleMessageSource();
		messageBundle.setBasename(MESSAGE_SOURCE_BASE_NAME);

		messageBundle.setDefaultEncoding("UTF-8");
		messageBundle.setUseCodeAsDefaultMessage(true);
		LOGGER.debug("************ leaving messageSource ************");
		return messageBundle;
	}

	/**
	 * for file upload settings
	 *
	 * @return
	 */
	@Bean(name = "multipartResolver")
	public StandardServletMultipartResolver resolver() {
		return new StandardServletMultipartResolver();
	}

//    @Override
//    public void addInterceptors(InterceptorRegistry registry) {
//        registry.addInterceptor(performPhoneNumberVerificationInterceptor2());
//    }

//    @Bean
//    public PerformPhoneNumberVerificationInterceptor2 performPhoneNumberVerificationInterceptor2() {
//        return new PerformPhoneNumberVerificationInterceptor2();
//    }

}