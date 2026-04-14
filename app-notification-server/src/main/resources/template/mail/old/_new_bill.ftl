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
                                    ${headers.billerName} just added a new bill to your account. Please click on the URL
                                        below to view bill
                                        <br/>
                                        <br/>

                                        <a class="btn btn-primary"
                                           href="${headers.mainAppUrl}/quickpay.srf?billRef=${headers.billRef}"
                                           target="_top">
                                            View bill
                                        </a>
                                        <br/>
                                        <br/>
                                        If you cannot open the link above, please copy and paste this link below into
                                        your browser<br/>
                                    ${headers.mainAppUrl}/quickpay.srf?billRef=${headers.billRef}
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