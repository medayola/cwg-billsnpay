package com.cwg.billsnpay.service.main.impl;

import com.cwg.billsnpay.domain.Biller;
import com.cwg.billsnpay.domain.xtras.AppConstant;
import com.cwg.billsnpay.dto.service.BillerTransactionCountDto;
import com.cwg.billsnpay.dto.service.RevenueDashboardDto;
import com.cwg.billsnpay.dto.service.RevenueDashboardRangeDto;
import com.cwg.billsnpay.service.gen.BillTransactionService;
import com.cwg.billsnpay.service.gen.BillerService;
import com.cwg.billsnpay.service.gen.BillerSettlementPaymentService;
import com.cwg.billsnpay.service.gen.PaymentService;
import com.cwg.billsnpay.service.main.XDashboardService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.inject.Inject;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalField;
import java.time.temporal.WeekFields;
import java.util.Calendar;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;

/**
 * @author : Chukwudum Ekwueme
 * @email *: chidumekekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @date **: 3/1/18 2:32 PM
 * -------------------------------------------------------------
 */

@Service
@Transactional
public class XDashboardServiceImpl implements XDashboardService {

    private static final Logger LOGGER = LoggerFactory.getLogger(XDashboardService.class);

    private static final String DAILY = "D";
    private static final String WEEKLY = "W";
    private static final String MONTHLY = "M";
    private static final String YEARLY = "Y";

    @Inject  private BillTransactionService billTransactionService;

    @Inject private PaymentService paymentService;
    @Inject private BillerService billerService;
    @Inject private BillerSettlementPaymentService billerSettlementPaymentService;



    @Override
    public RevenueDashboardDto generateDashboardData(String frequency, String filter, String customFilter)
    throws Exception{


        LOGGER.debug("about to generate dashboard with the following requests frequency : {} , filter : {}  , " +
                "customFilter : {}", frequency, filter, customFilter);

        RevenueDashboardRangeDto generatedDateRange = generateDateRange(frequency, filter, customFilter);

        LOGGER.debug("generated date range is from {} to {} ",
                AppConstant.dateFormat.format(generatedDateRange.getStartDate()),
                AppConstant.dateFormat.format(generatedDateRange.getEndDate()));

        //calculate total bills sent out during that period
        int totalBillsSentOut = billTransactionService.getRepository().getBillsCreatedInRange(generatedDateRange.getStartDate(),
                generatedDateRange.getEndDate());


       List<Biller> foundations  = billerService.getRepository().findBillerByType(AppConstant.BillerType.NGO);
        BigDecimal donationsPaid = paymentService.getRepository().getSumPaymentsMadeToBillersInRange(foundations,
                generatedDateRange.getStartDate(), generatedDateRange.getEndDate());

        int totalNumberOfBillsPaid = paymentService.getRepository()
                .getNumberOfBillsPaidInRange(generatedDateRange.getStartDate(), generatedDateRange.getEndDate());


        int numberOfBillersCreatedasAtTime = billerService.getRepository()
                .getNumberOfBillersCreatedBefore(generatedDateRange.getEndDate());

        BigDecimal calculatedEarnings = billerSettlementPaymentService.getRepository()
                .getTotalEarningsWithinRange(generatedDateRange.getStartDate(), generatedDateRange.getEndDate());

        List<BillerTransactionCountDto> transactionCountDtos =
                paymentService.getRepository().getPaymentsByTranCount(generatedDateRange.getStartDate(),
                generatedDateRange.getEndDate(), new PageRequest(0,1));


        calculatedEarnings = (calculatedEarnings == null) ? calculatedEarnings = new BigDecimal(0) : calculatedEarnings;

        LOGGER.debug("calculated earnings {} ", calculatedEarnings);

        String topBillerName = (transactionCountDtos.size() > 0) ? transactionCountDtos.get(0).getBillerName() : "N/A";

        LinkedHashMap<String, BigDecimal> graphData = new LinkedHashMap<>();

        //check for data that past the last three months


        for(int i = 0; i < 3 ; i++){

            ZonedDateTime currentStartTime = generatedDateRange.getStartDate(),
                    currentEndTime = generatedDateRange.getEndDate();
            DateTimeFormatter formatter;

            String key = "";

            if(DAILY.equalsIgnoreCase(frequency)){


                currentStartTime = currentStartTime.minusDays(i);
                currentEndTime = currentEndTime.minusDays(i);

                formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");
                key = formatter.format(currentStartTime);

            }else if(WEEKLY.equalsIgnoreCase(frequency)){

                currentStartTime = currentStartTime.minusWeeks(i);
                currentEndTime = currentEndTime.minusWeeks(i);

                formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");
                key = formatter.format(currentStartTime) + " to " + formatter.format(currentEndTime) ;


            }else if(MONTHLY.equalsIgnoreCase(frequency)){

                currentStartTime = currentStartTime.minusMonths(i);
                currentEndTime = currentEndTime.minusMonths(i);

                formatter = DateTimeFormatter.ofPattern("MMM yyyy");
                key = formatter.format(currentStartTime);


            }else if(YEARLY.equalsIgnoreCase(frequency)){

                currentStartTime = currentStartTime.minusYears(i);
                currentEndTime = currentEndTime.minusYears(i);

                formatter = DateTimeFormatter.ofPattern("yyyy");
                key = formatter.format(currentStartTime);
            }

            BigDecimal earningsWithinRange = billerSettlementPaymentService.getRepository()
                    .getTotalEarningsWithinRange(currentStartTime, currentEndTime);

            earningsWithinRange = (earningsWithinRange == null)? new BigDecimal(0) : earningsWithinRange;

            graphData.put(key,earningsWithinRange);

        }



        return RevenueDashboardDto.builder()
                .totalBillsSentOut(totalBillsSentOut)
                .totalDonationsMade((donationsPaid == null) ? new BigDecimal(0) : donationsPaid)
                .totalNumberOfBillsPaid(totalNumberOfBillsPaid)
                .totalNumberOfBillers(numberOfBillersCreatedasAtTime)
                .totalRevenueMade(calculatedEarnings)
                .topBiller(topBillerName)
                .graphData(graphData)
                //.graphTitle()
                .build();
    }

    private RevenueDashboardRangeDto generateDateRange(String frequency, String filter, String customFilter) throws Exception{

        ZonedDateTime startDate = ZonedDateTime.now(), endDate = startDate.minusDays(1);

        //calculates for daily
        if(DAILY.equalsIgnoreCase(frequency)){


            if ("L".equalsIgnoreCase(filter)){

                startDate = ZonedDateTime.now().minusDays(1);

            }else if("T".equalsIgnoreCase(filter)){

                startDate = ZonedDateTime.now();

            }else if("S".equalsIgnoreCase(filter)){

                startDate = ZonedDateTime.parse(customFilter + "T00:00:00+01:00[Africa/Lagos]");
            }

            startDate = startDate.withMinute(0).withHour(0).withSecond(0);
            endDate = startDate.withMinute(59).withHour(23).withSecond(59);

            //calculates for month
        }else if(MONTHLY.equalsIgnoreCase(frequency)){

            if("T".equalsIgnoreCase(filter)){

                startDate = ZonedDateTime.now();

            }else if("L".equalsIgnoreCase(filter)){

                startDate = ZonedDateTime.now().minusMonths(1);

            }else if("S".equalsIgnoreCase(filter)){

                startDate = ZonedDateTime.parse(customFilter + "-01T00:00:00+01:00[Africa/Lagos]");
            }

            startDate = startDate.withDayOfMonth(1).withMinute(0).withHour(0).withSecond(0);

            //end of month calculation
            endDate = startDate.plusMonths(1).minusDays(1)
                    .withMinute(59).withHour(23).withSecond(59);


            //calculate week
        }else if(WEEKLY.equalsIgnoreCase(frequency)){

            if("T".equalsIgnoreCase(filter)){

                LocalDate now = LocalDate.now();
                TemporalField fieldUS = WeekFields.of(Locale.US).dayOfWeek();
                now = now.with(fieldUS, 1);
                //this should be a sunday
                startDate = now.atStartOfDay(ZoneOffset.UTC);

            }else if("L".equalsIgnoreCase(filter)){

                LocalDate now = LocalDate.now();
                TemporalField fieldUS = WeekFields.of(Locale.US).dayOfWeek();
                now = now.with(fieldUS, 1);
                //this should be a sunday
                startDate = now.atStartOfDay(ZoneOffset.UTC).minusWeeks(1);

            }else if("S".equalsIgnoreCase(filter)){

                String passedQuery = customFilter;
                String year = passedQuery.substring(0, 4);
                String weekNumber = passedQuery.substring(passedQuery.indexOf('W')+1, passedQuery.length());

                Calendar cal = Calendar.getInstance();
                cal.set(Calendar.WEEK_OF_YEAR, Integer.valueOf(weekNumber));
                cal.set(Calendar.YEAR, Integer.valueOf(year));
                cal.set(Calendar.DAY_OF_WEEK, Calendar.SUNDAY);

                startDate = ZonedDateTime.ofInstant( cal.getTime().toInstant(),
                        ZoneId.systemDefault());
            }

            startDate = startDate.withMinute(0).withHour(0).withSecond(0);

            //end of week calculation
            endDate = startDate.plusWeeks(1).minusDays(1)
                    .withMinute(59).withHour(23).withSecond(59);

        }else if(YEARLY.equalsIgnoreCase(frequency)){

            if("T".equalsIgnoreCase(filter)) {

                startDate = ZonedDateTime.now().withDayOfYear(1);

            }else if("L".equalsIgnoreCase(filter)){

                startDate = ZonedDateTime.now().minusYears(1).withDayOfYear(1);

            }else if("S".equalsIgnoreCase(filter)){

                startDate = ZonedDateTime.parse(customFilter + "-01-01T00:00:00+01:00[Africa/Lagos]");
            }

            startDate = startDate.withMinute(0).withHour(0).withSecond(0);

            endDate = startDate.plusYears(1).minusDays(1)
                    .withMinute(59).withHour(23).withSecond(59);


        }

        return RevenueDashboardRangeDto.builder()
                .startDate(startDate).endDate(endDate).build();
    }




}
