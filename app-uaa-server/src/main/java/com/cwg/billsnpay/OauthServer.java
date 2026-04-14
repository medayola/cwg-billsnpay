package com.cwg.billsnpay;

import com.cwg.billsnpay.config.SupersunProperties;
import com.cwg.billsnpay.config.XTrustProvider;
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
import org.springframework.security.oauth2.config.annotation.web.configuration.EnableAuthorizationServer;
import org.springframework.security.oauth2.config.annotation.web.configuration.EnableResourceServer;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.net.ssl.HttpsURLConnection;
import java.security.Principal;

/**
 * @author : Chukwudum Ekwueme
 * @email *: chidumekekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @date **: 1/8/18 4:37 PM
 * -------------------------------------------------------------
 */



@RestController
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
public class OauthServer {

    private static final Logger LOGGER = LoggerFactory.getLogger(OauthServer.class);

    static {
        // for localhost testing only
        LOGGER.warn("Will now disable hostname check in SSL, only to be used during development");
        HttpsURLConnection.setDefaultHostnameVerifier((hostname, sslSession) -> true);
        XTrustProvider.install();
        LOGGER.warn("finished disabling hostname check in SSL, only to be used during development");

    }

    //http://41.78.157.183:9999/uaa/user
    @RequestMapping("/user")
    public Principal user(Principal user) {
        LOGGER.info("about getting user details");
        return user;
    }

    public static void main(String[] args) {
        SpringApplication.run(OauthServer.class, args);
    }

}
