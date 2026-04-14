package com.cwg.billsnpay.service.gen.impl;

import com.cwg.billsnpay.domain.Bill;
import com.cwg.billsnpay.domain.xtras.AppConstant;
import com.cwg.billsnpay.dto.domain.BillDto;
import com.cwg.billsnpay.repository.BillRepository;
import com.cwg.billsnpay.service.gen.BillService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.inject.Inject;
import java.math.BigDecimal;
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
public class BillServiceImpl extends AbstractServiceImpl<Bill, String> implements BillService {

	private static final Logger LOGGER = LoggerFactory.getLogger(BillServiceImpl.class);

	@Inject
	private BillRepository repository;

	public BillServiceImpl() {
		super(Bill.class);
	}

	@Override
	public BillRepository getRepository() {
		return repository;
	}

	public Bill findByIDWithRef(String id) {
		return repository.findOne(id);
	}

	/******************************
	 * Queries and special methods ***************
	 **************************************************************************/
	@Override
	public Bill getNewWithDefaults() {
		return new Bill();
	}

	@Override
	public BillDto entity2DTO(Bill entity) {

		/**
		 *   private String billerName;

		 private String categoryName;

		 private String revenueStrategy;
		 */

		String revenueStrategy = "";
		BigDecimal convenienceCharge = new BigDecimal(0), commissionPercentage = new BigDecimal(0);

		if(AppConstant.SysRevenueType.REVENUE_TYPE_COMMISSION.equals(entity.getSysRevenueType().getId())){

			revenueStrategy = "Commission";

		}else if(AppConstant.SysRevenueType.REVENUE_TYPE_CONVENIENCE_FEE.equals(entity.getSysRevenueType().getId())){

			revenueStrategy = "Convenience Fee";
		}

		BillDto dto
				= BillDto
				.builder()
				.currencyId((entity.getCurrency() != null) ? entity.getCurrency().getId() : null)
				.currencySymbol((entity.getCurrency() != null) ? entity.getCurrency().getSymbol() : null)
				.id(entity.getId())
				.billCategoryId((entity.getBillCategory() != null) ? entity.getBillCategory().getId() : null)

				.billTypeId((entity.getBillType() != null) ?  entity.getBillType().getId() : null)

				.billerId(entity.getBiller().getId())
				.processingFeeBurdenBearerTypeId(entity.getProcessingFeeBurdenBearerType().getId())

				.name(entity.getName())
				.billerName(entity.getBiller().getName())
				.categoryName((entity.getBillCategory() != null) ? entity.getBillCategory().getName() : null)
				.revenueStrategy(revenueStrategy)

				.description(entity.getDescription())

				.notificationOffSet(entity.getNotificationOffSet())

				.billNotificationFrequency(entity.getBillNotificationFrequency())
				.sysRevenueTypeId(entity.getSysRevenueType().getId())

				.recurrentFlag(entity.isRecurrentFlag())

				.allowPartialPayment(entity.isAllowPartialPayment())
				.build();
		return dto;

	}

	@Override
	public Collection<BillDto> entities2DTOs(Collection<Bill> entities) {
		Collection<BillDto> dtos =
				entities.stream().map(this::entity2DTO)
						.collect(Collectors.toCollection(ArrayList::new));
		return dtos;
	}

	@Override
	public Bill dto2Entity(BillDto dto) {
		Bill one = repository.findOne(dto.getId());
		return one;
	}

	@Override
	public Collection<Bill> dtos2Entities(Collection<BillDto> dtos) {
		Collection<Bill> entities =
				dtos.stream().map(this::dto2Entity).collect(Collectors.toList());
		return entities;
	}
}

