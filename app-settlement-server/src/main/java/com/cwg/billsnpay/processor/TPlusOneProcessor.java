package com.cwg.billsnpay.processor;

import com.cwg.billsnpay.dto.BillerSettlementJobWrapper;
import com.cwg.billsnpay.service.main.XSettlementService;
import org.apache.camel.Exchange;
import org.apache.camel.Processor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import javax.inject.Inject;

/**
 * @author .: Chukwudum Ekwueme
 * @email ..: chidumekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @created : 01 24,2017 11:49 AM
 */

@Component
public class TPlusOneProcessor implements Processor {

    private static Logger LOGGER = LoggerFactory.getLogger(TPlusOneProcessor.class);

    @Inject
    private XSettlementService xSettlementService;


    @Override
    public void process(Exchange exchange) throws Exception {

        BillerSettlementJobWrapper settlementJobWrapper =
                exchange.getIn().getBody(BillerSettlementJobWrapper.class);

        LOGGER.debug("about to handle settlement {}  ", settlementJobWrapper);


        //set the settlement date as a header
        exchange.getOut().setHeader(PlusOneSettlementDataSourceProcessor.HEADER_SETTLEMENT_DATE,
                        settlementJobWrapper.getSettlementDate());

        xSettlementService.generateBillerSettlementRecord(settlementJobWrapper.getBiller(),
                settlementJobWrapper.getSettlementDate());

        exchange.getOut().setHeader(PlusOneSettlementDataSourceProcessor.HEADER_SETTLEMENT_BATCH_ID,
                settlementJobWrapper.getBatchId());

        exchange.getOut().setHeader(PlusOneSettlementDataSourceProcessor.HEADER_SETTLEMENT_BATCH_SIZE,
                settlementJobWrapper.getBatchSize());

        exchange.getIn().setHeader(PlusOneSettlementDataSourceProcessor.HEADER_SETTLEMENT_BATCH_ID,
                settlementJobWrapper.getBatchId());

        exchange.getIn().setHeader(PlusOneSettlementDataSourceProcessor.HEADER_SETTLEMENT_BATCH_SIZE,
                settlementJobWrapper.getBatchSize());

        exchange.getIn().setBody(settlementJobWrapper);
        exchange.getOut().setBody(settlementJobWrapper);

        LOGGER.debug("finished creating settlement job");
    }
}
