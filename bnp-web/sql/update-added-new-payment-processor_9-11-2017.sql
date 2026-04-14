
INSERT INTO `us_app_file_path` (`id`, `file_name`, `file_type`, `verified`, `status`, `checksum`, `created_by`, `created_date`, `last_modified_by`, `last_modified_date`, `version`) VALUES
('94C44B73E0BE4035A2E4DC712C2D0993', 'access-bank-logo', 'png', b'0', 'N', NULL, 'SYSTEM', '2017-11-08 15:16:47', NULL, '2017-11-08 15:16:47', 0);



INSERT INTO `ps_payment_method` (`id`, `name`, `description`, `additional_processing_fee_flag`, `processing_fee_percentage`, `processing_fee_flat_rate_amount`, `call_back_url`, `payment_processor_url`, `switch_transaction_response_field_name`, `app_file_path`, `status`, `checksum`, `created_by`, `created_date`, `last_modified_by`, `last_modified_date`, `version`, `processing_fee_maximum_cap`) VALUES
('58E8A9835C884F8A8349493B6CA04FC4', 'Flutterwave', 'Flutterwave', b'0', '1.2', '0.00', 'http://www.billsnpay.com/app/pay/callback-payment.srf ', 'https://api.ravepay.co/flwv3-pug/getpaidx/api/verify', 'trxref', '94C44B73E0BE4035A2E4DC712C2D0993', 'N', NULL, 'SYSTEM', '2017-11-08 15:16:53', NULL, '2017-11-08 15:16:53', 0, '2000.00');

INSERT INTO `ps_payment_method_supported_currency` (`id`, `payment_method_id`, `currency_id`, `status`, `checksum`, `created_by`, `created_date`, `last_modified_by`, `last_modified_date`, `version`) VALUES
('B5EB3EC706A547EFBA45B33F0351CFD0', '58E8A9835C884F8A8349493B6CA04FC4', '9481EAF28AA2458683E96A05670F1796', 'N', NULL, 'SYSTEM', '2017-11-08 15:16:53', NULL, '2017-11-08 15:16:53', 0);



update ps_payment_method_supported_currency set status = 'D' where payment_method_id != '58E8A9835C884F8A8349493B6CA04FC4' and currency_id != '406BA959E3524F16977951287B3A1A47';

Update ps_payment_method_supported_currency set status = 'D' where id = '154015CC68E74666AE27D60773476DF8';
Update ps_payment_method_supported_currency set status = 'N' where id = 'B5EB3EC706A547EFBA45B33F0351CFD0';


SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0;
SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0;
SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='TRADITIONAL,ALLOW_INVALID_DATES';

ALTER TABLE `ebpp`.`bs_bill_transaction`
ADD COLUMN `external_service_request_flag` BIT(1) NULL DEFAULT NULL AFTER `extra_invoice_data`,
ADD COLUMN `external_service_response_message` TEXT NULL DEFAULT NULL AFTER `external_service_request_flag`,
ADD COLUMN `external_service_response_status` BIT(1) NULL DEFAULT NULL AFTER `external_service_response_message`;


ALTER TABLE `ebpp`.`bs_bill_transaction`
ADD COLUMN `manual_reversal_performed` BIT(1) NULL DEFAULT NULL AFTER `external_service_response_status`,
ADD COLUMN `manual_reversal_performed_by` VARCHAR(40) NULL DEFAULT NULL AFTER `manual_reversal_performed`,
ADD INDEX `fk_bs_bill_transaction_3_idx` (`manual_reversal_performed_by` ASC);

ALTER TABLE `ebpp`.`bs_bill_transaction`
ADD CONSTRAINT `fk_bs_bill_transaction_3`
  FOREIGN KEY (`manual_reversal_performed_by`)
  REFERENCES `ebpp`.`us_app_user` (`id`)
  ON DELETE NO ACTION
  ON UPDATE NO ACTION;


  ALTER TABLE `ebpp`.`bs_bill_transaction`
CHANGE COLUMN `external_service_request_flag` `external_service_request_flag` BIT(1) NULL DEFAULT false ,
CHANGE COLUMN `external_service_response_status` `external_service_response_status` BIT(1) NULL DEFAULT false ,
CHANGE COLUMN `manual_reversal_performed` `manual_reversal_performed` BIT(1) NULL DEFAULT false ;


ALTER TABLE `ebpp`.`bs_bill_transaction`
CHANGE COLUMN `external_service_request_flag` `external_service_request_flag` BIT(1) NULL DEFAULT false ,
CHANGE COLUMN `external_service_response_status` `external_service_response_status` BIT(1) NULL DEFAULT NULL ,
CHANGE COLUMN `manual_reversal_performed` `manual_reversal_performed` BIT(1) NULL DEFAULT false ;




SET SQL_MODE=@OLD_SQL_MODE;
SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS;
SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS;