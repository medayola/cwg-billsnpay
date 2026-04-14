package com.cwg.billsnpay.processor;

import com.cwg.billsnpay.domain.Biller;
import com.cwg.billsnpay.domain.xtras.ID;
import com.cwg.billsnpay.service.main.XSettlementService;
import org.apache.camel.Exchange;
import org.apache.camel.Processor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import javax.inject.Inject;
import java.time.ZonedDateTime;
import java.util.List;
/**
 * @author .: Chukwudum Ekwueme
 * @email ..: chidumekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @created : 01 24,2017 11:22 AM
 */

@Component
public class PlusOneSettlementDataSourceProcessor implements Processor {

    private Logger LOGGER = LoggerFactory.getLogger(PlusOneSettlementDataSourceProcessor.class);

    public static String HEADER_SETTLEMENT_DATE = "header.settlement.date";

    public static String HEADER_SETTLEMENT_BATCH_SIZE = "header.settlement.batch.size";

    public static String HEADER_SETTLEMENT_BATCH_ID = "header.settlement.batch.id";


    @Inject
    private XSettlementService xSettlementService;

    @Override
    public void process(Exchange exchange) throws Exception {


        ZonedDateTime settlementDate = ZonedDateTime.now().minusDays(1).withHour(23).withMinute(59).withSecond(59);
       // ZonedDateTime settlementDate = ZonedDateTime.parse("2017-01-24T22:52:00+01:00[Africa/Lagos]");

        LOGGER.debug("specified date to calculate is {} for today being {} ", settlementDate,
                ZonedDateTime.now());

        List<Biller> billerList = xSettlementService.getValidT1BillerCandidates();
        exchange.getIn().setHeader(HEADER_SETTLEMENT_DATE, settlementDate);
        exchange.getIn().setHeader(HEADER_SETTLEMENT_BATCH_SIZE, billerList.size());
        String batchId = ID.generateRandomCharacters(10);

        LOGGER.debug("generated batch is {} ", batchId);
        exchange.getIn().setHeader(HEADER_SETTLEMENT_BATCH_ID, batchId);


        LOGGER.debug("searching for all ");
        LOGGER.debug("finding all t plus one billers");
        exchange.getIn().setBody(billerList);

    }
}
