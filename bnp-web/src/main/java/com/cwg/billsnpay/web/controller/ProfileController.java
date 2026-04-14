package com.cwg.billsnpay.web.controller;


import lombok.Getter;
import lombok.Setter;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;



/**
 * Created by Oluwatosin on 28-Feb-17.
 */

@Component
@Scope("view")
public class ProfileController  extends AbstractBaseBackingBean{
    @Getter@Setter
    private int a = 5;
    private static org.slf4j.Logger LOGGER = LoggerFactory.getLogger(ProfileController.class);






    public void initList(){

    }



    public int trial (){

        a=7;
        LOGGER.debug("HelloWorld");

        return a;

    }





}


