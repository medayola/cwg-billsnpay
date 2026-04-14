/**
 * Created by dusty on 11/17/16.
 */

function proxyBtnClick(button){
    var buttonId = $(button).attr("proxyId");
    console.log("a proxy btn with id : " + buttonId + " was clicked");

    var proxyBtnSelector = "button[id$='"+buttonId+"']";
    console.log("number of elements found :  "+ $(proxyBtnSelector).size());
    //button[id*='man']
    $(button).parent().find(proxyBtnSelector).click();

    if(buttonId == "removeBillItem"){

        fixDivHeight(button, "reduce");

    }

    if(buttonId == "addRow"){

        fixDivHeight(button, "enlarge");

    }
}

function fixDivHeight(button, mode){
    console.log("fixing div height");

    var found = "div.content clearfix";


    var constant = $(".bill-item").first().height();
    found = $(".bill-item").first().parents().eq(2);

    if(mode == "enlarge"){

        $(found).animate({ height: $(found).height() + constant }, "slow");
    }else{

        console.log($(found).attr("class"));

        $(found).animate({ height: $(found).height() - constant }, "slow");
    }
   //.animate({ height: $(found).height() + 100 }, "slow")

}
function removeBillItem(proxyBtn){

    var buttonId = $(proxyBtn).attr("proxyId");
    var proxyBtnSelector = "button[id$='"+buttonId+"']";
    ($(proxyBtn).parent().find(proxyBtnSelector)).click();
}

function correctContainerStyling(){
    
}


function renumberItems(){

    var counter = 1;

    $("div.bill-item").each(function(){

        var serialInput = $(this).find("input[name=serialno]");
        $(serialInput).val(counter);
       // alert("an item ");
        counter++;
    });
}

function showNameFieldWorking(shouldShow){

    if(shouldShow == true){
        //loading-name
        $("input#name").attr("disabled","disabled");
        $("div#loading-name").show();
    }else{

        $("input#name").removeAttr("disabled");
        $("div#loading-name").hide();

    }
}

function callBackNameAvailable(isNameAvailable){

    if(isNameAvailable == true){

        $('#nameExists').val("0");
        removeErrorField("name-errors");

    }else{

        populateErrorField("name-errors", " You have created a bill with this name before, please enter another");
        $('#nameExists').val("1");

    }
}

function deleteItem(deleteElement){

    toggleDynamicAmountFields();
    $(deleteElement).parents().eq(2).remove();

}

function hideAllBillCreateErrors(){

    $("span.bill-create-errors").hide();
}

function removeErrorField(id){

    $("span#"+id).hide();
    $("span#"+id).html("");

}

function validateLineItemsSection(){

    var isPassedValidation = true;
    var itemNames = new Array();;
    //loop through all the specified line items
    $("div.bill-item").each(function(){
        //validate the name field

        var name = $(this).find("input.item-name");
        var description = $(this).find("input.item-description");
        var amount = $(this).find("input.item-amount");

        var nameErrorSpan =  $(name).parent().find("span.bill-create-errors");
        var descriptionErrorSpan =  $(description).parent().find("span.bill-create-errors");
        var amountErrorSpan =  $(amount).parent().find("span.bill-create-errors");

        if($.trim($(name).val()) == ""){
            //set the approporaite error
            isPassedValidation = false;
            $(nameErrorSpan).html("required");
            $(nameErrorSpan).show();
        }

        if($.trim($(description).val()) == ""){
            //set the approporaite error
            isPassedValidation = false;
            $(descriptionErrorSpan).html("required");
            $(descriptionErrorSpan).show();
        }

        if($.trim($(amount).val()) == ""){
            //set the approporaite error
            isPassedValidation = false;
            $(amountErrorSpan).html("required");
            $(amountErrorSpan).show();
        }

        //before we push name check if it exists
        var arrayLength = itemNames.length;
        for (var i = 0; i < arrayLength; i++) {

            if($(name).val() == itemNames[i]){

                console.log("item already exists in the list");
                $(nameErrorSpan).html("duplicate item name");
                $(nameErrorSpan).show();
                isPassedValidation = false;
            }
        }

        itemNames.push($(name).val());


    });

    return isPassedValidation;
}

function populateErrorField(id, error){

    $("span#"+id).html(error);
    $("span#"+id).show();
}

function toggleDynamicAmountFields(){
    
    //once the id in the database changes for bill type, this will break
    var billType = $("select#display-billType").val();

    var staticField = "0FD26A5FC24E49D7BA7401231E0BEFA9";
    var dynamicField = "42E186B7435B4A55A86D2DC5E8B21899"

    var amountDiv  = "div.item-amount";
    console.log("static field chosen");

    if(billType == staticField ){
        $(amountDiv).each(function(){

            $(this).find("input.item-amount").removeAttr("disabled");
        });


    }else if(billType== dynamicField){

        console.log("dynamic field chosen");
        //set each one of the amount to 0 as it is dynamic
        $(amountDiv).each(function(){

            $(this).find("input.item-amount").attr("disabled", "disabled");
            //find the input for the  amount and set it to 0
            $(this).find("input.item-amount").val("0");
        });

    }
}

function validateCharges(){

    var isValidationPassed = true;

    var installmentsAllowed = $("select#display-allowInstallmentPayments").val();

    var errorSelector = "span#min-installment-errror";

    //min-installment-errror
    if(installmentsAllowed == "true"){

        //check if the amount is greater than 0 and less than 100
        var statedPercentage = $("input#minimumPercentageForFirstInstallment").val()
        if($.isNumeric(statedPercentage)){

            if(statedPercentage > 0 &&  statedPercentage < 100){

                console.log("percentage selected seems ok " + statedPercentage);
            }else{

                $(errorSelector).html("Invalid amount, amount must be greater than 0% and less than 100%");
                $(errorSelector).show();
                isValidationPassed = false;
            }

        }else{
            $(errorSelector).html("Invalid amount");
            $(errorSelector).show();
            isValidationPassed = false;
        }
    }

    return isValidationPassed;


}

function togglePercentageMenu(){

    var installmentsAllowed = $("select#display-allowInstallmentPayments").val();
    console.log(installmentsAllowed);

    if(installmentsAllowed == "true" || installmentsAllowed == true){

        $("div#min-installments").show();

    }else{

        $("div#min-installments").hide();
    }

}

function populateSummary(){

    console.log("populating the summary fields ");

    //step one get the bill name
    $("span#summary-bill-name").html($("input#name").val());

    $("tbody#bill-item-list-body").empty();
    //step two populate the list items
    $("div.bill-item").each(function(){

        var name = $(this).find("input[name=item-name]");
        var description = $(this).find("input[name=item-description]");
        var amount = $(this).find("input[name=item-amount]");

        var row = "<tr>";
         row +=     "<td>";
         row +=     "<div><strong>"+$(name).val()+"</strong></div>";
         row +=     "<small>"+$(description).val()+"</small>";
         row +=     "</td>";
         row +=     "<td>&#8358;"+$(amount).val()+"</td>";
         row += "</tr>";

        $("tbody#bill-item-list-body").append(row);
        
        
    });

}

function styleChargeTable(){
    var table = $("div#chargeTable").find("table");
    var formalStyleDiv = $("div#chargeTable").find("div.ui-datatable-tablewrapper");
    $(formalStyleDiv).removeClass("ui-datatable-tablewrapper");
    $(table).addClass("table-responsive m-t");
    //                                         styleClass="table-responsive m-t"


}


function preLoadFunctions(){

    $("select.ebpp-select").each(function(){

        var nameArray =  $(this).attr("id").split("-");

        var formalValue = $("input#"+nameArray[1]).val();
        if(formalValue != ""){

            $(this).val(formalValue);

        }

    });
}

function preSubmitFormFunctions(){

    $("select.ebpp-select").each(function(){

       var value =  $(this).val();
       var nameArray =  $(this).attr("id").split("-");
        console.log("original id : " + nameArray[1]);
        $("input#"+nameArray[1]).val(value);
    });

}

$(document).ready(function(){

    preLoadFunctions();
    styleChargeTable();
    togglePercentageMenu();
    hideAllBillCreateErrors();
    toggleDynamicAmountFields();

    $("select#display-allowInstallmentPayments").change(function(){

        console.log("percentage has changed");
        togglePercentageMenu();
    });


    //hide the loading name div
    $("div#loading-name").hide();

    $('.i-checks').iCheck({
        checkboxClass: 'icheckbox_square-green',
        radioClass: 'iradio_square-green',
    });

    //for the delete item
    $("button.delete-item").click(function(){

        deleteItem(this);
    });

    $("#wizard").steps();
    $("#form").steps({
        bodyTag: "fieldset",
        onStepChanging: function (event, currentIndex, newIndex)
        {
            //first remove generic errors

            hideAllBillCreateErrors();

            
            // Always allow going backward even if the current step contains invalid fields!
            if (currentIndex > newIndex)
            {
                return true;
            }

            //populate the summary fields
            if(currentIndex > 2){

                populateSummary();
            }

            //validate info error for page
            if($("input#nameExists").val() == "1"){

                populateErrorField("name-errors",
                    "You have created a bill with this name before, please enter another");
                return false;
            }

            //validate charges and installments
            if(newIndex > 2){
                if(!validateCharges()){
                    return false;
                }
            }

            //validate line items
            if(newIndex > 1){

                if(!validateLineItemsSection()){
                    return false;
                }
            }

            console.log("before postUpdateRun " +$("button#postUpdateRun").size());
            //bill-description bill-name

            console.log("size " + $("input#name").val());
            console.log("size" + $("input#description").val());

            console.log( $("p-name").html());
            $("p#p-name").html($("input#name").val());
            $("p#p-description").html($("input#description").val());
            $("button#postUpdateRun").click();

            // Forbid suppressing "Warning" step if the user is to young
            if (newIndex === 3 && Number($("#age").val()) < 18)
            {
                return false;
            }

            var form = $(this);

            // Clean up if user went backward before
            if (currentIndex < newIndex)
            {
                // To remove error styles
                $(".body:eq(" + newIndex + ") label.error", form).remove();
                $(".body:eq(" + newIndex + ") .error", form).removeClass("error");
            }

            // Disable validation on fields that are disabled or hidden.
            form.validate().settings.ignore = ":disabled,:hidden";

            // Start validation; Prevent going forward if false
            return form.valid();
        },
        onStepChanged: function (event, currentIndex, priorIndex)
        {
            // Suppress (skip) "Warning" step if the user is old enough.
            if (currentIndex === 2 && Number($("#age").val()) >= 18)
            {
                $(this).steps("next");
            }

            // Suppress (skip) "Warning" step if the user is old enough and wants to the previous step.
            if (currentIndex === 2 && priorIndex === 3)
            {
                $(this).steps("previous");
            }
        },
        onFinishing: function (event, currentIndex)
        {
            var form = $(this);

            // Disable validation on fields that are disabled.
            // At this point it's recommended to do an overall check (mean ignoring only disabled fields)
            form.validate().settings.ignore = ":disabled";

            // Start validation; Prevent form submission if false
            return form.valid();
        },
        onFinished: function (event, currentIndex)
        {
            var form = $(this);

            //perform pre submit functions
            preSubmitFormFunctions();
            // Submit form input
            //submit the form proper
            $("button#idCreateBill").click();
            //form.submit();
        }
    }).validate({
        errorPlacement: function (error, element)
        {
            element.before(error);
        },
        rules: {
            confirm: {
                equalTo: "#password"
            }
        }
    });
});