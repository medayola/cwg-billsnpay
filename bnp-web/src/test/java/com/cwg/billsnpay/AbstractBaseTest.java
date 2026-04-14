package com.cwg.billsnpay;

import com.cwg.billsnpay.security.domain.XCurrentAppUserDto;
import com.cwg.billsnpay.service.gen.*;
import com.cwg.billsnpay.service.gen.BillerTypeService;
import com.cwg.billsnpay.service.main.*;
import com.cwg.billsnpay.util.LoggerUtil;
import com.cwg.billsnpay.web.WebAppServer;
import com.cwg.billsnpay.web.retrofit.client.FlutterwaveService;
import com.cwg.billsnpay.web.retrofit.client.InterswitchService;
import com.google.gson.Gson;
import org.junit.runner.RunWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.junit4.SpringRunner;

import javax.inject.Inject;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * @author : Clement Nosariemen Ojo
 * @email :: clement.ojo@live.com, clement.ojo@cwlgroup.com
 * @date ::: November 19, 2016  11:27 PM
 * -------------------------------------------------------------
 */
@RunWith(SpringRunner.class)
@SpringBootTest(classes = WebAppServer.class)
@WithMockUser(username = "a@m.com", roles = "BILLER") // Ran Successfully
public abstract class AbstractBaseTest {


	@Inject protected XTemplateService xTemplateService;

	@Inject protected ServicePredefinedInputService servicePredefinedInputService;

	@Inject protected Gson gson;

	@Inject protected QrGenService qrGenService;

	@Inject protected FlutterwaveService flutterwaveService;

	@Inject protected ServiceInputSchemeService serviceInputSchemeService;

	@Inject protected ServiceCategoryService serviceCategoryService;

	@Inject protected XDashboardService xDashboardService;

	@Inject protected XOfflineServiceNotificationJobService xOfflineServiceNotificationJobService;

	@Inject protected OfflineServiceNotificationJobService offlineServiceNotificationJobService;

	@Inject protected ServiceService serviceService;

	@Inject protected SysRevenueTypeService sysRevenueTypeService;

	@Inject protected XBillerServiceService xBillerServiceService;

	@Inject protected ServiceTypeService serviceTypeService;

	@Inject protected XDocumentGeneratorService xDocumentGeneratorService;

	@Inject protected TemplateService templateService;

	@Inject protected TemplateTypeService templateTypeService;

	@Inject protected CurrencyConversionRateService currencyConversionRateService;
	@Inject protected PaymentMethodService paymentMethodService;
	@Inject protected CurrencyService currencyService;
	@Inject protected AppFilePathService appFilePathService;

	@Inject protected PaymentMethodSupportedCurrencyService paymentMethodSupportedCurrencyService;
	@Inject protected InterswitchService interswitchService;
	@Inject protected NotificationJobService notificationJobService;
	//@formatter:off
	@Inject protected XBillerService xBillerService;
	@Inject protected BillerTypeService billerTypeService;
	@Inject protected XSettlementService xSettlementService;
	@Inject protected XBillFileManagerService xBillFileManagerService;
	@Inject protected XBillService xBillService;
	@Inject protected BillerSettlementStrategyService billerSettlementStrategyService;
	@Inject protected AppUserService appUserService;
	@Inject protected SettlementModeService settlementModeService;
	@Inject protected SettlementStatusService settlementStatusService;
	@Inject protected SettlementStrategyService settlementStrategyService;
	@Inject protected PaymentService paymentService;
	@Inject protected BillCategoryService billCategoryService;
	@Inject protected BillerService billerService;
	@Inject protected AppGroupRoleService appGroupRoleService;
	@Inject protected BillService billService;
	@Inject protected BillItemService billItemService;
	@Inject protected ChargeService chargeService;
	@Inject	protected BillChargeService billChargeService;
	@Inject protected BillNotificationService billNotificationService;
	@Inject protected NotificationTypeService notificationTypeService;
	@Inject protected BillTransactionService billTransactionService;
	@Inject protected PaymentStatusService paymentStatusService;
	@Inject protected XConsumerService consumerService;
	@Inject protected XUserService xUserService;
	@Inject protected XPaymentService xPaymentService;
	@Inject protected ProcessingFeeBurdenBearerTypeService processingFeeBurdenBearerTypeService;
	@Inject protected BillTypeService billTypeService;
	@Inject protected XNotificationService xNotificationService;
	@Inject protected XBillTransactionService xBillTransactionService;
	@Inject protected AlertNotificationService alertNotificationService;
	@Inject protected AppRoleService appRoleService;
	@Inject protected AppGroupService appGroupService;
	@Inject protected LoggerUtil loggerUtil;
	@Inject protected PasswordEncoder passwordEncoder;
	//@formatter:on


	protected XCurrentAppUserDto getXCurrentAppUserDto(String userName, String password) {
		return (new XCurrentAppUserDto(userName, password, getGrantedAuthList(), "SYSTEM"));
	}

	private List<GrantedAuthority> getGrantedAuthList() {
		List<GrantedAuthority> grantAuthList = new ArrayList<>();
		grantAuthList.add(new SimpleGrantedAuthority("API_CLIENT"));
		return grantAuthList;
	}

	protected String generateUniqueId(){
		String  uid = "";
		uid = UUID.randomUUID().toString().replaceAll("[^\\d]", "");
		return uid;
	}
}
