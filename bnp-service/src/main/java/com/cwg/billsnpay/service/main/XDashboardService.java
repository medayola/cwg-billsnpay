package com.cwg.billsnpay.service.main;

import com.cwg.billsnpay.dto.service.RevenueDashboardDto;

/**
 * @author : Chukwudum Ekwueme
 * @email *: chidumekekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @date **: 3/1/18 2:31 PM
 * -------------------------------------------------------------
 */

public interface XDashboardService {


    RevenueDashboardDto generateDashboardData(String frequency, String filter, String customFilter) throws Exception;
}
