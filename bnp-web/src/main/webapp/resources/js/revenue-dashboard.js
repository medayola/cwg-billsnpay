function populateFilter(frequency){

    var options = "";

    var label = "";

    if("M" === frequency){

        options = '<option value="T" >This Month</option><option value="L" >Last Month</option><option value="S" >=== Specify Month ===</option>';

        label = "Month";

    }else if("D" === frequency){


        options = '<option value="L" >Yesterday</option><option value="S" >=== Specify Day ===</option>';


        label = "Day";

    }else if("Y" === frequency){

        label = "Year";
        options = '<option value="T" >This Year</option><option value="L" >Last Year</option><option value="S" >=== Specify Year ===</option>';

    }else if("W" === frequency) {

        label = "Week";
        options = '<option value="T" >This Week</option><option value="L" >Last Week</option><option value="S" >=== Specify Week ===</option>';

    }

    $('select#filter')
        .find('option')
        .remove()
        .end()
        .append(options)
        .val('T');

    if("D" === frequency){
        $('select#filter')
            .find('option')
            .remove()
            .end()
            .append(options)
            .val('L');
    }

    updateDashboard();

    $('select#filter').change(function() {

        $("#custom-filter-input").remove();
        $("div#custom-date-div").hide();

        if("S" === $(this).val()){
            buildCustomFilter(label);

        }else{
            updateDashboard();
        }
    });

}

function buildCustomFilter(label){

    $("label#custom-date-label").html("Select " + label);



    var customOptions = "";
    var today = new Date();
    var startYear = 2016;
    var endYear = today.getFullYear();

    if(label === "Year"){


        customOptions = "<select id=\"custom-filter-input\" class=\"form-control\">";


        for(var i = startYear; i <= endYear ; i++ ){

            customOptions += '<option value="'+i+'">'+i+'</option>';
        }

        customOptions += "</select>";

        $(customOptions)
            .insertAfter("label#custom-date-label");

        $("#custom-filter-input").val(today.getFullYear());

       // $("div#custom-date-div").html(customOptions);

    }else if(label === "Month"){

        customOptions = " <input type='month' name=\"custom-filter-input\" id=\"custom-filter-input\" class=\"date-picker form-control\" />";

        $(customOptions)
            .insertAfter("label#custom-date-label");

    }else if(label === "Week"){

        customOptions = " <input type='week' name=\"custom-filter-input\" id=\"custom-filter-input\" class=\"date-picker form-control\" />";

        $(customOptions)
            .insertAfter("label#custom-date-label");


    }else if(label === "Day"){

        customOptions = " <input type='date' name=\"custom-filter-input\" id=\"custom-filter-input\" class=\"date-picker form-control\" />";

        $(customOptions)
            .insertAfter("label#custom-date-label");

    }




    $("#custom-filter-input").css("width", "200px");
    $("#custom-filter-input").change(function () {

        updateDashboard();

    });

    $("div#custom-date-div").show();



}

function updateDashboard(){

    //update using the remote command
    console.log("about to update the dashboard");
    $("#filterBean").val($("select#filter").val());
    $("#frequencyBean").val($("select#frequency").val());
    $("#customFilterBean").val($("#custom-filter-input").val());
    rc();
}

function refreshDash(dashValues){


    $("span#totalNumberOfBillsPaid").attr("data-to", dashValues["totalNumberOfBillsPaid"]);
    $("span#totalNumberOfBillsPaid").html(dashValues["totalNumberOfBillsPaid"]);


    $("span#totalDonationsMade").attr("data-to", dashValues["totalDonationsMade"]);
    $("span#totalDonationsMade").html(dashValues["totalDonationsMade"]);


    $("span#totalNumberOfBillers").attr("data-to", dashValues["totalNumberOfBillers"]);
    $("span#totalNumberOfBillers").html(dashValues["totalNumberOfBillers"]);

    $("span#totalBillsSentOut").attr("data-to", dashValues["totalBillsSentOut"]);
    $("span#totalBillsSentOut").html(dashValues["totalBillsSentOut"]);


    $("span#totalRevenueMade").attr("data-to", dashValues["totalRevenueMade"]);
    $("span#totalRevenueMade").html(dashValues["totalRevenueMade"]);

    $("span#topBiller").attr("data-to", dashValues["topBiller"]);
    $("span#topBiller").html(dashValues["topBiller"] + "<br/>");

    buildChart(dashValues["graphData"]);

    //topBiller


    console.log(dashValues);


}



$(document).ready(function(){


    $("div#custom-date-div").hide();
    populateFilter($("select#frequency").val());

    $("select#frequency").change(function(){
        $("div#custom-date-div").hide();
        populateFilter($(this).val());
       // updateDashboard();
    });


});

function buildChart(data){

    $("div#canvas-div").html(" <canvas id=\"myChart\" width=\"200\" height=\"400\"></canvas>");
    var headers = new Array(Object.keys(data).length);
    var values = new Array(Object.keys(data).length);


    Object.keys(data).forEach(function(key,index) {
       headers[(Object.keys(data).length - 1) - index] = key;
       values[(Object.keys(data).length - 1)  - index] = data[key];
    });



    var ctx = document.getElementById("myChart").getContext('2d');

    var myChart = new Chart(ctx, {
        type: 'bar',
        data: {
            labels: headers,
            datasets: [{
                label: 'CWG Revenue (₦)',
                data: values,
                backgroundColor: [
                    'rgba(75, 192, 192, 0.2)',
                    'rgba(153, 102, 255, 0.2)',
                    'rgba(255, 159, 64, 0.2)'
                ],
                borderColor: [
                    'rgba(75, 192, 192, 1)',
                    'rgba(153, 102, 255, 1)',
                    'rgba(255, 159, 64, 1)'
                ],
                borderWidth: 1
            }]
        },
        options: {
            responsive: true,
            maintainAspectRatio: false,
            scales: {
                yAxes: [{
                    ticks: {
                        beginAtZero:true
                    }
                }]
            }
        }
    });
    ctx.height = 500;
}