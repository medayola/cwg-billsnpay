package com.cwg.billsnpay.web.config;

import com.cwg.billsnpay.web.jsfscope.ViewScope;
import org.primefaces.webapp.filter.FileUploadFilter;
import org.springframework.beans.factory.config.CustomScopeConfigurer;
import org.springframework.boot.context.embedded.ServletRegistrationBean;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.faces.mvc.JsfView;
import org.springframework.web.servlet.ViewResolver;
import org.springframework.web.servlet.view.InternalResourceViewResolver;
import org.springframework.web.servlet.view.JstlView;
import org.springframework.web.servlet.view.UrlBasedViewResolver;

import javax.faces.webapp.FacesServlet;
import javax.servlet.ServletContext;
import javax.servlet.ServletException;
import java.util.HashMap;
import java.util.Map;


/**
 * author   : Clement Nosariemen Ojo
 * email    : clement.ojo@live.com, clement.ojo@cwlgroup.com
 * date     : May 11, 2016  10:05 AM
 */
@Configuration
public class JsfCustomServletContextInitializer
		implements org.springframework.boot.web.servlet.ServletContextInitializer {


	@Bean
	public static CustomScopeConfigurer getCustomScopeConfigurer() {
		System.out.println("======================== CONFIGURING THE VIEW SCOPE ==================================");

		Map<String, Object> map = new HashMap<>();
		map.put("view", new ViewScope());


		CustomScopeConfigurer cScope = new CustomScopeConfigurer();
		cScope.setScopes(map);
		System.out.println("======================= VIEW SCOPE CONFIGURATION COMPLETED ===========================");
		return cScope;
	}

	public void onStartup(ServletContext jsfServletContext) throws ServletException {
		System.err.println("--------------------------------------------------------------------------");

		//http://stackoverflow.com/questions/3642919/javax-faces-application-viewexpiredexception-view-could-not-be-restored
		jsfServletContext.setInitParameter("com.sun.faces.enableRestoreView11Compatibility", "true");
		jsfServletContext.setInitParameter("primefaces.UPLOADER", "commons");
		jsfServletContext.setInitParameter("com.sun.faces.forceLoadConfiguration", Boolean.TRUE.toString());
		// jsfServletContext.setInitParameter("javax.faces.PARTIAL_STATE_SAVING_METHOD", "true");
		jsfServletContext.setInitParameter("javax.faces.PROJECT_STAGE", "Development");
		jsfServletContext.setInitParameter("facelets.DEVELOPMENT", "true");
		jsfServletContext.setInitParameter("javax.faces.FACELETS_REFRESH_PERIOD", "1");
		jsfServletContext.setInitParameter("primefaces.CLIENT_SIDE_VALIDATION", "true");
		jsfServletContext.setInitParameter("javax.faces.DEFAULT_SUFFIX", ".xhtml");
		jsfServletContext.setInitParameter("javax.faces.STATE_SAVING_METHOD", "server");
		jsfServletContext.setInitParameter("javax.faces.DATETIMECONVERTER_DEFAULT_TIMEZONE_IS_SYSTEM_TIMEZONE", "true");
		jsfServletContext.setInitParameter("javax.faces.INTERPRET_EMPTY_STRING_SUBMITTED_VALUES_AS_NULL", "true");
		jsfServletContext.setInitParameter("javax.faces.FACELETS_LIBRARIES", "/WEB-INF/springsecurity.taglib.xml");
		jsfServletContext.setInitParameter("primefaces.THEME", "bootstrap");
		jsfServletContext.setInitParameter("javax.faces.DATETIMECONVERTER_DEFAULT_TIMEZONE_IS_SYSTEM_TIMEZONE","true");
		jsfServletContext.setInitParameter("facelets.SKIP_COMMENTS", "true");


		/**
		 * This will make all primefaces components use the default css that is bundled with our bootstrap theme...
		 */
//        jsfServletContext.setInitParameter("primefaces.THEME", "none");

		System.err.println("----------------JSF ServletContext LOADED SUCCESSFULLY--------------------");
		System.err.println("--------------------------------------------------------------------------");

	}

	@Bean
	public ServletRegistrationBean servletRegistrationBean() {
		FacesServlet servlet = new FacesServlet();
		ServletRegistrationBean servletRegistrationBean =
				new ServletRegistrationBean(servlet, "*.jsf");
		servletRegistrationBean.addUrlMappings("*.xhtml");
		servletRegistrationBean.addUrlMappings("*.srf");
//        servletRegistrationBean.addUrlMappings("/faces");
		return servletRegistrationBean;
	}

	@Bean
	public FilterRegistrationBean filterRegistrationBean() {

		FilterRegistrationBean registration = new FilterRegistrationBean();
		registration.setFilter(fileUploadFilter());
		//registration.addUrlPatterns("/url/*");
		//registration.addInitParameter("paramName", "paramValue");
		registration.setName("PrimeFaces FileUpload Filter");
		registration.setOrder(1);
		return registration;
	}





	@Bean
	public FileUploadFilter fileUploadFilter(){
		return new FileUploadFilter();
	}


	@Bean
	public UrlBasedViewResolver faceletsViewResolver() {
		UrlBasedViewResolver resolver = new UrlBasedViewResolver();
		resolver.setViewClass(JsfView.class);
		//resolver.setPrefix("/WEB-INF/");
		resolver.setSuffix(".xhtml");

		return resolver;
	}

	//This is here to accommodate spring mvc, rest and others
	@Bean
	public ViewResolver resolver() {
		InternalResourceViewResolver viewResolver = new InternalResourceViewResolver();
		viewResolver.setViewClass(JstlView.class);
//        viewResolver.setPrefix(prefix);
//        viewResolver.setSuffix(suffix);
		return viewResolver;
	}

}