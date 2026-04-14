/**
 * Created by dusty on 11/22/16.
 */
$(document).ready(function(){

    var currentMenu =  "li#" + $("input#current-menu").val();

    if($("input#current-menu").val() == ""){
        currentMenu = "li#dashboard"
    }
    $(currentMenu).addClass("active");


});