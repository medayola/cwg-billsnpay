package com.cwg.billsnpay.config;

import com.cwg.billsnpay.domain.xtras.AppConstant;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.transaction.annotation.EnableTransactionManagement;

import javax.inject.Inject;


/**
 * @author : Clement Nosariemen Ojo
 * @email *: clement.ojo@live.com, clement.ojo@cwlgroup.com
 * @date **: November 16, 2016  14:43 PM
 * -------------------------------------------------------------
 */
@Configuration
@EnableJpaRepositories(basePackages = {AppConstant.BASE_PACKAGE})
@EntityScan(basePackages = AppConstant.BASE_PACKAGE)
@EnableTransactionManagement
public class DatabaseConfiguration {
	private static final Logger LOGGER = LoggerFactory.getLogger(DatabaseConfiguration.class);

	@Inject
	private Environment env;

}