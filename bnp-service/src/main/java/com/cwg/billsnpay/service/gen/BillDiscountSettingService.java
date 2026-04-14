package com.cwg.billsnpay.service.gen;

import com.cwg.billsnpay.domain.BillDiscountSetting;
import com.cwg.billsnpay.dto.domain.BillDiscountSettingDto;
import com.cwg.billsnpay.repository.BillDiscountSettingRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;

/**
 * @author : Clement Nosariemen Ojo
 * @email *: clement.ojo@live.com, clement.ojo@cwlgroup.com
 * @date **: November 26, 2016  09:53 AM
 * -------------------------------------------------------------
 */
@Transactional
public interface BillDiscountSettingService extends AbstractService<BillDiscountSetting, String> {

	
	BillDiscountSettingRepository getRepository();

	BillDiscountSetting getNewWithDefaults();

	BillDiscountSettingDto entity2DTO(BillDiscountSetting entity);

	Collection<BillDiscountSettingDto> entities2DTOs(Collection<BillDiscountSetting> entities);

	BillDiscountSetting dto2Entity(BillDiscountSettingDto dto);

    Collection<BillDiscountSetting> dtos2Entities(Collection<BillDiscountSettingDto> dtos);
} 