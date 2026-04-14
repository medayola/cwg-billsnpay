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
                                        <h3>${headers.subject}</h3>
                                    </td>
                                </tr>
                                <tr>
                                    <td class="content-block">
                                        ${body}
                                    </td>
                                </tr>

                                <tr>

                                    <td class="content-block">
                                        <p/>
                                        <p/>
                                    </td>
                                </tr>

                                <tr>
                                    <p/>
                                    <p/>
                                    <td class="content-block">
                                        Thanks for choosing Billsnpay.
                                    </td>
                                </tr>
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