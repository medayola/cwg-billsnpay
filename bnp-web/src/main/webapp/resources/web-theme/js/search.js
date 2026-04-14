/*

 function show(){

    //$("#searchResult").
   var x = document.getElementById('searchResult');
    if (x.style.display === 'none' ) {
        x.style.display = 'block';
    } 

}

function search(){
     var userSearch = document.getElementById("search").value;
        if (userSearch != "" ){
            document.getElementById('displayB').innerHTML = userSearch;
            document.getElementById('displayS').innerHTML = userSearch;
        }
        else{
            var errorMsg = "You can't perform an empty search";
            alert(errorMsg);
           
            
        }

    }     

document.getElementById('myBody').addEventListener('click', function(){
    var x = document.getElementById('searchResult');
    if (x.style.display === 'block' ) {
        x.style.display = 'none';
    } 
}, true);

*/

function searchServices(){

    var searchCriteria = $("input#search").val();
    console.log("search criteria is : " + searchCriteria);

    if($.trim(searchCriteria) !== ""){


      // $("#searchResult").show();

        //get the position of the search
        var position = $("input#search").offset();

      //  $("#searchResult").css(position);

        console.log("position : " + position);
    }

}

$(document).ready(function(){

  //  console.log("document has loaded jquery is up , script is active");
    //hide the search results
    $("#searchResult").hide();

    $("#myBody").click(function(){
        $("#searchResult").hide();
    });


    $("input#searchBtn").click(function(){
       searchServices();
    });


});/*
function hide(){
    var x = document.getElementById('searchResult');
    x.style.display = 'none';
}
*/
