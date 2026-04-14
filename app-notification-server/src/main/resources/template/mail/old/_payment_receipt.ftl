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
                                        <span>Dear ${headers.firstName!"Valued Customer"},</span>
                                        <#--<span>Dear ${headers.firstName},</span>-->
                                    </td>
                                </tr>


                                <tr>
                                    <td class="content-block">
                                        You have just made a payment to ${headers.billerName}.
                                        Please find the receipt of your payment in the attachment.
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