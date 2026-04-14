package com.cwg.billsnpay.web.config;

import com.cwg.billsnpay.repository.BillerRepository;
import com.cwg.billsnpay.web.authprovider.WebAppAuthenticationProvider;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.config.annotation.method.configuration.EnableGlobalMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.builders.WebSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityConfigurerAdapter;
import org.springframework.security.core.session.SessionRegistry;
import org.springframework.security.core.session.SessionRegistryImpl;

import javax.inject.Inject;
import java.util.Arrays;


/**
 * @author : Clement Nosariemen Ojo
 * @email *: clement.ojo@live.com, clement.ojo@cwlgroup.com
 * @date **: August 23, 2016  11:39 PM
 * -------------------------------------------------------------
 */
@Configuration
@EnableWebSecurity
//@EnableGlobalMethodSecurity(prePostEnabled = true)
@EnableGlobalMethodSecurity(prePostEnabled = true, securedEnabled = true)
public class CustomWebSecurityConfigurerAdapter extends WebSecurityConfigurerAdapter {

	@Inject
	private BillerRepository billerRepository;


	private static Logger LOGGER = LoggerFactory.getLogger(CustomWebSecurityConfigurerAdapter.class);

	@Override
	public void configure(WebSecurity web)
			throws Exception {
		web.ignoring()
				.antMatchers("/resources/**","/biller-logo/**","/payment-receipt/**","/external/**",
						"/javax.faces.resource/validation/**",
						"/javax.faces.resource/**","/theme/**",
						"/userguide/**",
						"**.ico",
						"/**/favicon.ico",
						"/css/**",
						"/images/**",
						"/error/**",
						"/img/**",
						"/js/**"
				);
	}


	@Override
	protected void configure(HttpSecurity httpSecurity)
			throws Exception {

		LOGGER.debug("about to configure security exceptions for billers");
		for(String code : billerRepository.findBillerShortCodes()){

			httpSecurity.authorizeRequests().antMatchers("/"+code+"/**").permitAll();

		}

		//THIS BLOCK IS HERE FOR H2 CONSOLE - START
		httpSecurity.authorizeRequests().antMatchers("/").permitAll().and()
				.authorizeRequests().antMatchers("/console/**").permitAll();

		httpSecurity.csrf().disable();
		httpSecurity.headers().frameOptions().disable();
		//THIS BLOCK IS HERE FOR H2 CONSOLE - END

		httpSecurity
				//	just for easier debugging, not used in production
				.csrf()
				.disable()
				.authorizeRequests()
				.antMatchers("/").permitAll()
				.antMatchers("/iframe/**").permitAll()
				//for the button donation btn submit target
				.antMatchers("/get-service-input.srf").permitAll()
				.antMatchers("/service/**").permitAll()
				.antMatchers("/service.srf").permitAll()
				.antMatchers("/donation/**").permitAll()
				.antMatchers("/api/service/**").permitAll()
				.antMatchers("/api/donation/**").permitAll()
				.antMatchers("/signup.srf").permitAll()
				.antMatchers("/index.srf").permitAll()
				.antMatchers("/register.srf").permitAll()
				.antMatchers("/make-a-donation.srf").permitAll()
				.antMatchers("/password-reset.srf").permitAll()
				.antMatchers("/password-reset-complete.srf").permitAll()
				.antMatchers("/test.jsp").permitAll()
				.antMatchers("/aboutUs.srf").permitAll()
				.antMatchers("/contact-us.srf").permitAll()
				.antMatchers("/contact.srf").permitAll()
				.antMatchers("/quickpay.srf").permitAll()
				.antMatchers("/profile.srf").permitAll()
				.antMatchers("/signup-success.srf").permitAll()
				.antMatchers("/app/failed.srf").permitAll()
				.antMatchers("/complete-registration.srf").permitAll()
				.antMatchers("/app/bills/search.srf").permitAll()
				.antMatchers("/app/pay.srf").permitAll()
				.antMatchers("/app/pay/pay-payment-processor.srf").permitAll()//allow payment
				.antMatchers("/app/pay/callback-payment.srf").permitAll()//allow payment
				.antMatchers("/app/pay/**").permitAll()//allow payment
				.antMatchers("/secured/**").hasRole("USER")
				.antMatchers("/app/**").authenticated()
				.antMatchers("/api/contact/**").permitAll()
				.anyRequest().authenticated()
				.and()

				.formLogin()
				.loginPage("/login.srf")
				.loginProcessingUrl("/j_spring_security_check")
				.failureUrl("/login.srf?status=error")
				.usernameParameter("loginForm:j_id_8")
				.passwordParameter("loginForm:j_id_a")
				.permitAll()
				.and()

				.logout()
				.logoutUrl("/logout")
				.logoutSuccessUrl("/login.srf?status=logout")
				.invalidateHttpSession(true).deleteCookies("JSESSIONID")
				.permitAll()
				.deleteCookies("JSESSIONID");
		httpSecurity
				.sessionManagement()
				.maximumSessions(1)
				.maxSessionsPreventsLogin(true)
				.sessionRegistry(sessionRegistry());

	}

	@Bean
	public SessionRegistry sessionRegistry(){
		return new SessionRegistryImpl();
	}

	@Bean
	public AuthenticationManager authenticationManager()
			throws Exception {
		AuthenticationManager authenticationManager = new ProviderManager(
				Arrays.asList(authenticationProvider()));
		return authenticationManager;
	}

	@Bean
	public AuthenticationProvider authenticationProvider()
			throws Exception {
		return new WebAppAuthenticationProvider();
	}



}