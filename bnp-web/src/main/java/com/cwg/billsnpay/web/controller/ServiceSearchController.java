package com.cwg.billsnpay.web.controller;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

/**
 * @author : Chukwudum Ekwueme
 * @email *: chidumekekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @date **: 9/25/17 2:59 PM
 * -------------------------------------------------------------
 */
@Data
@Component
@Scope("view")
public class ServiceSearchController extends  AbstractBaseBackingBean{


    public static Logger LOGGER = LoggerFactory.getLogger(ServiceSearchController.class);

    @Getter@Setter
    private boolean showResults;


    @Getter@Setter
    private String searchQuery;


    public void initHomePage(){
        LOGGER.debug("about initialising the home page");
        resetSearchResults();

    }


    public void resetSearchResults(){
        LOGGER.debug("about to hide search results");
        showResults = false;
    }


    public void searchServiceOrBiller(){
        LOGGER.debug("search btn clicked");

        if(!StringUtils.isEmpty(searchQuery)){

            LOGGER.debug("about to search for {} ", searchQuery);

            addToSession("searchQuery", searchQuery);
            redirect("/service.srf");
        }
    }

}
