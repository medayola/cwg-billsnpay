package com.cwg.billsnpay.config.aop.logging;

import com.cwg.billsnpay.domain.xtras.AppConstant;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.EnableAspectJAutoProxy;
import org.springframework.context.annotation.Profile;

/**
 * @author : Clement Nosariemen Ojo
 * @email *: clement.ojo@live.com, clement.ojo@cwlgroup.com
 * @date **: November 16, 2016  14:43 PM
 * -------------------------------------------------------------
 */
@Configuration
@EnableAspectJAutoProxy
public class LoggingAspectConfiguration {

	@Bean
	@Profile(AppConstant.SPRING_PROFILE_DEVELOPMENT)
	public LoggingAspect loggingAspect() {
		return new LoggingAspect();
	}
}
