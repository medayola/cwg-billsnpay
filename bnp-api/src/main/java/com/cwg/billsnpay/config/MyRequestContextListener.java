package com.cwg.billsnpay.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.context.request.RequestContextListener;

import javax.servlet.annotation.WebListener;

/**
 * @author .: Chukwudum Ekwueme
 * @email ..: chidumekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @created : 6/2/17 3:52 PM
 */

@Configuration
@WebListener
public class MyRequestContextListener extends RequestContextListener {
}
