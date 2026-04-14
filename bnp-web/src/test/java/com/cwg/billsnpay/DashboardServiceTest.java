package com.cwg.billsnpay;

import com.cwg.billsnpay.dto.service.RevenueDashboardDto;
import org.junit.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * @author .: Chukwudum Ekwueme
 * @email ..: chidumekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @created : 5/30/17 1:39 PM
 */
public class DashboardServiceTest extends AbstractBaseTest {

    private static Logger LOGGER = LoggerFactory.getLogger(DashboardServiceTest.class);

    @Test
    public void test_generateDash() throws Exception{

        RevenueDashboardDto revenueDashboardDto =
                xDashboardService.generateDashboardData("Y", "S", "2016");

        LOGGER.debug("from {} ", gson.toJson(revenueDashboardDto));

    }
}
