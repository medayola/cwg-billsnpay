<#--<table class="body-wrap">-->
    <#--<tbody>-->
    <#--<tr>-->
        <#--<td></td>-->
        <#--<td class="container" width="600">-->
            <#--<div class="content">-->
                <#--<table class="main" width="100%" cellpadding="0" cellspacing="0">-->
                    <#--<tbody>-->
                    <#--<tr>-->
                        <#--<td class="content-wrap">-->
                            <#--<table cellpadding="0" cellspacing="0">-->
                                <#--<tbody>-->

                                <#include "layout/header.ftl">

                                <tr>
                                    <td class="content-block">
                                        <br/>
                                        <span>Dear ${headers.requesterFirstName},</span>
                                    </td>
                                </tr>


                                <tr>
                                    <td class="content-block">
                                        We have received your request to change the password on your Billsnpay account.
                                        <br/>
                                        <br/>
                                        <b>Password Reset Code : </b>  ${headers.passwordResetCode}
                                        <br/>
                                        <br/>
                                        In order to proceed with your request, simply copy the <b>Password Reset Code</b>
                                        and use it in the page below.
                                        <br/>
                                        <br/>

                                        <a class="btn btn-primary"
                                           href="${headers.mainAppUrl}/password-reset-complete.srf?xf=${headers.requesterEncUserId}"
                                           target="_top">
                                            Change Password
                                        </a>
                                        <br/>
                                        <br/>
                                        If you cannot open the link above, please copy and paste this link below into
                                        your browser<br/>
                                    ${headers.mainAppUrl}/password-reset-complete.srf?xf=${headers.requesterEncUserId}
                                    </td>
                                </tr>

                                <tr>

                                    <td class="content-block">
                                        <p/>
                                        <p/>
                                    </td>
                                </tr>
                                <#include "layout/mini-signature.ftl">

                                </tbody>

                </table>

            <#include "layout/footer-mini.ftl">
            </div>


<#include "layout/footer.ftl">