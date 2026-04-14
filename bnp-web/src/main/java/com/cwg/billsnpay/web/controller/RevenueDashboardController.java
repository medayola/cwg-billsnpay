package com.cwg.billsnpay.web.controller;

import com.cwg.billsnpay.domain.xtras.AppConstant;
import com.cwg.billsnpay.dto.service.RevenueDashboardDto;
import com.cwg.billsnpay.service.main.XDashboardService;
import com.google.gson.Gson;
import lombok.Data;
import org.primefaces.context.RequestContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Component;

import javax.inject.Inject;

/**
 * @author : Chukwudum Ekwueme
 * @email *: chidumekekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @date **: 3/1/18 11:26 AM
 * -------------------------------------------------------------
 */
@PreAuthorize("hasRole('" + AppConstant.RoleConstant.ROLE_VIEW_REVENUE_DASHBOARD + "')")
@Component
@Scope("view")
@Data
public class RevenueDashboardController  extends AbstractBaseBackingBean{

    private static final Logger LOGGER = LoggerFactory.getLogger(RevenueDashboardController.class);

    @Inject private Gson gson;

    private String frequency;
    private String filter;
    private String customFilter;
    @Inject private XDashboardService xDashboardService;
    private RevenueDashboardDto revenueDashboardDto;



    public void initData(){

        try{
            LOGGER.debug("init dashboard");
            revenueDashboardDto = xDashboardService.generateDashboardData("D", "Y", "");

        }catch (Exception e){

        }

    }

    public void updateDashBoard() {

        LOGGER.debug("param 1 is {} , {}  , {}",frequency, filter, customFilter);

        /**

        RevenueDashboardDto revenueDashboardDto =
                getDashData();

         **/

    //    LOGGER.debug("generated dashboard {} ", gson.toJson(revenueDashboardDto));

        try{

            RevenueDashboardDto revenueDashboardDto = getDashData();

           // PrimeFaces.current().executeScript("refreshDash("+gson.toJson(revenueDashboardDto)+");");
            RequestContext.getCurrentInstance().execute("refreshDash("+gson.toJson(revenueDashboardDto)+");");

        }catch (Exception e){

            LOGGER.error(e.getMessage());
        }


    }


    private RevenueDashboardDto getDashData() throws Exception{
        return xDashboardService.generateDashboardData(frequency, filter, customFilter);
    }






}
