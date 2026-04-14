<#include "layout/header.ftl">

<tr>
    <td class="container-padding content" align="left">
        <br>

        <div class="title">URGENT!!! ${headers.serviceName} Offline</div>
        <br>
        <br>


        <div class="body-text">

            <br/>
            <span>Dear ${headers.firstName},</span>
            <br/>
            <br/>

            Your Service ${headers.serviceName} on billsnpay platform, has been offline for the following reason
            <br/>

                <h2>${headers.failureReason}</h2>

            Please logon to your account to fix this immediately !!! as your customers have been disabled from using this service.

            <br/>
            <a class="btn btn-primary"
               href="${headers.mainAppUrl}/login.srf"
               target="_top">
                Login
            </a>
            <br/>
            <br/>

            <p/>
            <p/>

            Thanks for choosing Billsnpay.

        <#include "layout/signature.ftl">

        </div>


    </td>
</tr>

<#include "layout/footer.ftl">