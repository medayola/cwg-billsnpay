package com.app.base.config;

import com.rabbitmq.client.ConnectionFactory;
import lombok.Data;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.stereotype.Component;

/**
 * @author : Clement Nosariemen Ojo
 * @email :: clement.ojo@live.com, clement.ojo@cwlgroup.com
 * @date ::: November 20, 2016  1:55 AM
 * -------------------------------------------------------------
 */
@Configuration
@ConfigurationProperties(prefix = "rabbitmq")
@Component
@Data
public class RabbitMQConfiguration {

    private static Logger LOGGER = LoggerFactory.getLogger(RabbitMQConfiguration.class);

    private String host;
    private int port;
    private String virtualHost;
    private String username;
    private String password;

    @Bean
    public ConnectionFactory rabbitMqConnectionFactory(){

        LOGGER.debug("about creating connection factory for rabbitmq");

        ConnectionFactory connectionFactory = new ConnectionFactory();
        connectionFactory.setHost(host);
        connectionFactory.setPort(port);
        connectionFactory.setUsername(username);
        connectionFactory.setPassword(password);

        LOGGER.debug("finished creating connection factory for rabbitmq");

        return connectionFactory;
    }

}
