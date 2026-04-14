package com.cwg.billsnpay.service.gen;

import com.cwg.billsnpay.domain.UserDonorPledge;
import com.cwg.billsnpay.dto.domain.UserDonorPledgeDto;
import com.cwg.billsnpay.repository.UserDonorPledgeRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;

/**
 * @author : Clement Nosariemen Ojo
 * @email *: clement.ojo@live.com, clement.ojo@cwlgroup.com
 * @date **: November 26, 2016  09:53 AM
 * -------------------------------------------------------------
 */
@Transactional
public interface UserDonorPledgeService extends AbstractService<UserDonorPledge, String> {

	
	UserDonorPledgeRepository getRepository();

	UserDonorPledge getNewWithDefaults();


	UserDonorPledgeDto entity2DTO(UserDonorPledge entity);

	Collection<UserDonorPledgeDto> entities2DTOs(Collection<UserDonorPledge> entities);

	UserDonorPledge dto2Entity(UserDonorPledgeDto dto);

    Collection<UserDonorPledge> dtos2Entities(Collection<UserDonorPledgeDto> dtos);
} 