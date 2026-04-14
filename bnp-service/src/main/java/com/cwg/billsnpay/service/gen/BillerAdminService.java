package com.cwg.billsnpay.service.gen;

import com.cwg.billsnpay.domain.BillerAdmin;
import com.cwg.billsnpay.dto.domain.BillerAdminDto;
import com.cwg.billsnpay.repository.BillerAdminRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;

/**
 * added manually
 * @author : Chukwudum Ekwueme
 * @email *: chidumekekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @date **: Jan 24, 2017 3:03:49 AM
 * -------------------------------------------------------------
 */
@Transactional
public interface BillerAdminService extends AbstractService<BillerAdmin, String> {


	BillerAdminRepository getRepository();

	BillerAdmin getNewWithDefaults();


	BillerAdminDto entity2DTO(BillerAdmin entity);

	Collection<BillerAdminDto> entities2DTOs(Collection<BillerAdmin> entities);

	BillerAdmin dto2Entity(BillerAdminDto dto);

    Collection<BillerAdmin> dtos2Entities(Collection<BillerAdminDto> dtos);
} 