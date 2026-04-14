package com.cwg.billsnpay.service.main.impl;

import com.cwg.billsnpay.domain.OfflineServiceNotificationJob;
import com.cwg.billsnpay.domain.xtras.AppConstant;
import com.cwg.billsnpay.service.gen.OfflineServiceNotificationJobService;
import com.cwg.billsnpay.service.main.XOfflineServiceNotificationJobService;
import com.cwg.billsnpay.service.main.XUserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import javax.inject.Inject;
import java.util.Optional;


/**
 * @author : Chukwudum Ekwueme
 * @email *: chidumekekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @date **: 11/17/17 11:10 AM
 * -------------------------------------------------------------
 */

@Service
public class XOfflineServiceNotificationJobServiceImpl implements XOfflineServiceNotificationJobService {

    private static Logger LOGGER = LoggerFactory.getLogger(XOfflineServiceNotificationJobServiceImpl.class);


    @Inject
    private OfflineServiceNotificationJobService offlineServiceNotificationJobService;

    @Inject
    private XUserService xUserService;


    @Override
    public Optional<OfflineServiceNotificationJob> createOfflineServiceNotificationJob(com.cwg.billsnpay.domain.Service service) {

        LOGGER.debug("check if a job already exits ");
        Optional<OfflineServiceNotificationJob> existingJob =
                offlineServiceNotificationJobService.getRepository().findByService(service);

        if(!existingJob.isPresent()){

            LOGGER.debug("about creating tracker");

            OfflineServiceNotificationJob createdTracker =
                    offlineServiceNotificationJobService.saveNew(OfflineServiceNotificationJob.builder()
                            .service(service).status(AppConstant.NEW_ENTITY).build(), xUserService.getSystemAsCurrentLoggedInUser());

            LOGGER.debug("finished creating tracker {} ", createdTracker.getId());
            return Optional.of(createdTracker);


        }else{

            LOGGER.debug("job already exists, ignoring second request");

        }

        return Optional.empty();
    }
}
