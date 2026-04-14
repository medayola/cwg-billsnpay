package com.cwg.billsnpay.route;

import com.cwg.billsnpay.aggregator.TPlusOneProcessorAggregator;
import com.cwg.billsnpay.processor.GenerateSettlementReportProcessor;
import com.cwg.billsnpay.processor.PlusOneSettlementDataSourceProcessor;
import com.cwg.billsnpay.processor.PreQueuePersistProcessor;
import com.cwg.billsnpay.processor.TPlusOneProcessor;
import com.cwg.billsnpay.route.base.AbstractRouteBuilder;
import org.apache.camel.LoggingLevel;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.inject.Inject;
/**
 * @author .: Chukwudum Ekwueme
 * @email ..: chidumekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @created : 01 24,2017 11:09 AM
 */
@Component
public class SettlementRouteBuilder extends AbstractRouteBuilder {


    private static final Logger LOGGER = LoggerFactory.getLogger(SettlementRouteBuilder.class);

    @Value("${cron.settlement.tplusOne}")
    private String tplusOneCron;

    @Inject
    private PlusOneSettlementDataSourceProcessor plusOneSettlementDataSourceProcessor;

    @Inject
    private PreQueuePersistProcessor preQueuePersistProcessor;

    @Inject
    private TPlusOneProcessorAggregator tPlusOneProcessorAggregator;

    @Inject
    private GenerateSettlementReportProcessor generateSettlementReportProcessor;

    private static String SEDA_START_SETTLEMENT_RUN = "seda:start.settlement.run";

    @Inject
    private TPlusOneProcessor tPlusOneProcessor;

    private static String SEDA_SEND_SETTLEMENT_REPORT_NOTIFICATION = "seda:send.batch.completion.notification";

    @Override
    public void configure() throws Exception {

        //1.get all tplus one billers and send them to a queue
        from("quartz2://billsnpay/tPlusOneSettlementJob?cron="+tplusOneCron)
       // from("netty4:tcp://localhost:9797?textline=true")
                .routeId("t.plus.one.route.start")
                .wireTap(SEDA_START_SETTLEMENT_RUN)
                .end();

        from("netty4:tcp://localhost:9797?textline=true")
                .routeId("manual.settlement.report")
                    .wireTap(SEDA_START_SETTLEMENT_RUN)
                        .end();

        from(SEDA_START_SETTLEMENT_RUN)
                .process(plusOneSettlementDataSourceProcessor)
                .split(body())
                .process(preQueuePersistProcessor)
                //save in a queue to break the process and enable async for faster response time
                .to(T_PLUS_ONE_JOB_QUEUE).end();

//process job to to send plus one job
        from(T_PLUS_ONE_JOB_QUEUE)
                .routeId("t.plus.one.process")
                        .process(tPlusOneProcessor)
                //aggregate to know when the processor has processed everything in batch
                .aggregate(header(PlusOneSettlementDataSourceProcessor.HEADER_SETTLEMENT_BATCH_ID),
                                     tPlusOneProcessorAggregator)
                                                .completionSize(
                                                        header(PlusOneSettlementDataSourceProcessor
                                                                .HEADER_SETTLEMENT_BATCH_SIZE))
                                                                        .wireTap(SEDA_SEND_SETTLEMENT_REPORT_NOTIFICATION)
                                                                                .end();


        from(SEDA_SEND_SETTLEMENT_REPORT_NOTIFICATION)
                .routeId("generate-send-settlement-report-route")
                            .process(generateSettlementReportProcessor)
                                    .log(LoggingLevel.DEBUG, "finished sending generated settlement report alert");

    }
}
