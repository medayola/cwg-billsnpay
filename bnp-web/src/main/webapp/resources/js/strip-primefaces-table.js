/**
 * Created by dusty on 11/21/16.
 */
$(document).ready(function(){

});


function stripTable(){

    //step one strip table of all styling
    $("tr.ui-datatable-odd, tr.ui-datatable-even").each(function(){
        console.log("removing the following classes : "+ $(this).attr("class"));
        $(this).removeClass($(this).attr("class"));

    });

    $("tbody.ui-datatable-data").each(function(){

        $(this).removeClass($(this).attr("class"));
    });

    $("div.ui-datatable-tablewrapper").each(function(){

        $(this).removeClass($(this).attr("class"));

    });
    //ui-datatable-data

}