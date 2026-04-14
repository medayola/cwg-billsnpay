package com.cwg.billsnpay.web.controller;

import com.cwg.billsnpay.domain.Bill;
import com.cwg.billsnpay.domain.Biller;
import com.cwg.billsnpay.domain.WebProxyBiller;
import com.cwg.billsnpay.domain.xtras.AppConstant;
import com.cwg.billsnpay.dto.domain.BillTransactionDto;
import com.cwg.billsnpay.dto.domain.WebProxyBillerDto;
import com.cwg.billsnpay.dto.service.CustomDonationBillDto;
import com.cwg.billsnpay.dto.service.QrCode;
import com.cwg.billsnpay.exception.ModelAlreadyExistException;
import com.cwg.billsnpay.service.gen.BillAppFilePathService;
import com.cwg.billsnpay.service.gen.BillService;
import com.cwg.billsnpay.service.main.*;
import lombok.Getter;
import lombok.Setter;
import org.primefaces.context.RequestContext;
import org.primefaces.event.FileUploadEvent;
import org.primefaces.model.UploadedFile;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Scope;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import javax.inject.Inject;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * @author .: Chukwudum Ekwueme
 * @email ..: chidumekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @created : 02 27,2017 3:33 PM
 */

@PreAuthorize("hasRole('" + AppConstant.RoleConstant.ROLE_BILLER + "')")
@Component
@Scope("view")
public class DonationController  extends AbstractBaseBackingBean {


    @Getter@Setter
    private List<CustomDonationBillDto> foundDonations;

    @Getter@Setter
    private Biller biller;

    @Inject
    private XUserService xUserService;

    @Getter@Setter
    private String targetId;

    @Inject
    private XBillTransactionService xBillTransactionService;

    @Inject
    private XBillService xBillService;

    @Getter@Setter
    private String donationName;

    @Getter@Setter
    private String donationDescription;

    @Getter@Setter
    private String url;

    @Getter@Setter
    private String shareUrl;

    @Getter@Setter
    private String generatedShareBtn;

    @Getter@Setter
    private String generatedShareLink;

    @Getter@Setter
    private String generatedAllShareLink;

    @Getter@Setter
    private String qrCode;

    @Getter@Setter
    private String qrCodeAll;

    @Getter@Setter
    private String shareScript;

    @Getter@Setter
    private boolean showGeneratedSharedLinks;

    @Getter@Setter
    private String sharedButtonText;

    @Getter@Setter
    private String anchorShareLink;

    @Getter@Setter
    private String anchorShareLinkAll;

    @Getter@Setter
    private String directShareLink;

    @Getter@Setter
    private String donationBillId;


    @Inject
    private XWebProxyBillerService xWebProxyBillerService;

    @Value("${billsnpay.app.url}")
    private String serverUrl;

    @Value("${biller.image.file.path}")
    private String billerImageUploadPath;


    @Inject
    private QrGenService qrGenService;

    private static Logger LOGGER = LoggerFactory.getLogger(DonationController.class);

    @Getter@Setter
    private List<BillTransactionDto> paidTransactions;

    @Getter@Setter
    private String generatedShareBtnAllTargets;

    @Inject
    private BillService billService;

    @Getter@Setter
    private Bill selectedBill;

    @Getter@Setter
    private List<UploadedFile> uploadedFiles;

    @Inject
    private BillAppFilePathService billAppFilePathService;

    @Getter@Setter
    private String website;


    public void updateTarget(){

        LOGGER.debug("about to update the target for the donation");

        Optional<Bill> found =
                billService.findByID(donationBillId);

/*

        List<AppFilePath> appFilePaths = new ArrayList<>();
        try{

            for(UploadedFile uploadedFile : uploadedFiles){

                InputStream input = uploadedFile.getInputstream();
                Path folder = Paths.get(billerImageUploadPath);

                String filename = "target_image_" + ID.generateRandomCharacters(8);
                String extension = FilenameUtils.getExtension(uploadedFile.getFileName());
                Path file = Files.createTempFile(folder, filename, "." + extension);

                Files.copy(input, file, StandardCopyOption.REPLACE_EXISTING);

                filename = FilenameUtils.getBaseName(file.getFileName().toString());

                LOGGER.debug("filename generated is {} ", filename);
                LOGGER.debug("extension generated is {} ", extension);

                AppFilePath appFilePath =
                        AppFilePath.builder().fileName(filename)
                        .fileType(extension).status(AppConstant.NEW_ENTITY)
                        .build();

               AppFilePath saved = appFilePathService.saveNew(appFilePath, currentUser());
               appFilePaths.add(saved);
            }


        }catch (Exception e){

            LOGGER.error(e.getMessage());
        }*/

        Bill foundBill = found.get();

        if(donationDescription != null &&
                !StringUtils.isEmpty(donationDescription)){

            LOGGER.debug("about to update the donation description");
            foundBill.setDescription(donationDescription);
        }


        if(website != null && !StringUtils.isEmpty(website)){

            foundBill.setWebsite(website);
            LOGGER.debug("updating the website in the bill");
        }

        try{

            billService.saveUpdate(foundBill, currentUser());
            initEdit();
            addSuccessMessage("Updated successfully");

        }catch (Exception e){

            LOGGER.error(e.getMessage());
            addErrorMessage("Unable to update target at the moment");
        }

    }


    public void handleFileUpload(FileUploadEvent event) {
        FacesMessage message = new FacesMessage("Succesful", event.getFile().getFileName() + " is uploaded.");
        FacesContext.getCurrentInstance().addMessage(null, message);

        LOGGER.debug("finished uploading the file {} ", event.getFile().getFileName());

        uploadedFiles.add(event.getFile());
    }




    public void initEdit(){
        LOGGER.debug("about to init the edit controller");

        uploadedFiles = new ArrayList<>();

        Optional<Bill> found =
                billService.findByID(donationBillId);

        if(!found.isPresent()){

            redirect("/");
            return;
        }

        selectedBill = found.get();

        donationDescription = selectedBill.getDescription();
        donationName = selectedBill.getName();
        website = selectedBill.getWebsite();




    }

    public void initGenerateShareBtn(String targetId){

        LOGGER.debug("about to init the generate share btn");
        LOGGER.debug("selected target is {} ", targetId);
        generatedShareBtn = "";
        shareUrl = "";
        generatedShareLink = "";
        directShareLink = "";
        showGeneratedSharedLinks = false;

        Optional<Bill> found =
                billService.findByID(targetId);

        if(found.isPresent()){
            LOGGER.debug("donation bill found setting as selected");
            selectedBill = found.get();
        }

        shareScript = "<script src=\""+serverUrl+"/resources/js/jquery-2.1.1.js\"></script>\n" +
                "<script src=\""+serverUrl+"/resources/js/donation.button.plugin.js\">" +
                "</script>";

        //update the form incase of a submit
        RequestContext.getCurrentInstance().update("create-share-link");


    }


    public void generateShareUrl(){
        LOGGER.debug("generate share url");
        //only do this part if the url is not null
        generatedShareBtn = "<button class=\"btn bnp-donation-btn\"\n" +
                "                    type=\"button\" targetId=\""+""+selectedBill.getId()+"\"";

        generatedShareBtnAllTargets = "<button class=\"btn bnp-donation-btn\"\n" +
                "                    type=\"button\" billerId=\""+""+selectedBill.getBiller()
                .getId()+"\"";

        directShareLink = serverUrl+"/make-a-donation.srf?targetId="+selectedBill.getId();


        generatedAllShareLink = serverUrl + "/make-a-donation.srf?billerId="+selectedBill.getBiller().getId();

        String buttonName = sharedButtonText;

        if(sharedButtonText == null || StringUtils.isEmpty(sharedButtonText)){
            buttonName = "Contribute for " + selectedBill.getName();
        }

        if(shareUrl != null && !StringUtils.isEmpty(shareUrl)){

            LOGGER.debug("target site is {} ", shareUrl);
            Optional<WebProxyBiller> savedProxyBiller =
                    xWebProxyBillerService
                            .createWebProxyBiller(WebProxyBillerDto.builder()
                                    .url(shareUrl)
                                    .build(),
                                    currentUser());

              if(savedProxyBiller.isPresent()){
                directShareLink = directShareLink + "&referrerId="+savedProxyBiller.get().getCode();
                generatedAllShareLink = generatedAllShareLink +  "&referrerId="+savedProxyBiller.get().getCode();
                generatedShareBtn = generatedShareBtn + " ref=\""+savedProxyBiller.get().getCode()+"\" >" ;
                generatedShareBtnAllTargets = generatedShareBtnAllTargets +  " ref=\""+savedProxyBiller.get().getCode()+"\" >" ;
              }

        }else{
            generatedShareBtn = generatedShareBtn + " > ";
            generatedShareBtnAllTargets = generatedShareBtnAllTargets + " > ";
        }

        generatedShareBtnAllTargets = generatedShareBtnAllTargets +buttonName + "</button>";

        generatedShareBtn = generatedShareBtn + buttonName + "</button>";
        showGeneratedSharedLinks = true;
        anchorShareLink = "<a href=\""+directShareLink+"\">"+buttonName+"</a>";
        anchorShareLinkAll = "<a href=\""+generatedAllShareLink+"\">"+buttonName+"</a>";

        try{
            QrCode generatedCode =
                    qrGenService.generateCodeForUrl(directShareLink);
            qrCode = "/external/"+generatedCode.getFileName();
            qrCodeAll =  "/external/" +
                    qrGenService.generateCodeForUrl(generatedAllShareLink)
                    .getFileName();

        }catch (Exception e){
            LOGGER.error(e.getMessage());
        }

        //update the shared links
        RequestContext.getCurrentInstance().update("create-share-link");
        RequestContext.getCurrentInstance().execute("updatePrettifyCode()");

    }


    public void getCurrentTargetDonations(){

        LOGGER.debug("about to get all users who donated to the target {} ", targetId);

        if(targetId == null){
            redirect("/");
            return;
        }


        if(paidTransactions == null){
            paidTransactions = new ArrayList<>();
        }

        //get all the paid transactions and convert to dto
        paidTransactions = xBillTransactionService.findAllPaidTransactionsByBillId(targetId);

    }

    public void initDonationsController(){

        LOGGER.debug("about to init donations controller");
       Optional<Biller> found=
               xUserService.isUserABiller(currentUser().getCurrentUserId());

        if(found.isPresent()){
            LOGGER.debug("about to find all created donations");
            biller = found.get();
            foundDonations = xBillService.findCreatedDonations(biller);
        }else{
            redirect("/app/dashboard.srf");
        }

    }


    public void createNewDonation(){

        Optional<Biller> found =
                xUserService.isUserABiller(currentUser().getCurrentUserId());

        LOGGER.debug("about to create new donation {} ", donationName);

        if(donationName != null){

            try{

                Bill createdBill =
                        xBillService.createDonation(donationName,
                                donationDescription, url, found.get().getId(), currentUser());

                LOGGER.debug("finished created bill {} ", createdBill.getId());
                donationName = "";
                donationDescription = "";
                url = "";
                addSuccessMessage("Donation " + donationName + " successfully set up");

            }catch (ModelAlreadyExistException mx){

                LOGGER.error(mx.getMessage());
                addErrorMessage("You already have a donation set up with the name " + donationName);
            }catch (Exception e){

                LOGGER.error(e.getMessage());
                addErrorMessage("Could not create donation at the moment");
            }

        }else{

            addErrorMessage("Please Specify name of donation");
        }
    }


}
