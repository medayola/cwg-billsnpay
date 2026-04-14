package com.cwg.billsnpay.web.api;

import com.cwg.billsnpay.domain.Bill;
import com.cwg.billsnpay.domain.Biller;
import com.cwg.billsnpay.domain.xtras.AppConstant;
import com.cwg.billsnpay.dto.api.ApiDonationTarget;
import com.cwg.billsnpay.dto.api.ApiRegisteredNgo;
import com.cwg.billsnpay.service.gen.BillService;
import com.cwg.billsnpay.service.gen.BillerService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.web.HttpMessageConverters;
import org.springframework.context.annotation.Bean;
import org.springframework.data.repository.query.Param;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.AbstractJsonpResponseBodyAdvice;

import javax.inject.Inject;
import javax.validation.Valid;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * @author .: Chukwudum Ekwueme
 * @email ..: chidumekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @created : 4/18/17 9:59 AM
 */

@RestController
@RequestMapping("/api/donation")
public class DonateButtonApiController {

    @Inject
    private BillerService billerService;

    @Inject
    private BillService billService;

    private static Logger LOGGER = LoggerFactory.getLogger(DonateButtonApiController.class);

    private ApiRegisteredNgo biller2RegisteredNgo(Biller biller) {
        return ApiRegisteredNgo.builder()
                .id(biller.getId())
                .name(biller.getName())
                .build();
    }



    @RequestMapping("/get.registered.ngos")
    public List<ApiRegisteredNgo> getRegisteredNgos(){

      LOGGER.debug("about to find all registered ngos");

      List<Biller> foundList = billerService.getRepository()
                .findBillerByType(AppConstant.BillerType.NGO);
      LOGGER.debug("finished finding all registered ngos");

       return foundList.stream().map(this::biller2RegisteredNgo).collect(Collectors.toList());
    }

    @ControllerAdvice
    static class JsonpAdvice extends AbstractJsonpResponseBodyAdvice {
        public JsonpAdvice() {
            super("callback");
        }
    }

    @Bean
    public HttpMessageConverters customConverters() {
        return new HttpMessageConverters(false, Collections.<HttpMessageConverter<?>>singleton(new MappingJackson2HttpMessageConverter()));
    }


    @RequestMapping("get.donation.target.by.id")
    public ApiDonationTarget getDonationTargetById(@Valid @Param("targetId") String targetId){

        LOGGER.debug("about to find bill with id {} ", targetId);
       Optional<Bill> bill =
               billService.findByID(targetId);

        if(bill.isPresent()){
            LOGGER.debug("found target {} ", targetId);
            return  ApiDonationTarget.builder()
                    .name(bill.get().getName())
                    .description(bill.get().getDescription())
                    .id(bill.get().getId())
                    .build();
        }

        return null;
    }

    @RequestMapping("get.donation.targets.by.biller")
    public List<ApiDonationTarget> getDonationTargetsByNgo(@Valid @Param("billerId") String billerId){

        LOGGER.debug("searching for the following target {} ", billerId);
        List<ApiDonationTarget> foundDonationTargets = new ArrayList<>();
        Optional<Biller> foundBiller = billerService
                .findByID(billerId);

        if(!foundBiller.isPresent()) {
            LOGGER.error("Invalid biller id {} ", billerId);
            return foundDonationTargets;
        }

        Optional<List<Bill>> bills  =
                billService.getRepository()
                        .findBillByBillerId(foundBiller.get().getId());

        LOGGER.debug("searched biller id {} found {}", billerId, bills.get().size());

        foundDonationTargets.addAll(bills.get().stream().map(bill -> ApiDonationTarget.builder()
                .name(bill.getName())
                .description(bill.getDescription())
                .id(bill.getId())
                .build()).collect(Collectors.toList()));

        return foundDonationTargets;

    }

}
