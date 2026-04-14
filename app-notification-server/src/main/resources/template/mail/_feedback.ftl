<#include "layout/header.ftl">

<tr>
    <td class="container-padding content" align="left">
        <br>

        <div class="title">Feedback</div>
        <br>

        <div class="body-text">

            <br/>
            <span>Dear Support,</span>
            <br/>
            <br/>
            You have just received a feedback from <br/>

            <br/><b>Email - </b> <span>${headers.requesterEmail}</span>
            <br/><b>Message - </b> <span>${headers.requesterMessage}</span>

            <br/>

            <p/>
            <p/>

            Thanks.

        <#include "layout/signature.ftl">

        </div>


    </td>
</tr>

<#include "layout/footer.ftl">