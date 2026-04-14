package com.cwg.billsnpay;

import com.cwg.billsnpay.config.SupersunProperties;
import com.cwg.billsnpay.domain.xtras.AppConstant;
import com.cwg.billsnpay.util.MessagingConstant;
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
 * @author .: Chukwudum Ekwueme
 * @email ..: chidumekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @created : 01 24,2017 10:48 AM
 */

@SpringBootApplication(scanBasePackages = {AppConstant.BASE_PACKAGE,
        MessagingConstant.BASE_PACKAGE})
@EnableScheduling()
@EnableAutoConfiguration(exclude = {
        MetricFilterAutoConfiguration.class,
        MetricRepositoryAutoConfiguration.class,
        HazelcastAutoConfiguration.class
})
@EnableConfigurationProperties({SupersunProperties.class, LiquibaseProperties.class})
public class SettlementServer {

    private static final Logger LOGGER = LoggerFactory.getLogger(SettlementServer.class);

    public static void main(String[] args) {

        SpringApplication.run(SettlementServer.class, args);

    }

}
