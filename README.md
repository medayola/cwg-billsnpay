git add --all && git commit -m "Initial Commit"  && git push -u origin master

git pull -v https://xupersun@bitbucket.org/CWGPLC/software-dev_billsnpay.git 


<form name="form1" action="https://sandbox.interswitchng.com/webpay/pay" method="post">

                            <input name="product_id" type="text" value="XX"/>
                            <input name="product_id" type="hidden" value="XX"/>
                            <input name="pay_item_id" type="hidden" value="XX"/>
                            <input name="amount" type="hidden" value="XXXXXXX"/>
                            <input name="currency" type="hidden" value="566"/>
                            <input name="site_redirect_url" type="hidden" value="http://abc.com /getresponse"/>
                            <input name="txn_ref" type="hidden" value="XXXAFTXXX"/>
                            <input name="hash" type="hidden" value="BB292DF9268F05CB9CBBC5E0C13CC1B13ACA34DC"/>

                        </form>


enabling file upload jsf

--- add the commons-io and commons-fileupload dependencies
--- added the filter registration bean in line JsfCustomServletContextInitializer
--- specified the uploader param jsfServletContext.setInitParameJsfCustomServletContextInitializerter("primefaces.UPLOADER", "commons");





gradle --daemon clean installDist --info

bills-and-pay/app-notification-server/build/install/app-notification-server


screen -dmS NAME bash bin/app-notification-server


https://poi.apache.org/overview.html
https://poi.apache.org/spreadsheet/how-to.html#sxssf

http://stackoverflow.com/questions/9756748/apache-poi-date-format

http://svn.apache.org/repos/asf/poi/trunk/src/examples/src/org/apache/poi/hssf/usermodel/examples/HSSFReadWrite.java

http://stackoverflow.com/questions/5794659/poi-how-do-i-set-cell-value-to-date-and-apply-default-excel-date-format


service bnp-web stop
service app-notification-server start
service app-settlement-server start