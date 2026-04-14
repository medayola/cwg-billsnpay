package com.cwg.billsnpay.web.controller;

import com.cwg.billsnpay.domain.BillTransaction;
import com.cwg.billsnpay.dto.service.CustomBillDtoWrapper;
import com.cwg.billsnpay.service.gen.BillTransactionService;
import com.cwg.billsnpay.service.main.XBillService;
import com.cwg.billsnpay.service.main.XBillTransactionService;
import com.cwg.billsnpay.service.main.XBillerService;
import com.cwg.billsnpay.service.main.XDocumentGeneratorService;
import com.cwg.billsnpay.web.paginator.RepeatPaginator;
import lombok.Getter;
import lombok.Setter;
import org.primefaces.context.RequestContext;
import org.primefaces.model.DefaultStreamedContent;
import org.primefaces.model.StreamedContent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import javax.faces.context.ExternalContext;
import javax.faces.context.FacesContext;
import javax.inject.Inject;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * @author .: Chukwudum Ekwueme
 * @email ..: chidumekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @created : 11 22,2016 6:40 AM
 */
@Component
@Scope("view")
public class TransactionSearchController extends AbstractBaseBackingBean {

    @Getter@Setter
    private List<BillTransaction> foundBillTransactions;

    private static Logger LOGGER = LoggerFactory.getLogger(TransactionSearchController.class);

    @Getter@Setter
    private BillTransaction selectedTransaction;

    @Autowired
    private BillTransactionService billTransactionService;

    @Getter@Setter
    private String searchQuery;

    @Value("${receipt.file.download.path}")
    private String receiptFileDownloadPath;

    @Inject
    private XBillService xBillService;

    @Inject
    private XBillTransactionService xBillTransactionService;

    @Inject
    private XBillerService xBillerService;

    @Inject
    private XDocumentGeneratorService xDocumentGeneratorService;

    @Getter@Setter
    private CustomBillDtoWrapper selectedWrapper;

    @Getter@Setter
    private List<BillTransaction> paidBills;

    @Getter@Setter
    private StreamedContent invoice;




    @Getter@Setter
    private RepeatPaginator paginator;

    public void getUserUnpaid(){
        LOGGER.debug("about to get user pending bills");

        LOGGER.debug("get currrent user details from the database");
        Optional<List<BillTransaction>> found =
                xBillTransactionService.getUnPaidBillByUser(currentUser().getCurrentUserId());

        LOGGER.debug("finished searching for transaction");
        if(found.isPresent()){
            foundBillTransactions = found.get();
            paginator = new RepeatPaginator(foundBillTransactions);

        }else foundBillTransactions = new ArrayList<>();
    }

    public void downloadReceipt(BillTransaction transaction){

        LOGGER.debug("selected the transaction {} ", transaction.getId());

    }

    public void getUserPaidBills(){

        LOGGER.debug("about to get user paid bills");

        Optional<List<BillTransaction>> found =
                xBillTransactionService.getPaidBillTransactionHistory(currentUser().getCurrentUserId());

        LOGGER.debug("finished searching for paid transaction history");
        if(found.isPresent()){

            paidBills = found.get();
            LOGGER.debug("added the paid bills to the list");
        }

    }


    public void viewInvoice(BillTransaction billTransaction){

        LOGGER.debug("about to generate invoice for {} ", billTransaction.getId());
        try{

            String fileName =
                    xDocumentGeneratorService.generateInvoice(receiptFileDownloadPath, billTransaction.getId());

            File file = new File( receiptFileDownloadPath + fileName);

            LOGGER.debug("geberapath {} ", receiptFileDownloadPath + fileName );

            InputStream input = new FileInputStream(file);
            ExternalContext externalContext = FacesContext.getCurrentInstance().getExternalContext();


            invoice = new DefaultStreamedContent(input, externalContext.getMimeType(file.getName()), file.getName());


            LOGGER.debug("finished downloading invoice");
            RequestContext.getCurrentInstance().execute("downloadInvoice()");

        }catch (Exception e){
            LOGGER.error(e.getMessage());
            addInfoMessage("server unavailable");
        }
    }

    public void selectTransaction(BillTransaction selectedTransaction){

        if(selectedTransaction.getBill().getInvoiceTemplate() != null){
            viewInvoice(selectedTransaction);
        }

        Optional<CustomBillDtoWrapper> customBillDtoWrapperOptional =
                xBillTransactionService.findBillTransactionBreakdown(selectedTransaction.getId());

         selectedWrapper = customBillDtoWrapperOptional.get();
        LOGGER.debug("this is the wrapper {} ", selectedWrapper);


        LOGGER.debug("selected this transaction {} ", selectedTransaction.getId());

        Optional<BillTransaction> found =
                billTransactionService.findByID(selectedTransaction.getId());

        if(found.isPresent()){

            LOGGER.debug("this is  the found transaction {} ", found.get() );
            this.selectedTransaction = found.get();
        }

     //   RequestContext.getCurrentInstance().execute("openDialog()");

      //  RequestContext.getCurrentInstance().update(":detailsForm:detailsPanel");
        // oncomplete="PF('viewBill').show();"
    /*    RequestContext.getCurrentInstance().execute("PF('viewBill').show()");*/
    }

    @PostConstruct
    public void init(){

        LOGGER.debug("init method called for the search query was called");

        if(searchQuery == null){
            searchQuery = "";
        }

        if(foundBillTransactions != null){

            foundBillTransactions = new ArrayList<>();
            paginator = new RepeatPaginator(foundBillTransactions);

        }

        try{

            RequestContext.getCurrentInstance().update("form");

        }catch (Exception e){
            LOGGER.error(e.getMessage());
        }

        //update the form

    }

    public void searchByReference(){

        LOGGER.debug("about searching for bill by reference {}", searchQuery);

        if(searchQuery != null && !searchQuery.trim().equalsIgnoreCase("")){

            LOGGER.debug("searched string {} ", searchQuery);
            Optional<List<BillTransaction>> billTransactions
                    = xBillService
                    .findUnpaidBillTransactionByBillReferenceOrMemberId(searchQuery.trim());

            if(billTransactions.isPresent()){
                foundBillTransactions = billTransactions.get();
                paginator = new RepeatPaginator(foundBillTransactions);

            }

        }else{
            paginator = new RepeatPaginator(new ArrayList<>());
        }

    }


}
