package com.app.base;

import com.app.base.notificationmanager.util.MessagingConstant;
import com.cwg.billsnpay.config.SupersunProperties;
import com.cwg.billsnpay.domain.xtras.AppConstant;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.actuate.autoconfigure.MetricFilterAutoConfiguration;
import org.springframework.boot.actuate.autoconfigure.MetricRepositoryAutoConfiguration;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.hazelcast.HazelcastAutoConfiguration;
import org.springframework.boot.autoconfigure.liquibase.LiquibaseProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * @author : Clement Nosariemen Ojo
 * @email :: clement.ojo@live.com, clement.ojo@cwlgroup.com
 * @date ::: November 20, 2016  1:55 AM
 * -------------------------------------------------------------
 * com
 */
@SpringBootApplication(scanBasePackages = {AppConstant.BASE_PACKAGE, MessagingConstant.BASE_PACKAGE})
@EnableScheduling()
@EnableAutoConfiguration(exclude = {
		MetricFilterAutoConfiguration.class,
		MetricRepositoryAutoConfiguration.class,
		HazelcastAutoConfiguration.class
})
@EnableConfigurationProperties({SupersunProperties.class, LiquibaseProperties.class})
public class NotificationServer {

	private static final Logger LOGGER = LoggerFactory.getLogger(NotificationServer.class);

	public static void main(String[] args) {

		SpringApplication.run(NotificationServer.class, args);

	}
}
