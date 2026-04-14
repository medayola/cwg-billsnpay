package com.cwg.billsnpay.web;

import com.cwg.billsnpay.config.SupersunProperties;
import com.cwg.billsnpay.domain.xtras.AppConstant;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.actuate.autoconfigure.MetricFilterAutoConfiguration;
import org.springframework.boot.actuate.autoconfigure.MetricRepositoryAutoConfiguration;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.hazelcast.HazelcastAutoConfiguration;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.web.support.SpringBootServletInitializer;

/**
 * @author : Clement Nosariemen Ojo
 * @email *: clement.ojo@live.com, clement.ojo@cwlgroup.com
 * @date **: August 23, 2016  11:39 PM
 * -------------------------------------------------------------
 */
@SpringBootApplication(scanBasePackages = {AppConstant.BASE_PACKAGE})
@EnableAutoConfiguration(exclude = {
		MetricFilterAutoConfiguration.class,
		MetricRepositoryAutoConfiguration.class,
		HazelcastAutoConfiguration.class
})
@EnableConfigurationProperties({SupersunProperties.class})
//@Import(TomcatHttpHttpsConfig.class)
public class WebAppServer extends SpringBootServletInitializer {

	//private static final Logger LOGGER = LoggerFactory.getLogger(WebAppServer.class);

	@Override
	protected SpringApplicationBuilder configure(SpringApplicationBuilder application) {
		return application.sources(WebAppServer.class);
		
	}

	public static void main(String[] args) {
		SpringApplication.run(WebAppServer.class, args);
	}


}
