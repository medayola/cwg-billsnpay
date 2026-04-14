package com.cwg.billsnpay.web.controller;

import com.cwg.billsnpay.domain.Biller;
import com.cwg.billsnpay.domain.Charge;
import com.cwg.billsnpay.dto.domain.ChargeDto;
import com.cwg.billsnpay.dto.service.GenericModalNotification;
import com.cwg.billsnpay.service.gen.ChargeService;
import com.cwg.billsnpay.service.main.XBillerService;
import com.cwg.billsnpay.service.main.XUserService;
import lombok.Getter;
import lombok.Setter;
import org.primefaces.context.RequestContext;
import org.primefaces.event.SelectEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import javax.inject.Inject;
import java.util.*;

/**
 * @author .: Chukwudum Ekwueme
 * @email ..: chidumekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @created : 11 18,2016 7:11 PM
 */

@Component
@Scope("view")
public class ChargeDialogueController extends AbstractBaseBackingBean{


    @Getter@Setter
    private List<ChargeDto> chargeList;

    @Autowired
    private ChargeService chargeService;


    @Inject
    private XUserService xUserService;

    private Biller biller;

    @Autowired
    private XBillerService xBillerService;

    private static Logger LOGGER = LoggerFactory.getLogger(ChargeDialogueController.class);

    @PostConstruct
    private void init(){
        getBiller();

        LOGGER.debug("about to get the current selected charge list from session");
        List<ChargeDto> currentSelectedList =
                (List<ChargeDto>)
                        getFromSession(BillManagementController.KEY_SELECTED_CHARGE_LIST);

        chargeList = new ArrayList<>();

        Optional<List<Charge>> chargeListOptional =
                xBillerService.findChargeByBiller(biller.getId());

        if(chargeListOptional.isPresent()){


            chargeList = (List<ChargeDto>) chargeService
                    .entities2DTOs(chargeListOptional.get());

            //check if the charge list is not null
            if(currentSelectedList != null && currentSelectedList.size() > 0){

                for(ChargeDto chargeDto : currentSelectedList){

                    for(ChargeDto c: chargeList){

                        if(c.getId().equalsIgnoreCase(chargeDto.getId())){
                            c.setChecked(true);
                            break;
                        }
                    }
                }
            }


        }
    }

    public Biller getBiller(){

        if(biller == null){

            Optional<Biller> billerOptional =

                    xUserService.getBillerAdminAssignedBiller(currentUser().getCurrentUserId());

            if(billerOptional.isPresent()) {

                biller = billerOptional.get();
            }

        }

        return biller;
    }

    public void finishSelection(){

        List<ChargeDto> selectedList = new ArrayList<>();

        for(ChargeDto chargeDto: chargeList){
            if(chargeDto.isChecked()){

                selectedList.add(chargeDto);
                LOGGER.debug("this is the item that was checked {} ", chargeDto);

            }
        }
        LOGGER.debug("finished selection this is the list {} ", selectedList);
        RequestContext.getCurrentInstance().closeDialog(selectedList);
    }

    public void createCharge(){

        Map<String,Object> options = new HashMap<String, Object>();
        options.put("resizable", false);
        options.put("draggable", false);
        options.put("modal", true);

        RequestContext.getCurrentInstance()
                .openDialog("/app/dialog/createCharge", options, null);
    }

    public void onChargeCreated(SelectEvent event){

        LOGGER.debug("charge was created");
        GenericModalNotification createResponse = (GenericModalNotification) event.getObject();
        String status;

        if (createResponse.isStatus()) status = "charge created"; else status = "charge not created";
        FacesMessage message = new FacesMessage(FacesMessage.SEVERITY_INFO,
               status, createResponse.getStatusMessage());
        FacesContext.getCurrentInstance().addMessage(null, message);
    }
}
