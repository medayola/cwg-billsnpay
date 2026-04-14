<#include "layout/header.ftl">

<tr>
    <td class="container-padding content" align="left">
        <br>

        <div class="title">Pledge Receipt</div>
        <br>

        <div class="body-text">

            <br/>
            <span>Dear ${headers.firstName!"Valued Customer"},</span>
            <br/>
            <br/>
            Thank you for your recent pledge of ${headers.amount} to "${headers.billerName}" for the cause
            "${headers.billName}", to be paid on ${headers.pledgeDate}.
            <br/>

            <p/>
            <p/>

            Thanks for choosing Billsnpay.

        <#include "layout/signature.ftl">

        </div>


    </td>
</tr>



<#include "layout/footer.ftl">