//var serverUrl =  "http://159.122.189.172:9996";
var serverUrl =  "https://www.billsnpay.com";
//serverUrl =  "http://localhost:9996";

var responseJson;

//check if jquery is enabled
if(typeof jQuery == 'undefined'){
    document.write('<script type="text/javascript" src="'+serverUrl+'/resources/js/jquery-2.1.1.js'+'"></'+'script>');
}

document.write("<link href='http://fonts.googleapis.com/css?family=Roboto:400,300,300italic,400italic,500,500italic,700,700italic' rel='stylesheet' type='text/css'/>");
document.write("<link href='http://fonts.googleapis.com/css?family=Raleway:700,400,300' rel='stylesheet' type='text/css'/>");
document.write("<link href='http://fonts.googleapis.com/css?family=Pacifico' rel='stylesheet' type='text/css'/>");
document.write("<link href='http://fonts.googleapis.com/css?family=PT+Serif' rel='stylesheet' type='text/css'/>");



document.write('<link type="text/css" rel="stylesheet" href="'+serverUrl+'/resources/js/featherlight/featherlight.min.css" />');
document.write('<link type="text/css" rel="stylesheet" href="'+serverUrl+'/resources/css/donate.css?q=1" />');
document.write('<link type="text/css" rel="stylesheet" href="'+serverUrl+'/resources/css/bootstrap.css" />');
document.write('<script src="'+serverUrl+'/resources/js/featherlight/featherlight.min.js" type="text/javascript" charset="utf-8"></script>');


function createNgoSelectMenu(json){

    responseJson = json;
    enableDonationBtnClick(json);
}

function getAllNgos(){

    var url = serverUrl + "/api/donation/get.registered.ngos";

    $.ajax({
        url: url,
        dataType: 'jsonp',
        jsonpCallback: "createNgoSelectMenu",
        error:function(e){
            console.error(e);
        }
    });


}

function validateDonationForm(e){

    var formIsValid  = true;

    //check for all the compulsory things like amount, email
    var amount = $("form#donation-form input[name=amount]").val();
    var email = $("form#donation-form input[name=email]").val();
    var phoneNumber = $("form#donation-form input[name=phoneNumber]").val();

    if(!$.isNumeric(amount) || $.trim(amount) == "" || amount < 1){
        alert("Please enter a valid amount");
        e.preventDefault();
        return;
    }

    if($.trim(email) == ""){
        alert("Please provide your email address");
        e.preventDefault();
        return;
    }


   /* if(formIsValid == true){
        console.log("about to submit the form");
        $("form#donation-form").submit();
    }
*/
}

function selectDonationTarget(selectedTargetId, targetName){

    console.log("selected target : " + selectedTargetId);

    var referenceId  = "";
        $("button.bnp-donation-btn").each(function(){

                referenceId = $(this).attr("ref");
            }
        );

    console.log("reference : " + referenceId);

    //remove the created target selection
    $("div#target-selection").remove();


    var url = serverUrl + "/donation/request.srf"
    //get the form submit url
    var donationForm = "<form target='_blank' id='donation-form' method='post' action ='"+url+"'>";

   var form = '<div class="col-lg-12">' +
    '<form>' +
    '<div class="lightbox">' +
    '       <h2 align="center" style="color: #398DE1; font-size: 20px;">You are about to make a donation to ('+targetName+')</h2> <hr/>' +

    '<div class="form-group">' +
     '<label style="color: #2067e1;">Currency</label>' +

     '<select name="currencyId" class="form-group"><option value="9481EAF28AA2458683E96A05670F1796">Naira(₦)</option><option value="406BA959E3524F16977951287B3A1A47">Dollars($)</option></select>'+
       '</div>' +

    '<div class="form-group">' +
    '<label style="color: #2067e1;">Amount</label>' +
    '       <input type="number"' +
       ' id="donationAmount"  class="billlnspay form-control" name="amount" placeholder="Donation Amount" />' +
    '</div>' +


    '<div class="form-group">' +
    '<label style="color: #2067e1;">First Name</label>' +
    '       <input placeholder="FirstName" id="firstName" class="billlnspay form-control" name="firstName" type="text" />' +
    '</div>' +

    '<div class="form-group">' +
    '<label style="color: #2067e1;">Last Name</label>' +
    '       <input placeholder="Last Name" id="lastName" class="billlnspay form-control" name="lastName" type="text" />' +
    '</div>' +

    '<div class="form-group">' +
    '<label style="color: #2067e1;">Email</label>' +
    '       <input placeholder="Email" id="email" class="billlnspay form-control" name="email" type="text" />' +
    '</div>' +

    '<div class="form-group">' +
    '<label style="color: #2067e1;">Phone Number</label>' +
    '       <input placeholder="Phone Number" id="phoneNumber" class="billlnspay form-control" name="phoneNumber"  type="text" />' +
    '</div>' +

    '<div class="form-group">' +
    '       <button id="submit" class="btn bnp-donation-btn" ' +
       '>Donate</button>' +
       '</div>' +
    '</div>';

    form = form.concat("<input type='hidden' name='referenceId' value='"+referenceId+"' />",'<input type="hidden" value="'+selectedTargetId+'" ' +
        'name="targetId"/></form></div>');

    
    donationForm = donationForm.concat(form,"</form>");
    
    $(donationForm).insertAfter("div.select-dialog");

    $('form#donation-form').on('submit',function(e) {
       validateDonationForm(e);
    });

}

function parseTargetDetails(json){
    console.error(json);
    $("h2#loading-tag").remove();
    selectDonationTarget(json.id, json.name);
}


function buildTargetList(json){

    console.error(json.length);

    $("h2#loading-tag").remove();
    var donationTargets = "<div id='target-selection'>";

    donationTargets = donationTargets + ' <h1 align="center">Select A Cause</h1><hr/>';

    for(var i = 0; i < json.length; i++){
        var obj = json[i];
        console.error(obj.name);
        donationTargets = donationTargets.concat("<h2  onclick='selectDonationTarget(\""+obj.id+"\", \""+obj.name+"\")' style='cursor: pointer;  color: #398DE1;'>"+obj.name+"</h2>");
    }



    donationTargets = donationTargets.concat("</div>");
    $(donationTargets).insertAfter("div.select-dialog");

}

function getTargetDetails(id){


    $("div.select-dialog").hide();
    $("<h2 id='loading-tag'>Loading!!! </h2>").insertAfter("div.select-dialog");

    var url = serverUrl + "/api/donation/get.donation.target.by.id?targetId=" + id;

    $.ajax({
        url: url,
        dataType: 'jsonp',
        jsonpCallback: "parseTargetDetails",
        error:function(e){
            console.error(e);
        }
    });


}

function getNgoTargets(id){

    //first hide the current selected window

    $("div.select-dialog").hide();
    $("<h2 id='loading-tag'>Loading!!! </h2>").insertAfter("div.select-dialog");

    var url = serverUrl + "/api/donation/get.donation.targets.by.biller?billerId=" + id;

    console.log(url);
    $.ajax({
        url: url,
        dataType: 'jsonp',
        jsonpCallback: "buildTargetList",
        error:function(e){
            console.error(e);
        }
    });

}


function enableDonationBtnClick(json){

    var donationBtnClass = "button.bnp-donation-btn";
    var numberFound = $(donationBtnClass).size();


    var ngos = '<div class="col-lg-12 bnp-donate-plugin">' +
      //  '<form id="donation-form">' +
        '<div class="lightbox select-dialog">' +
        '       <h1 align="center">Select A Foundation</h1><hr/>';

    var ngos = ngos.concat("<div>") ;


    for(var i = 0; i < json.length; i++) {
        var obj = json[i];
        ngos = ngos.concat( "<h2 style='cursor: pointer; color: #398DE1; hover:001BE1;' " +
            "onclick='getNgoTargets(\""+obj.id+"\")'>"+obj.name+"</h2>");
    }

    ngos = ngos.concat("</div>", '</div>' +
    //    '</form>' +
        '</div>');


    if(numberFound < 1 ){
        return;
    }

    $(donationBtnClass)
        .featherlight(
            ngos,
            $.featherlight.defaults);

}

$(document).ready(function(){

    //check if the user has a id already attached to it
    var targetId = $("button.bnp-donation-btn").attr("targetId");
    var billerId = $("button.bnp-donation-btn").attr("billerId");

    //console.log(billerId);


    if(($.trim(targetId) == "" || $.trim(targetId) == undefined) && ($.trim(billerId) == "" || billerId == undefined)){


        getAllNgos();


    }else if($.trim(targetId) != "" && targetId != undefined){

        console.log("target id is initialized");
        var html = '<div class="col-lg-12 bnp-donate-plugin">' +
            '<div class="lightbox select-dialog">' +
            '<h2>loading...</h2>'+
            '</div>' +
            '</div>';

        $("button.bnp-donation-btn")
            .featherlight(
                html,
                $.featherlight.defaults);

        $("button.bnp-donation-btn").click(function(){

            getTargetDetails(targetId);
        });

    }
    else{


        var html = '<div class="col-lg-12 bnp-donate-plugin">' +
                   '<div class="lightbox select-dialog">' +
                    '<h2>loading...</h2>'+
                   '</div>' +
                   '</div>';

        $("button.bnp-donation-btn")
            .featherlight(
                html,
                $.featherlight.defaults);

         $("button.bnp-donation-btn").click(function(){
             
             getNgoTargets(billerId);

             //fade the div
         });


    }


});