package com.cwg.billsnpay.web.controller;

import com.cwg.billsnpay.custom.FileUploadManagerService;
import com.cwg.billsnpay.domain.*;
import com.cwg.billsnpay.domain.xtras.AppConstant;
import com.cwg.billsnpay.dto.service.CustomBillerAdminDto;
import com.cwg.billsnpay.service.gen.AppFilePathService;
import com.cwg.billsnpay.service.gen.AppUserService;
import com.cwg.billsnpay.service.gen.BillerService;
import com.cwg.billsnpay.service.main.XBillerAdminService;
import com.cwg.billsnpay.service.main.XBillerService;
import com.cwg.billsnpay.service.main.XUserService;
import lombok.Getter;
import lombok.Setter;
import org.apache.commons.io.FilenameUtils;
import org.primefaces.event.FileUploadEvent;
import org.primefaces.model.UploadedFile;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import javax.inject.Inject;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Optional;

/**
 * @author .: Chukwudum Ekwueme
 * @email ..: chidumekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @created : 02 10,2017 3:56 PM
 */

@Component
@Scope("view")
public class ManageBillerAdminController extends AbstractBaseBackingBean{

    private static Logger LOGGER = LoggerFactory.getLogger(ManageBillerAdminController.class);

    @Inject private XUserService xUserService;

    @Inject private AppUserService appUserService;

    @Value("${biller.image.file.path}")
    private String billerImageUploadPath;

    @Inject private XBillerAdminService xBillerAdminService;

    @Inject private XBillerService xBillerService;

    @Inject private AppFilePathService appFilePathService;

    @Inject
    FileUploadManagerService fileUploadManagerService;
    @Getter@Setter
    private List<BillerAdmin> billerAdmins;

    @Inject
    private BillerService billerService;

    @Getter@Setter
    private List<BillerAdmin> filteredAdmins;

    @Getter@Setter
    private Biller biller;

    @Getter@Setter
    private String profileId;

    @Getter@Setter
    private AppUserDetail appUserDetail;


    @Getter@Setter
    private CustomBillerAdminDto billerAdminToCreate;

    @Getter@Setter private String  appUserProfilePicture;

    @Value("${default.profile.picture}")
    private String defaultProfilePicture;

    @Getter@Setter
    private UploadedFile uploadedFile;

    public void handleBillerImageUpload(FileUploadEvent event) {
        FacesMessage message = new FacesMessage("Successful", event.getFile().getFileName() + " is uploaded.");
        FacesContext.getCurrentInstance().addMessage(null, message);


        uploadedFile = event.getFile();

        try{
            InputStream input = uploadedFile.getInputstream();
            String filename, extension;
            Path folder = Paths.get(billerImageUploadPath);

            filename = "logo";
            extension = FilenameUtils.getExtension(uploadedFile.getFileName());
            Path file = Files.createTempFile(folder, filename, "." + extension);

            Files.copy(input, file, StandardCopyOption.REPLACE_EXISTING);

            filename = FilenameUtils.getBaseName(file.getFileName().toString());

            LOGGER.debug("filename generated is {} ", filename);
            LOGGER.debug("extension generated is {} ", extension);

            LOGGER.debug("finished uploading the file {} ", event.getFile().getFileName());


            AppFilePath backDrop = appFilePathService
                    .saveNew(AppFilePath.builder()
                            .fileType(extension)
                            .fileName(filename)
                            .status(AppConstant.NEW_ENTITY)
                            .build(), currentUser());

            LOGGER.debug("finished creating the file path");

            biller.setBackDropFilePath(backDrop);
            billerService.saveUpdate(biller, currentUser());
            LOGGER.debug("finished updating the biller");

            addInfoMessage("finished uploading the backdrop image "+  event.getFile().getFileName());


        }catch (Exception e){

            LOGGER.debug("unable to update backdrop at the moment");
            addErrorMessage("unable to update backdrop at the moment");

        }




    }


    @Getter@Setter
    private String billerName;

    public void createNewBillerAdmin(){

        LOGGER.debug("about to create a new biller admin");

        //check if it is the root user
        if(biller.getAppUser().getId().equals(currentUser().getCurrentUserId())){

            //validate the email submitted that is a valid email address

            try{
                Optional<BillerAdmin> createdBillerAdmin =
                        xBillerAdminService.createBillerAdmin(billerAdminToCreate, biller, currentUser());


                if(createdBillerAdmin.isPresent()){
                    addSuccessMessage("Successfully created admin user "+createdBillerAdmin.get().getAppUser().getEmail() );
                    billerAdmins = xBillerAdminService.getBillerAdmins(biller);
                    billerAdminToCreate = new CustomBillerAdminDto();

                }else{

                    addErrorMessage("Could not create admin user");
                }

            }catch (Exception e){

                LOGGER.error(e.getMessage());
                LOGGER.error("unable to create biller admin user");
                addErrorMessage(e.getMessage());
            }

        }else{

            addErrorMessage("You cannot create a user");
        }
    }

    public void updateUserProfile(){

        LOGGER.debug("about to update User Profile");

        //check if it is the root user
        if(billerAdminToCreate != null){

            //validate the email submitted that is a valid email address

            try{
                int index =  appUserProfilePicture.indexOf('.');

                Optional <AppUser> au = xUserService.updateUserProfile(currentUser().getCurrentUserId(),
                        billerAdminToCreate.getEmail(),"",
                        billerAdminToCreate.getPhoneNumber(),
                        billerAdminToCreate.getFirstName(),
                        billerAdminToCreate.getMiddleName(),
                        billerAdminToCreate.getLastName(),
                        appUserProfilePicture.substring(0, index) ,
                        appUserProfilePicture.substring(index + 1),"",currentUser());

                if (au.isPresent()){
                    addInfoMessage("Profile  Details Successfully Updated");
                }

            }catch (Exception e){

                LOGGER.error(e.getMessage());
                LOGGER.error("unable to update profile");
                addErrorMessage("unable to update profile at the moment");
               // addErrorMessage(e.getMessage());
            }

        }else{

            addErrorMessage("Unable to update profile");
        }
    }



    public void initController(){

        if(billerAdminToCreate == null){

            LOGGER.debug("creating a new instance of the object to create");
            billerAdminToCreate = new CustomBillerAdminDto();
        }

        LOGGER.debug("getting the corresponding biller");
        Optional<Biller> foundBiller =
                xUserService.isUserABiller(currentUser().getCurrentUserId());


        //check if the user is a biller present and also check if the user is the root admin
        if(foundBiller.isPresent() && foundBiller.get().getAppUser().getId().equals(currentUser().getCurrentUserId())){

            biller = foundBiller.get();
            billerAdmins = xBillerAdminService.getBillerAdmins(foundBiller.get());

        }else{

            redirect("/app/dashboard.srf");

        }




    }

    @Getter@Setter
    private boolean showBillerInfo;

    public void initEditController(){

        if( appUserService == null){

            LOGGER.debug("User Id was not supplied");
             redirect("/app/dashboard.srf");
            return;
        }

        LOGGER.debug("getting the corresponding biller");


        Optional<AppUser> appUser =
                appUserService.findByID(currentUser().getCurrentUserId());


        //check if the user is a biller and also check if the user is the root admin
        if(appUser.isPresent()){

            AppUser appUser1 = appUser.get();
            billerAdminToCreate =new CustomBillerAdminDto();
            billerAdminToCreate.setEmail(appUser1.getEmail());
            billerAdminToCreate.setFirstName(appUser1.getAppUserDetail().getFirstName());
            billerAdminToCreate.setLastName(appUser1.getAppUserDetail().getLastName());
            billerAdminToCreate.setMiddleName(appUser1.getAppUserDetail().getOtherName());
            billerAdminToCreate.setPhoneNumber(appUser1.getAppUserDetail().getPhoneNumber());
            appUserProfilePicture = appUser1.getAppUserDetail().getAppFilePath().getFileName() +"."+ appUser1.getAppUserDetail().getAppFilePath().getFileType();

            Optional<Biller> billerOptional =
                    xUserService.getBillerAdminAssignedBiller(currentUser().getCurrentUserId());

            if(billerOptional.isPresent()){
                LOGGER.debug("user is attached to a biller");
                showBillerInfo = true;
                biller = billerOptional.get();
                billerName = billerOptional.get().getName();

            }
        }else{

            redirect("/app/dashboard.srf");


        }




    }



    public void handleFileUpload(FileUploadEvent event) {
        LOGGER.info("*****************************************************************************************");
        UploadedFile file = event.getFile();

        String path = FacesContext.getCurrentInstance().getExternalContext().getRealPath("/");



        if(file != null) {
            LOGGER.info("Start Uploading...");
            int index =  file.getFileName().indexOf('.');

            try {
                String fileName = fileUploadManagerService.saveSelectedFile(file.getInputstream(),
                        path,
                        file.getFileName().substring(0, index) ,
                        file.getFileName().substring(index));

                Optional<AppUser> appUser =
                        appUserService.findByID(currentUser().getCurrentUserId());

                if(fileName != null && appUser.isPresent()) {
                    addInfoMessage("The File " + file.getFileName() + " was successfully uploaded.");
                    appUserProfilePicture = fileName;
                }else
                    addInfoMessage("The File " + file.getFileName() + "could not be uploaded.");

            }catch(Exception ioe) {
                ioe.printStackTrace();
            }
            LOGGER.info("Finished Uploading...");
        }
    }

}
