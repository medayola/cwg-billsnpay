package com.cwg.billsnpay.aggregator;

import com.cwg.billsnpay.dto.BillerSettlementJobWrapper;
import org.apache.camel.Exchange;
import org.apache.camel.processor.aggregate.AggregationStrategy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.ArrayList;

/**
 * @author .: Chukwudum Ekwueme
 * @email ..: chidumekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @created : 01 24,2017 12:13 PM
 */
@Component
public class TPlusOneProcessorAggregator implements AggregationStrategy {

    private static Logger LOGGER = LoggerFactory.getLogger(TPlusOneProcessorAggregator.class);

    @Override
    public Exchange aggregate(Exchange oldExchange, Exchange newExchange) {

        LOGGER.debug("about aggregating " +
                "the tplusone jobs");

        BillerSettlementJobWrapper newResult = newExchange.getIn()
                .getBody(BillerSettlementJobWrapper.class);

        LOGGER.debug("this is the aggregated wrapper {} " , newResult);

        ArrayList<BillerSettlementJobWrapper> list = null;
        if (oldExchange == null) {

            list = new ArrayList<>();
            list.add(newResult);
            newExchange.getIn().setBody(list);
            return newExchange;
        }
        else {
            list = oldExchange.getIn().getBody(ArrayList.class);
            list.add(newResult);
            return oldExchange;
        }

    }
}
