/**
 * Created by dusty on 11/17/16.
 */
$(document).ready(function() {


    $('.billsSlider').slick({
        dots: true
    });



    setTimeout(function() {
        toastr.options = {
            closeButton: true,
            progressBar: true,
            showMethod: 'slideDown',
            timeOut: 4000
        };
        toastr.success('Last Successful login', 'you logged in @ so so time');

    }, 1300);


    //Flot Bar Chart
    $(function() {
        var barOptions = {
            series: {
                bars: {
                    show: true,
                    barWidth: 0.6,
                    fill: true,
                    fillColor: {
                        colors: [{
                            opacity: 0.8
                        }, {
                            opacity: 0.8
                        }]
                    }
                }
            },
            xaxis: {
                tickDecimals: 0
            },
            colors: ["#1c84c6", "#1ac356", "#ff0c0c"],
            grid: {
                color: "#999999",
                hoverable: true,
                clickable: true,
                tickColor: "#D4D4D4",
                borderWidth:0
            },
            legend: {
                show: false
            },
            tooltip: true,
            tooltipOpts: {
                content: "x: %x, y: %y"
            }
        };
        var barData = {
            label: "bar",
            data: [
                [1, 406100],
                [2, 150401],
                [3, 16822]
            ]
        };
        $.plot($("#flot-dashboard-chart"), [barData], barOptions);

    });

    $('.footable').footable();
    

});