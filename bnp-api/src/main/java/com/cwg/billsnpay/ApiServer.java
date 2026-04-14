package com.cwg.billsnpay;

import com.cwg.billsnpay.config.CustomUserInfoTokenServices;
import com.cwg.billsnpay.config.SupersunProperties;
import com.cwg.billsnpay.config.XTrustProvider;
import com.cwg.billsnpay.domain.xtras.AppConstant;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.actuate.autoconfigure.MetricFilterAutoConfiguration;
import org.springframework.boot.actuate.autoconfigure.MetricRepositoryAutoConfiguration;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.hazelcast.HazelcastAutoConfiguration;
import org.springframework.boot.autoconfigure.liquibase.LiquibaseProperties;
import org.springframework.boot.autoconfigure.security.oauth2.resource.ResourceServerProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.security.oauth2.config.annotation.web.configuration.EnableResourceServer;
import org.springframework.security.oauth2.provider.token.ResourceServerTokenServices;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;

import javax.net.ssl.HttpsURLConnection;

/**
 * @author : Chukwudum Ekwueme
 * @email *: chidumekekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @date **: 1/9/18 10:21 AM
 * -------------------------------------------------------------
 */

@SpringBootApplication(scanBasePackages = {AppConstant.BASE_PACKAGE})
@EnableResourceServer
@EnableAutoConfiguration(exclude = {
        MetricFilterAutoConfiguration.class,
        MetricRepositoryAutoConfiguration.class,
        HazelcastAutoConfiguration.class
})
@EnableConfigurationProperties({SupersunProperties.class, LiquibaseProperties.class})
@EnableWebMvc
/***
 * @RestController
 @EnableResourceServer
 @EnableScheduling
 @EnableAuthorizationServer
 @SpringBootApplication(scanBasePackages = {AppConstant.BASE_PACKAGE})
 @EnableAutoConfiguration(exclude = {
 MetricFilterAutoConfiguration.class,
 MetricRepositoryAutoConfiguration.class,
 HazelcastAutoConfiguration.class
 })
 @EnableConfigurationProperties({SupersunProperties.class, LiquibaseProperties.class})
 */
public class ApiServer {
    private static Logger LOGGER = LoggerFactory.getLogger(ApiServer.class);

    static {
        // for localhost testing only
        LOGGER.warn("Will now disable hostname check in SSL, only to be used during development");
        HttpsURLConnection.setDefaultHostnameVerifier((hostname, sslSession) -> true);
        XTrustProvider.install();
        LOGGER.warn("finished disabling hostname check in SSL, only to be used during development");
    }

    @Autowired
    private ResourceServerProperties sso;

    @Bean
    public ResourceServerTokenServices myUserInfoTokenServices() {
        return new CustomUserInfoTokenServices(sso.getUserInfoUri(), sso.getClientId());
    }


    public static void main(String[] args) {
        SpringApplication.run(ApiServer.class, args);
    }

}
