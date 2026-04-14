package com.cwg.billsnpay.web.controller;

import com.cwg.billsnpay.domain.UserDonorPledge;
import com.cwg.billsnpay.dto.domain.UserDonorPledgeDto;
import com.cwg.billsnpay.service.gen.UserDonorPledgeService;
import com.cwg.billsnpay.service.main.XBillTransactionService;
import lombok.Getter;
import lombok.Setter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import javax.inject.Inject;
import java.util.List;
import java.util.Optional;

/**
 * @author .: Chukwudum Ekwueme
 * @email ..: chidumekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @created : 03 01,2017 10:50 AM
 */

@Component
@Scope("view")
public class RecurrentDonationController extends AbstractBaseBackingBean {


    private static Logger LOGGER = LoggerFactory.getLogger(RecurrentDonationController.class);

    @Inject
    private XBillTransactionService xBillTransactionService;

    @Inject private UserDonorPledgeService userDonorPledgeService;

    @Getter@Setter
    private UserDonorPledgeDto selectedPledge;

    @Getter@Setter
    private List<UserDonorPledgeDto> userDonorPledges;


    public void selectPledge(UserDonorPledgeDto userDonorPledge){

        LOGGER.debug("selected pledge is {} ", userDonorPledge.getId());
        selectedPledge = userDonorPledge;
        LOGGER.debug("finished selecting pledge");
    }

    public void cancelPledge(){
        LOGGER.debug("about to cancel selected pledge");

        if(selectedPledge != null){
            try{
                Optional<UserDonorPledge> deletedPledge =
                        xBillTransactionService.withdrawPledge(selectedPledge.getId(), currentUser());
                //update the current list

                if(deletedPledge.isPresent()){
                    userDonorPledges =
                            (List<UserDonorPledgeDto>)userDonorPledgeService
                                    .entities2DTOs(userDonorPledgeService.getRepository()
                                            .findPledgesByUserId(currentUser().getCurrentUserId()));

                    LOGGER.debug("finished updating the current pledge list");

                    addSuccessMessage("pledge withdrawn successfully");

                }else {

                    addErrorMessage("Unable to withdraw pledge at the moment");

                }

            }catch (Exception e){

                LOGGER.error(e.getMessage());
                addErrorMessage("unable to cancel selected pledge at the moment");
            }

        }else{
            addErrorMessage("unable to cancel selected pledge at the moment");
        }
    }


    public void initController(){
        LOGGER.debug("about to init controller");

        LOGGER.debug("about to find all user current pledges");

        try{
            userDonorPledges =
                    (List<UserDonorPledgeDto>)userDonorPledgeService.entities2DTOs(userDonorPledgeService.getRepository().findPledgesByUserId(currentUser().getCurrentUserId()));

        }catch (Exception e){

            LOGGER.error(e.getMessage());
        }

    }
}
