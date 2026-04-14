<#include "layout/header.ftl">

<tr>
    <td class="container-padding content" align="left">
        <br>

        <div class="title">Account Activation</div>
        <br>
        <br>

        <div class="body-text">

            <br/>
            <span>Dear ${headers.firstName},</span>
            <br/>
            <br/>

            Your Billsnpay account has been created, please click on the link below to activate it.
            <br/>
            <br/>
            <a class="btn btn-primary"
               href="${headers.mainAppUrl}/complete-registration.srf?token=${headers.token}"
               target="_top">
                Activate Account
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