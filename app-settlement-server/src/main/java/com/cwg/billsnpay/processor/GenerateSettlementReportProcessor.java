package com.cwg.billsnpay.processor;

import com.cwg.billsnpay.domain.AppUser;
import com.cwg.billsnpay.domain.xtras.AppConstant;
import com.cwg.billsnpay.dto.service.SettlementReportDto;
import com.cwg.billsnpay.dto.service.XGenericMailDto;
import com.cwg.billsnpay.service.main.XNotificationService;
import com.cwg.billsnpay.service.main.XSettlementService;
import com.cwg.billsnpay.service.main.XUserService;
import org.apache.camel.Exchange;
import org.apache.camel.Processor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import javax.inject.Inject;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * @author .: Chukwudum Ekwueme
 * @email ..: chidumekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @created : 01 25,2017 11:07 AM
 */

@Component
public class GenerateSettlementReportProcessor implements Processor {

    private Logger LOGGER = LoggerFactory.getLogger(GenerateSettlementReportProcessor.class);

    @Inject
    private XNotificationService xNotificationService;

    @Inject
    private XUserService xUserService;

    @Inject
    private XSettlementService xSettlementService;

    @Override
    public void process(Exchange exchange) throws Exception {

        LOGGER.debug("about to generate settlement report");

        ZonedDateTime settlementDate = exchange.getIn().getHeader(PlusOneSettlementDataSourceProcessor
                .HEADER_SETTLEMENT_DATE, ZonedDateTime.class);

        LOGGER.debug("settlement date is {} ", settlementDate);

        Optional<SettlementReportDto> settlementReportDtoOptional = xSettlementService
                .generateSettlementReport(AppConstant.SettlementStatus.OPEN);

        ArrayList<XGenericMailDto> mails  = new ArrayList<>();

        List<AppUser> foundUsers = xUserService.findUsersWithRole(AppConstant.RoleConstant
                .ROLE_RECEIVE_SETTLEMENT_REPORT_VIA_EMAIL);


            LOGGER.debug("find a total of {} users ", foundUsers.size());

            for(AppUser user : foundUsers){

                try{

                    List<String> mailRecipient = new ArrayList<>();
                    mailRecipient.add(user.getEmail());
                    //   mailRecipient.add("fatimah.alayaki@cwg-plc.com");

                    DateTimeFormatter format = DateTimeFormatter
                            .ofPattern("MMM d yyyy");

                    //hardcoded email notification
                    Map<String, Object> extraObject = new HashMap<>();
                    extraObject.put("firstName",user.getAppUserDetail().getFirstName());
                    extraObject.put("settlementDate", settlementDate.format(format));

                    AppConstant.NotificationTemplateType notificationTypeTemplate =
                            AppConstant.NotificationTemplateType.SYSTEM_EMPTY_SETTLEMENT_REPORT;

                    if(settlementReportDtoOptional.isPresent()){
                        extraObject.put("summary", settlementReportDtoOptional.get().getBillerSettlementSummaryDtos());
                        extraObject.put("transactionDetails", settlementReportDtoOptional.get().getBillerSettlementReportDetailsDtos());
                        notificationTypeTemplate = AppConstant.NotificationTemplateType.SYSTEM_SETTLEMENT_REPORT;
                    }

                    XGenericMailDto xGenericMailDto = XGenericMailDto.builder()
                            .messageId("ebpp")
                            .countryId("")
                            .emailBody("Dear Customer, ")
                            .emailSubject("Settlement Report")
                            .emailRecipients(mailRecipient)
                            .extraObject(extraObject)
                            .notificationTemplateType(notificationTypeTemplate)
                            .build();

                    mails.add(xGenericMailDto);


                }catch (Exception e){
                    LOGGER.error(e.getMessage());
                }

            }

            LOGGER.debug("about to send mail notification");
            xNotificationService.sendMail(mails);


    }
}
