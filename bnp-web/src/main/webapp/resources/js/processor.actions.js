function postToExternalResource() {
    //check if the processor type is rave pay as he has a different
    //flow from the usual
    var processorType = $("input[name=processor_type]").val();
    if(processorType == "ravepay"){

        ravepayCustomProcessor();
    }else{
        //submit the form if it is the other traditional api payment gateways
        $("form#form1").submit();
    }
    //document.getElementById('form1').submit();
}

function ravepayCustomProcessor(){
    var flw_ref = "", chargeResponse = "", trxref = $("input[name=txref]").val(), pubkey = $("input[name=PBFPubKey]").val(), seckey = $("input[name=secKey]").val();
    var redirect_url = $("input[name=returnURL]").val();

    var raveUrl = $("form#form1").attr("action");

    getpaidSetup(
        {
            customer_email:$("input[name=customer_email]").val(),
            amount:$("input[name=amount]").val(),
            currency:$("input[name=currency]").val(),
            // currency:"NGN",
            custom_logo: $("input[name=custom_logo]").val(),//logo url
            custom_description:$("input[name=custom_description]").val(),
            custom_title: $("input[name=custom_title]").val(),
            txref:trxref,
            PBFPubKey:pubkey,
            onclose:function(response) {
                //implment redirect
                $("input[name=json_response]").val(JSON.stringify(response));
                $("form#form1").attr("action",redirect_url);
                $("form#form1").submit();
            },
            callback:function(response) {
                flw_ref = response.tx.flwRef;
                $.ajax({
                    url: raveUrl,
                    type: "POST", //send it through get method
                    data: {flw_ref: flw_ref, SECKEY: seckey},
                    success: function(response) {
                        chargeResponse = response.data.flwMeta.chargeResponse;
                        json = JSON.stringify(response);
                        result = JSON.parse(json);

                        $("input[name=json_response]").val(JSON.stringify(response));
                        $("form#form1").attr("action",redirect_url);
                        $("form#form1").submit();
                    },
                    error: function(xhr) {
                        //Do Something to handle error
                        $("form#form1").attr("action",redirect_url);
                        $("form#form1").submit();
                    }
                });
            }
        }
    );


}