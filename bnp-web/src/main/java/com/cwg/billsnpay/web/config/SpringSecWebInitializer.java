package com.cwg.billsnpay.web.config;

import org.springframework.security.web.context.AbstractSecurityWebApplicationInitializer;


/**
 * @author Oli
 */
public class SpringSecWebInitializer extends AbstractSecurityWebApplicationInitializer {
	//	equals the following web.xml settings
	/*<filter>
		<filter-name>springSecurityFilterChain</filter-name>
		<filter-class>
			org.springframework.web.filter.DelegatingFilterProxy
		</filter-class>
	</filter>
	<filter-mapping>
		<filter-name>springSecurityFilterChain</filter-name>
		<url-pattern>/*</url-pattern>
	</filter-mapping>*/
}