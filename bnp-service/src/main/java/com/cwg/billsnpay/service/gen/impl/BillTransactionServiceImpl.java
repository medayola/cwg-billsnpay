package com.cwg.billsnpay.service.gen.impl;

import com.cwg.billsnpay.domain.BillTransaction;
import com.cwg.billsnpay.dto.domain.BillTransactionDto;
import com.cwg.billsnpay.repository.BillTransactionRepository;
import com.cwg.billsnpay.service.gen.BillTransactionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.inject.Inject;
import java.util.ArrayList;
import java.util.Collection;
import java.util.stream.Collectors;

/**
 * @author : Clement Nosariemen Ojo
 * @email *: clement.ojo@live.com, clement.ojo@cwlgroup.com
 * @date **: Nov 26, 2016 9:54:25 AM
 * -------------------------------------------------------------
 */
@Service
@Transactional
public class BillTransactionServiceImpl extends AbstractServiceImpl<BillTransaction, String> implements BillTransactionService{

    private static final Logger LOGGER = LoggerFactory.getLogger(BillTransactionServiceImpl.class);

    @Inject
    private BillTransactionRepository repository;

    @Inject
    private UserDetailsService userDetailsService;

    public BillTransactionServiceImpl() {
        super(BillTransaction.class);
    }

    @Override
    public BillTransactionRepository getRepository() {
        return repository;
    }

    public BillTransaction findByIDWithRef(String id) {
        return repository.findOne(id);
    }

    /******************************
    * Queries and special methods ***************
    **************************************************************************/
    @Override
    public BillTransaction getNewWithDefaults() {
        return new BillTransaction();
    }

    @Override
    public BillTransactionDto entity2DTO(BillTransaction entity) {

        BillTransactionDto dto
                = BillTransactionDto
                .builder()

                .currencyId(entity.getTransactionCurrency().getId())
                .currencySymbol(entity.getTransactionCurrencySymbol())

            .id(entity.getId())
                            .billId(entity.getBill().getId())
                    .paymentStatusId(entity.getPaymentStatus().getId())
                    .appUserId(entity.getAppUser().getId())

                .billName((entity.getCustomBillHeader() != null) ? entity.getCustomBillHeader() : entity.getBill().getName())
        
            .dynamicBillItems(entity.getDynamicBillItems())
        
            .dueDate(entity.getDueDate())
        
            .expiredDate(entity.getExpiredDate())
        
            .billReference(entity.getBillReference())

                //the created date is the issue date in this instance
            .issueDate(entity.getCreatedDate())
        
            .amountPayable(entity.getAmountPayable())
            .memberUniqueNumber(entity.getMemberUniqueNumber())
        
            .nameOnReciept(entity.getNameOnReciept())
            .memberEmail(entity.getAppUser().getEmail())
                //.memberPhoneNumber(entity.getAppUser().getAppUserDetail().getPhoneNumber())
        
            .billItemUuid(entity.getBillItemUuid())

                .paymentStatus(entity.getPaymentStatus().getType())
                //get middleware transaction status.
           .externalServiceResponseStatus((entity.getExternalServiceResponseStatus() == null) ? false :
                   entity.getExternalServiceResponseStatus())

                .externalServiceRequestFlag((entity.getExternalServiceRequestFlag() == null) ? false : entity.getExternalServiceRequestFlag())

                .externalServiceResponseMessage(entity.getExternalServiceResponseMessage())

                .build();

        if(entity.getAppUser().getAppUserDetail() != null){

            dto.setMemberPhoneNumber(entity.getAppUser().getAppUserDetail().getPhoneNumber());
        }




        return dto;

    }

    @Override
    public Collection<BillTransactionDto> entities2DTOs(Collection<BillTransaction> entities) {
        Collection<BillTransactionDto> dtos =
                    entities.stream().map(this::entity2DTO)
                            .collect(Collectors.toCollection(ArrayList::new));
        return dtos;
    }

    @Override
    public BillTransaction dto2Entity(BillTransactionDto dto) {
        BillTransaction one = repository.findOne(dto.getId());
        return one;
    }

    @Override
    public Collection<BillTransaction> dtos2Entities(Collection<BillTransactionDto> dtos) {
        Collection<BillTransaction> entities =
                dtos.stream().map(this::dto2Entity).collect(Collectors.toList());
        return entities;
    }
}

