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
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import javax.inject.Inject;
import java.util.Optional;

/**
 * @author .: Chukwudum Ekwueme
 * @email ..: chidumekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @created : 11 20,2016 9:17 PM
 */

@Component
@Scope("view")
public class CreateChargeDialogueView extends AbstractBaseBackingBean {

    private Biller biller;

    private static Logger LOGGER = LoggerFactory.getLogger(CreateChargeDialogueView.class);


    @Getter
    @Setter
    private ChargeDto chargeToBeCreated;

    @Autowired
    private XBillerService xBillerService;

    @Inject
    private XUserService xUserService;

    @Autowired
    private ChargeService chargeService;


    @PostConstruct
    public void init(){
        getBiller();
        chargeToBeCreated = new ChargeDto();
    }

    public void saveNewCharge(){

        if(chargeToBeCreated != null){

            chargeToBeCreated.setId("");
            chargeToBeCreated.setBillerId(biller.getId());
            LOGGER.debug("about to create new charge {} ", chargeToBeCreated);

            Optional<Charge> foundCharge =
                    xBillerService.findChargeByBillerIdAndName(biller.getId(), chargeToBeCreated.getName().trim());

            if(foundCharge.isPresent()){
                LOGGER.debug("charge with the same name, already exists");

                RequestContext.getCurrentInstance().closeDialog(GenericModalNotification.builder()
                        .status(false)
                        .statusMessage("Charge with name " + chargeToBeCreated.getName() + " already exists" )
                        .build());
                return;
            }


            try{

                LOGGER.debug("about to create charge {} " ,  chargeToBeCreated);
                Optional<ChargeDto> createdCharge =
                        xBillerService.createCharge(chargeToBeCreated, currentUser());

                if(createdCharge.isPresent()){

                    RequestContext.getCurrentInstance().closeDialog(true);
                    RequestContext.getCurrentInstance().closeDialog(GenericModalNotification.builder()
                            .status(true)
                            .statusMessage("Successfully created the charge " + chargeToBeCreated.getName())
                            .build());


                }else  {
                    RequestContext.getCurrentInstance().closeDialog(GenericModalNotification.builder()
                            .status(false)
                            .statusMessage("Unable to create charge " + chargeToBeCreated.getName() + " at this meoment" )
                            .build());
                }
            }catch (Exception e){

                LOGGER.error(e.getMessage());
                RequestContext.getCurrentInstance().closeDialog(GenericModalNotification.builder()
                        .status(false)
                        .statusMessage("Unable to create charge " + chargeToBeCreated.getName() + " at this meoment" )
                        .build());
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
}
