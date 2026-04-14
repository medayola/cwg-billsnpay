<table class="body-wrap">
    <tbody>
    <tr>
        <td></td>
        <td class="container" width="600">
            <div class="content">
                <table class="main" width="100%" cellpadding="0" cellspacing="0">
                    <tbody>
                    <tr>
                        <td class="content-wrap">
                            <table cellpadding="0" cellspacing="0">
                                <tbody>

                                <#include "layout/header.ftl">

                                <tr>
                                    <td class="content-block">
                                        <br/>
                                        <span>Dear ${headers.firstName},</span>
                                    </td>
                                </tr>


                                <tr>
                                    <td class="content-block">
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
                                        If you cannot open the link above, please copy and paste this link below into
                                        your browser<br/>
                                    ${headers.mainAppUrl}/complete-registration.srf?token=${headers.token}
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
                        </td>
                    </tr>
                    </tbody>
                </table>

            <#include "layout/footer-mini.ftl">
            </div>
        </td>
        <td></td>
    </tr>
    </tbody>
</table>

<#include "layout/footer.ftl">