package com.cwg.billsnpay.processor;

import com.cwg.billsnpay.domain.Biller;
import com.cwg.billsnpay.dto.BillerSettlementJobWrapper;
import org.apache.camel.Exchange;
import org.apache.camel.Processor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.time.ZonedDateTime;

/**
 * @author .: Chukwudum Ekwueme
 * @email ..: chidumekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @created : 01 24,2017 12:01 PM
 */

@Component
public class PreQueuePersistProcessor implements Processor{

    private static Logger LOGGER = LoggerFactory.getLogger(PreQueuePersistProcessor.class);


    @Override
    public void process(Exchange exchange) throws Exception {

        LOGGER.debug("running pre queue persist tasks to create wrapper object");

        BillerSettlementJobWrapper billerSettlementJobWrapper =
                BillerSettlementJobWrapper
                .builder()
                .biller(exchange.getIn().getBody(Biller.class))
                .settlementDate(exchange.getIn().getHeader(PlusOneSettlementDataSourceProcessor.HEADER_SETTLEMENT_DATE, ZonedDateTime.class))
                .batchSize(exchange.getIn().getHeader(PlusOneSettlementDataSourceProcessor.HEADER_SETTLEMENT_BATCH_SIZE,Integer.class))
                .batchId(exchange.getIn().getHeader(PlusOneSettlementDataSourceProcessor.HEADER_SETTLEMENT_BATCH_ID, String.class))
                .build();

        LOGGER.debug("finished building the wrapper object {} ", billerSettlementJobWrapper);

        exchange.getOut().setBody(billerSettlementJobWrapper);


    }
}
