package com.app.base.notificationmanager.route.processor;

import com.cwg.billsnpay.domain.UserDonorPledge;
import com.cwg.billsnpay.domain.xtras.AppConstant;
import com.cwg.billsnpay.dto.service.UploadedBillTemplateDto;
import com.cwg.billsnpay.dto.service.UploadedFileRowDto;
import com.cwg.billsnpay.service.gen.UserDonorPledgeService;
import com.cwg.billsnpay.service.main.XBillTransactionService;
import com.cwg.billsnpay.service.main.XUserService;
import org.apache.camel.Exchange;
import org.apache.camel.Processor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import javax.inject.Inject;
import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;

/**
 * @author .: Chukwudum Ekwueme
 * @email ..: chidumekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @created : 02 28,2017 4:45 PM
 */
@Component
public class ScheduledDonationProcessor implements Processor {

    private static Logger LOGGER = LoggerFactory.getLogger(ScheduledDonationProcessor.class);

    private int NUMBER_PER_BATCH = 400;

    @Inject
    private UserDonorPledgeService userDonorPledgeService;

    @Inject
    private XBillTransactionService xBillTransactionService;

    @Inject
    private XUserService xUserService;

    @Override
    public void process(Exchange exchange) throws Exception {

        LOGGER.debug("about to find all scheduled donations per user in the system ");

        int page = 0;

        while(true){

            //get the pages in batches of 400
            Pageable pageable = new PageRequest(page , NUMBER_PER_BATCH);

            Page<UserDonorPledge> data =
                    userDonorPledgeService.getRepository().getPendingPledges(pageable);

            LOGGER.debug("total found is {} ", data.getNumberOfElements());

            List<UserDonorPledge> pledgeList = data.getContent();

            for(UserDonorPledge userDonorPledge : pledgeList){

                try{

                    SimpleDateFormat dateFormat = new SimpleDateFormat("dd/mm/yyyy");

                    HashMap<String, BigDecimal> dynamicBillItems = new HashMap<>();
                    dynamicBillItems.put(AppConstant.AMOUNT, userDonorPledge.getAmount());
                    //create a new bill transaction for the pledge
                    List<UploadedFileRowDto> uploadedFileRowDtos = new ArrayList<>();

                    String nameOnInvoice = userDonorPledge.getAppUser().getAppUserDetail().getFirstName() +
                            " " + userDonorPledge.getAppUser().getAppUserDetail().getLastName();

                    if(nameOnInvoice.trim().equals("")){
                        nameOnInvoice   = userDonorPledge.getAppUser().getEmail();
                    }

                    uploadedFileRowDtos.add(UploadedFileRowDto.builder()
                            .billDueDate(dateFormat.format(new Date()))
                            .billEndDate(dateFormat.format(new Date()))
                            .billStartDate(dateFormat.format(new Date()))
                            .dynamicBillItems(dynamicBillItems)
                            .email(userDonorPledge.getAppUser().getEmail())
                            .memberAddress("")
                            .memberFirstName(userDonorPledge.getAppUser().getAppUserDetail().getFirstName())
                            .memberLastName(userDonorPledge.getAppUser().getAppUserDetail().getLastName())
                            .memberRegistrationNumber(null)
                            .userDonorPledgeId(userDonorPledge.getId())
                            .nameToAppearOnInvoice(nameOnInvoice)
                            .phoneNumber(userDonorPledge.getAppUser().getAppUserDetail().getPhoneNumber())
                            .phoneNumberValid(true)
                            .build());


                    UploadedBillTemplateDto templateDto =
                            UploadedBillTemplateDto
                                    .builder()
                                    .bill(userDonorPledge.getBill())
                                    .errorCount(0)
                                    .fileUploadValid(true)
                                    .uploadedBillTrnxCount(1)
                                    .uploadedFileRowDtos(uploadedFileRowDtos).build();

                    LOGGER.debug("about uploading scheduled bills");
                    //upload transactions using the existing bill upload api
                    xBillTransactionService.uploadBillTransactions(templateDto, null,
                            xUserService.getSystemAsCurrentLoggedInUser());


                    LOGGER.debug("calculate the next date and update record");
                    ZonedDateTime nextSchdule = ZonedDateTime.now().plusMonths(1);

                    if(AppConstant.Frequency.YEARLY.equals(userDonorPledge.getScheduleFrequency())){

                        nextSchdule = ZonedDateTime.now().plusYears(1);
                    }
                    userDonorPledge.setNextGenerateDate(nextSchdule);
                    userDonorPledge.setLastGeneratedDate(ZonedDateTime.now());
                    userDonorPledge.setNumberOfPaymentsMade(userDonorPledge.getNumberOfPaymentsMade() + 1);

                    if(userDonorPledge.getNumberOfPaymentsMade() >= userDonorPledge.getNumberOfPaymentsPledged()){

                        LOGGER.debug("payments exhausted will terminate");

                        userDonorPledge.setStatus('F');

                        userDonorPledgeService.saveUpdate(userDonorPledge,
                                xUserService.getSystemAsCurrentLoggedInUser());

                    }else{

                        userDonorPledgeService.saveUpdate(userDonorPledge,
                                xUserService.getSystemAsCurrentLoggedInUser());
                        LOGGER.debug("finished generating the next schedule and saving moving on to the new record");

                    }
                }catch (Exception e){
                    LOGGER.error(e.getMessage());
                }

              }

            if(data.hasNext()){
                page ++;
            }else break;
        }



    }
}
