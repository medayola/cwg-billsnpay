package com.cwg.billsnpay.web.controller;

import com.cwg.billsnpay.domain.Bill;
import com.cwg.billsnpay.domain.BillCategory;
import com.cwg.billsnpay.domain.Biller;
import com.cwg.billsnpay.domain.Charge;
import com.cwg.billsnpay.domain.xtras.AppConstant;
import com.cwg.billsnpay.dto.domain.BillDto;
import com.cwg.billsnpay.dto.domain.BillItemDto;
import com.cwg.billsnpay.dto.domain.ChargeDto;
import com.cwg.billsnpay.dto.service.*;
import com.cwg.billsnpay.service.gen.BillService;
import com.cwg.billsnpay.service.gen.ChargeService;
import com.cwg.billsnpay.service.main.*;
import lombok.Getter;
import lombok.Setter;
import org.primefaces.context.RequestContext;
import org.primefaces.event.SelectEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Scope;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import javax.inject.Inject;
import javax.servlet.http.HttpServletResponse;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.*;

/**
 * @author .: Chukwudum Ekwueme
 * @email ..: chidumekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @created : 11 17,2016 1:48 PM
 */

@PreAuthorize("hasRole('" + AppConstant.RoleConstant.ROLE_BILLER + "')")
@Component
@Scope("view")
public class BillManagementController extends AbstractBaseBackingBean {


	public static String KEY_SELECTED_CHARGE_LIST = "key.selected.charge.list";

	@Getter
	@Setter
	private ChargeDto chargeToBeCreated;

	@Inject
	XUserService xUserService;


	@Getter
	@Setter
	private List<BillCategory> billCategories;

	@Getter
	@Setter
	private QuickBillDto quickBillDto;

	@Getter
	@Setter
	private List<ChargeDto> charges;

	@Getter
	@Setter
	private List<String> billTypes;

	@Getter
	@Setter
	private String jsonBillItems;

	@Getter
	@Setter
	private String billType;

	@Getter
	@Setter
	private CustomBillDto billToCreate;

	@Getter
	@Setter
	private List<ChargeDto> chargeList;

	@Getter
	@Setter
	private List<ChargeDto> selectedList;

	private Biller biller;

	@Inject
	private XBillerService xBillerService;

	@Inject
	private XBillTransactionService xBillTransactionService;

	@Inject
	private BillService billService;

	@Inject
	private XBillService xBillService;

	@Inject
	private ChargeService chargeService;

	@Inject
	private XBillFileManagerService xBillFileManagerService;


	@Value("${excel.file.download.path}")
	String excelFileDownloadPath;

	private static Logger LOGGER = LoggerFactory.getLogger(BillManagementController.class);

	@Getter
	@Setter
	private File templateFile;

	public void onChargeCreated(SelectEvent event) {

		LOGGER.debug("charge was created in biller");

		RequestContext.getCurrentInstance().execute("showChargeSelectModal()");
   /*     GenericModalNotification createResponse = (GenericModalNotification) event.getObject();
        String status;

        if (createResponse.isStatus()) status = "charge created"; else status = "charge not created";
        FacesMessage message = new FacesMessage(FacesMessage.SEVERITY_INFO,
                status, createResponse.getStatusMessage());
        FacesContext.getCurrentInstance().addMessage(null, message);*/
	}

	public void saveNewCharge() {

		LOGGER.debug("about to save charge {} ", chargeToBeCreated);
		if (chargeToBeCreated != null) {

			chargeToBeCreated.setId("");
			chargeToBeCreated.setBillerId(biller.getId());
			LOGGER.debug("about to create new charge {} ", chargeToBeCreated);

			Optional<Charge> foundCharge =
					xBillerService.findChargeByBillerIdAndName(biller.getId(), chargeToBeCreated.getName().trim());

			if (foundCharge.isPresent()) {
				LOGGER.debug("charge with the same name, already exists");

               /* RequestContext.getCurrentInstance().closeDialog(GenericModalNotification.builder()
                        .status(false)
                        .statusMessage("Charge with name " + chargeToBeCreated.getName() + " already exists" )
                        .build());
                return;*/
			}


			try {

				LOGGER.debug("about to create charge {} ", chargeToBeCreated);

				Optional<ChargeDto> createdCharge =
						xBillerService.createCharge(chargeToBeCreated, currentUser());

				if (createdCharge.isPresent()) {

                   /* RequestContext.getCurrentInstance().closeDialog(true);
                    RequestContext.getCurrentInstance().closeDialog(GenericModalNotification.builder()
                            .status(true)
                            .statusMessage("Successfully created the charge " + chargeToBeCreated.getName())
                            .build());*/

					chargeToBeCreated = new ChargeDto();

				} else {
	               /* RequestContext.getCurrentInstance().closeDialog(GenericModalNotification.builder()
                            .status(false)
                            .statusMessage("Unable to create charge " + chargeToBeCreated.getName() + " at this meoment" )
                            .build());*/
				}
			} catch (Exception e) {

				LOGGER.error(e.getMessage());
                /*RequestContext.getCurrentInstance().closeDialog(GenericModalNotification.builder()
                        .status(false)
                        .statusMessage("Unable to create charge " + chargeToBeCreated.getName() + " at this meoment" )
                        .build());*/
			}

		}
	}

	public void quickBillConsumer() {

		LOGGER.debug("quick bill clicked");
		List<UploadedFileRowDto> dtos = new ArrayList<>();
		LOGGER.debug("create one bill item which is what the user prescribed");

		LOGGER.debug("this is the quickdto {}", quickBillDto);
		HashMap<String, BigDecimal> billItems = new HashMap<>();
		billItems.put(quickBillDto.getDescription(), quickBillDto.getAmount());

		SimpleDateFormat dateFormat = new SimpleDateFormat("dd/mm/yyyy");


		LOGGER.debug("composing the quick dto object");
		dtos.add(UploadedFileRowDto.builder()
				.billDueDate(dateFormat.format(quickBillDto.getDueDate()))
				.billEndDate(dateFormat.format(quickBillDto.getDueDate()))
				.billStartDate(dateFormat.format(new Date()))
				.dynamicBillItems(billItems)
				.email(quickBillDto.getEmail())
				.memberAddress(quickBillDto.getAddress())
				.memberFirstName(quickBillDto.getFirstName())
				.memberLastName(quickBillDto.getLastName())
				.memberRegistrationNumber(quickBillDto.getUniqueId())
				.nameToAppearOnInvoice(quickBillDto.getFirstName() + " " + quickBillDto.getLastName())
				.phoneNumber(quickBillDto.getPhoneNumber())
				.phoneNumberValid(true)
				.build());


		UploadedBillTemplateDto templateDto =
				UploadedBillTemplateDto
						.builder()
						.errorCount(0)
						.fileUploadValid(true)
						.uploadedBillTrnxCount(1)
						.uploadedFileRowDtos(dtos).build();


		LOGGER.debug("template dto", templateDto);
		UploadedFileRowDto uploadedFileRowDto =
				xBillTransactionService.createQuickBillTransaction(templateDto,quickBillDto, currentUser());

		if (uploadedFileRowDto != null) {

			LOGGER.error("error happened here ");
			addErrorMessage("Oops , dont know what happened try again");

		} else {
			addSuccessMessage("Bill successfully sent");
			RequestContext context = RequestContext.getCurrentInstance();
			context.execute("closeModal();");

          /*  addToSession(KEY_ALERT, GenericModalNotification.builder().status(true)
                    .statusMessage("successfully created bill template").build());
            redirect("/app/dashboard.srf");*/
		}
	}

	@PostConstruct
	public void init() {
		LOGGER.debug("running init");
		quickBillDto = new QuickBillDto();
		quickBillDto.setStartDate(new Date());
		quickBillDto.setDueDate(new Date());
		chargeToBeCreated = new ChargeDto();
	}

	public void getFile() throws IOException {

		FacesContext fc = FacesContext.getCurrentInstance();
		HttpServletResponse response = (HttpServletResponse) fc.getExternalContext().getResponse();
		OutputStream out = response.getOutputStream();

		LOGGER.debug("this is the file path {} {}", templateFile.getName(),
				templateFile.getAbsolutePath());
		response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
		response.addHeader("Content-Disposition", "attachment; filename=\"" + templateFile.getName() + "\"");


		FileInputStream fileInputStream = new FileInputStream(templateFile);
		byte[] buffer = new byte[1024];
		int length = 0;
		while ((length = fileInputStream.read(buffer)) != -1) {

			out.write(buffer, 0, length);
		}
		out.flush();
		out.close();

		fileInputStream.close();

		LOGGER.debug("about deleting file");
		if (templateFile.exists()) {
//            templateFile.delete();
			LOGGER.debug("finished deleting temp file");
		}

	}

	public void selectCharge(ChargeDto chargeDto) {
		LOGGER.debug("formal charge dto {} ", selectedList);
		if (selectedList == null) {

			selectedList = new ArrayList<>();
		}

		LOGGER.debug("charge selected {} ", chargeDto);
		boolean isFound = false;
		for (ChargeDto item : selectedList) {
			if (item.getId().equals(chargeDto.getId())) {
				isFound = true;
			}
		}

		if (!isFound) {
			LOGGER.debug("charge not found adding to list");
			selectedList.add(chargeDto);
		}
	}

	public void billConsumers(Bill bill){

		LOGGER.debug("about to bill consumers with the bill {} ", bill.getId());
		LOGGER.debug("edit notification template {} ", bill.getId());
		redirect("/app/biller/bs/bills/template/bill-form.srf?templateId=" + bill.getId());
	}
	public void downloadTemplate(Bill bill) {

		LOGGER.debug("about to download template for bill with id {} ", bill.getId());
		try {

			templateFile =
					xBillFileManagerService.downloadBillTemplate(bill);


		} catch (Exception e) {

			addErrorMessage("function is currently unavailable");
		}
	}

	public void editNotificationTemplate(Bill bill){

		LOGGER.debug("edit notification template {} ", bill.getId());
		redirect("/app/biller/bs/bills/template/edit-notification-templates.srf?templateId=" + bill.getId());
	}

	public void viewTemplate(Bill bill) {

		LOGGER.debug("about to view template {} ", bill.getId());
		billToCreate.setBillDto(billService.entity2DTO(bill));
		//billToCreate.setBillItemDto(billItemService.entities2DTOs(billItemService.findAll()));
		redirect("view.srf?templateId=" + bill.getId());
		//return "template/view";
	}

	public void validateBillName() {

		if (billToCreate != null && billToCreate.getBillDto().getName() != null & !billToCreate.getBillDto()
				.getName().equalsIgnoreCase("")) {

			LOGGER.debug("about to validate bill name {}", billToCreate.getBillDto().getName());

			RequestContext context = RequestContext.getCurrentInstance();
			context.execute("showNameFieldWorking(true)");

			Optional<Biller> billerOptional = xBillerService.findBillerByUserId(currentUser().getCurrentUserId());

			if (billerOptional.isPresent()) {

				LOGGER.debug("searching database for existing bill name");

				biller = billerOptional.get();

				if (xBillerService.checkBillByBillNameAvalability(billToCreate.getBillDto().getName(), billerOptional.get().getId())) {

					LOGGER.debug("bill name already exists");
					addErrorMessage("name", "bill name already exists");
					context.execute("callBackNameAvailable(false)");
				} else {

					LOGGER.debug("bill name does not exists");
					context.execute("callBackNameAvailable(true)");
				}

			} else {

				LOGGER.error("invalid request");
			}
			//remove javascript loading
			context.execute("showNameFieldWorking(false)");


		}

	}

	public void createBill() {

		LOGGER.debug("about to create a bill");
		if (billToCreate != null) {

			if (selectedList == null) selectedList = new ArrayList<>();
			//  billToCreate.setChargeDto(charges);
			billToCreate.setChargeDto(selectedList);
			billToCreate.getBillDto().setBillerId(biller.getId());
			LOGGER.debug("form submitted with {} ", billToCreate);

			Optional<Bill> optionalCreatedBill =
					xBillService.createBill(billToCreate, currentUser());

			if (optionalCreatedBill.isPresent()) {

				addToSession(KEY_ALERT, GenericModalNotification.builder().status(true)
						.statusMessage("successfully created bill template").build());
				redirect("/app/biller/bs/bills/templates.srf");
			} else {
				addErrorMessage("could not create bil");
			}

		}

	}

	private Biller getBiller() {

		if (biller == null) {

			Optional<Biller> billerOptional =
					xUserService.getBillerAdminAssignedBiller(currentUser().getCurrentUserId());

			if (billerOptional.isPresent()) {

				biller = billerOptional.get();
			}

		}

		return biller;
	}

	/**
	 * removes a charge from the selected list when selected
	 *
	 * @param chargeDto
	 */
	public void unSelectCharge(ChargeDto chargeDto) {

		LOGGER.debug("formal charge dto {} ", selectedList);

		if (selectedList == null) {

			selectedList = new ArrayList<>();
		}

		LOGGER.debug("charge that should be un selected is {} ", chargeDto);
		LOGGER.debug("charge selected {} ", chargeDto);
		for (ChargeDto item : selectedList) {
			if (item.getId().equals(chargeDto.getId())) {
				selectedList.remove(item);
				break;
			}
		}
	}

	public void postSubmitUpdate() {

		// LOGGER.debug("postSubmitUpdate()");
/*
        selectedList = new ArrayList<>();
        for(ChargeDto chargeDto : chargeList){
            if(chargeDto.isChecked()){

             //   LOGGER.debug("adding the following to the list {} ", chargeDto);
                selectedList.add(chargeDto);
            }
        }
*/
		LOGGER.debug("postSubmitUpdate()");

		RequestContext.getCurrentInstance().update("form:summary");

	}

	public void initController() {

		getBiller();
		FacesContext fc = FacesContext.getCurrentInstance();
		if (chargeList == null) {

			LOGGER.debug("compiling intial charge list ");
			chargeList = new ArrayList<>();

			Optional<List<Charge>> chargeListOptional =
					xBillerService.findChargeByBiller(biller.getId());

			if (chargeListOptional.isPresent()) {


				chargeList = (List<ChargeDto>) chargeService
						.entities2DTOs(chargeListOptional.get());


			}
		}


		if (quickBillDto == null) {
			LOGGER.debug("creating a new quick bill dto");
			quickBillDto = new QuickBillDto();

		}


		LOGGER.debug("biller management initialised");
		getBiller();

		if (charges == null) charges = new ArrayList<>();

		if (billTypes == null) {
			billTypes = new ArrayList<>();
			billTypes.add("Static");
			billTypes.add("Dynamic");
		}

		LOGGER.debug("get the biller object");
/*

        getBiller();
*/


		LOGGER.debug("about to init the bill management controller");

		if (billToCreate == null) {

			LOGGER.debug("creating a new instance since bill to create is null");
			billToCreate = new CustomBillDto();
			billToCreate.setBillItemDto(new ArrayList<>());
			billToCreate.setNotificationOffset(3);
			billToCreate.setBillDto(new BillDto());
			billToCreate.getBillDto().setBillNotificationFrequency(1);

			billToCreate.getBillItemDto().add(BillItemDto.builder().build());

		} else {

			LOGGER.debug("bill to create already exists with {} ", billToCreate);

		}
		LOGGER.debug("building all bill categories");

		Optional<List<BillCategory>> categories = xBillerService.getAllBillCategory();
		billCategories = new ArrayList<>();
		if (categories.isPresent()) {
			LOGGER.debug("populating the options");
			billCategories = categories.get();
		}

	}

	public void selectCharges() {
		LOGGER.debug("select Charges called");
		Map<String, Object> options = new HashMap<String, Object>();
		options.put("resizable", false);
		options.put("draggable", false);
		options.put("modal", true);

		addToSession(KEY_SELECTED_CHARGE_LIST, charges);

		RequestContext.getCurrentInstance()
				.openDialog("/app/dialog/selectCharges", options, null);
	}

	public void onChargesSelected(SelectEvent event) {
		if (event != null) {

			List<ChargeDto> charges = (List<ChargeDto>) event.getObject();
			FacesMessage message = new FacesMessage(FacesMessage.SEVERITY_INFO,
					"Charges Selected", "size of charges :" + charges.size());
			FacesContext.getCurrentInstance().addMessage(null, message);

			this.charges = charges;
			LOGGER.debug("updating bills to be created with selected charges");
		}


	}

	public void removeBillItem(int index) {

		if (billToCreate.getBillItemDto().size() > 1 && billToCreate.getBillItemDto().size() > index) {

			LOGGER.debug("about to remove index {} ", index);

			LOGGER.debug("about to remove the billItemDto {} ", billToCreate.getBillItemDto().get(index));
			billToCreate.getBillItemDto().remove(index);
		} else {

			LOGGER.debug("cannot delete item, user must add at least one item ");
			FacesContext.getCurrentInstance()
					.addMessage("billItemErrors", new FacesMessage(FacesMessage.SEVERITY_ERROR,
							"error", "template must have at least one bill item"));

		}


	}

	public void addBillItem() {
		LOGGER.debug("addding a new bill item dto");
		billToCreate.getBillItemDto().add(new BillItemDto());
	}

}
