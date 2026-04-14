package com.cwg.billsnpay.config;

import com.cwg.billsnpay.security.authproviders.XUserDetailsService;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.config.annotation.configurers.ClientDetailsServiceConfigurer;
import org.springframework.security.oauth2.config.annotation.web.configuration.AuthorizationServerConfigurerAdapter;
import org.springframework.security.oauth2.config.annotation.web.configurers.AuthorizationServerEndpointsConfigurer;
import org.springframework.security.oauth2.config.annotation.web.configurers.AuthorizationServerSecurityConfigurer;
import org.springframework.security.oauth2.provider.token.TokenStore;
import org.springframework.security.oauth2.provider.token.store.JdbcTokenStore;

import javax.inject.Inject;
import javax.sql.DataSource;

/**
 * @author .: Chukwudum Ekwueme
 * @email ..: chidumekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @created : 03 13,2017 11:18 AM
 */
@Configuration
public class Oauth2ConfigJdbc extends AuthorizationServerConfigurerAdapter {

    private int tokenLifeTimeInSeconds = 1 * 60 * 60;//1 hour


    @Inject
    @Qualifier("authenticationManagerBean")
    private AuthenticationManager authenticationManager;

    @Inject
    private DataSource dataSource;

    @Inject
    private PasswordEncoder passwordEncoder;

    @Inject
    private XUserDetailsService xCustomUserDetailsService;

    @Override
    public void configure(AuthorizationServerSecurityConfigurer oauthServer)
            throws Exception {
        oauthServer
                .passwordEncoder(passwordEncoder)
                .tokenKeyAccess("permitAll()")
                .checkTokenAccess("isAuthenticated()");
    }



    @Override
    public void configure(ClientDetailsServiceConfigurer clients) throws Exception {


        clients
               .jdbc(dataSource)
                .passwordEncoder(passwordEncoder)

                /**
                .withClient(AppConstant.CLIENT.BILLS_N_PAY_APP_CLIENT)
                    .secret(AppConstant.CLIENT.BILLS_N_PAY_APP_PASSWORD)
                .scopes(AppConstant.SCOPE.BILLS_N_PAY_APP)
                .autoApprove(true)
        .authorities(
                AppConstant.AuthorityConstants.AUTH_SERVICE_READ,
                AppConstant.AuthorityConstants.AUTH_SERVICE_WRITE,
                AppConstant.AuthorityConstants.API_CLIENT)
                .accessTokenValiditySeconds(tokenLifeTimeInSeconds)
                .authorizedGrantTypes("refresh_token","client_credentials")
                 **/
                /**
        .and()
                .withClient(AppConstant.CLIENT.BILLS_N_PAY_USER_CLIENT)
                .secret(AppConstant.CLIENT.BILLS_N_PAY_USER_PASSWORD)
                .scopes(AppConstant.SCOPE.BILLS_N_PAY_USER)
                .autoApprove(true)
                .authorities(
                        AppConstant.AuthorityConstants.AUTH_SERVICE_READ,
                        AppConstant.AuthorityConstants.AUTH_SERVICE_WRITE,
                        AppConstant.AuthorityConstants.API_CLIENT)
                .accessTokenValiditySeconds(tokenLifeTimeInSeconds)
                .authorizedGrantTypes("refresh_token","password")
/**
        .and()
                .withClient(AppConstant.CLIENT.KATHY_BIZ_OWNER_CLIENT)
                .secret(AppConstant.CLIENT.KATHY_BIZ_OWNER_CLIENT_PASSWORD)
                .scopes(AppConstant.SCOPE.KATHY_BIZ_OWNER, AppConstant.SCOPE.KATHY_USER)
                .autoApprove(true)
                .authorities(
                        AppConstant.AuthorityConstants.AUTH_SERVICE_READ,
                        AppConstant.AuthorityConstants.AUTH_SERVICE_WRITE,
                        AppConstant.AuthorityConstants.API_CLIENT)
                .accessTokenValiditySeconds(tokenLifeTimeInSeconds)
                .authorizedGrantTypes("refresh_token","password")*/;
   }






    @Override
    public void configure(AuthorizationServerEndpointsConfigurer endpoints) throws Exception {

        endpoints
                //.authorizationCodeServices(authorizationCodeServices())
                .tokenStore(tokenStore())
                .authenticationManager(authenticationManager)
                //added because we want refresh token to work
                .userDetailsService(xCustomUserDetailsService)
                .approvalStoreDisabled()
//                    .userApprovalHandler(approvalHandler)
                .pathMapping("/oauth/confirm_access", "/api/oauth2/confirm_access")
                .pathMapping("/oauth/token", "/api/oauth2/token")
                .pathMapping("/oauth/check_token", "/api/oauth2/check_token")
                .pathMapping("/oauth/token_key", "/api/oauth2/token_key")
                .pathMapping("/oauth/authorize", "/api/oauth2/authorize");
    }


    @Bean
    public TokenStore tokenStore() {
        return new JdbcTokenStore(dataSource);
    }


}
