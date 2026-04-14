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
                                        <span>Dear Support,</span>
                                    </td>
                                </tr>


                                <tr>
                                    <td class="content-block">
                                        You have just received a message from <br/>

                                        <br/><b>Email - </b> <span>${headers.requesterEmail}</span>
                                        <br/><b>Name - </b> <span>${headers.requesterName}</span>
                                        <br/><b>Phone Number - </b> <span>${headers.requesterPhoneNumber}</span>
                                        <br/><b>Subject - </b> <span>${headers.requesterSubject}</span>
                                        <br/><b>Message - </b> <span>${headers.requesterMessage}</span>

                                        <br/>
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