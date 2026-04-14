package com.cwg.billsnpay.route.base;

import org.apache.camel.builder.RouteBuilder;

/**
 * @author .: Chukwudum Ekwueme
 * @email ..: chidumekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @created : 01 24,2017 11:10 AM
 */
public abstract class AbstractRouteBuilder extends RouteBuilder {


   // @Value("${rabbitmq.port}")
    protected static int rabbitPort = 5672;

    //@Value("${rabbitmq.host}")
    protected static String rabbitmqHost = "localhost";


    protected String QUEUE_APPENDER = "?connectionFactory=#rabbitMqConnectionFactory";

    protected String T_PLUS_ONE_JOB_QUEUE = "rabbitmq://" + rabbitmqHost + ":" +
            rabbitPort + "/tplus.one.job.queue" + QUEUE_APPENDER;
}
