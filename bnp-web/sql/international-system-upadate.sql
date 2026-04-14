-- MySQL Workbench Synchronization
-- Generated: 2017-05-10 10:16
-- Model: New Model
-- Version: 1.0
-- Project: Name of the project
-- Author: dusty

SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0;
SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0;
SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='TRADITIONAL,ALLOW_INVALID_DATES';

ALTER TABLE `ebpp`.`bs_bill`
ADD COLUMN `currency_id` VARCHAR(40) NULL DEFAULT NULL AFTER `website`,
ADD INDEX `fk_bs_bill_1_idx` (`currency_id` ASC);

ALTER TABLE `ebpp`.`bs_donation_temp_table`
ADD COLUMN `currency_id` VARCHAR(40) NULL DEFAULT NULL AFTER `referrer_id`,
ADD INDEX `fk_bs_donation_temp_table_2_idx` (`currency_id` ASC);

ALTER TABLE `ebpp`.`bs_user_donor_pledge`
ADD COLUMN `currency_id` VARCHAR(40) NULL DEFAULT NULL AFTER `no_of_payments_made`,
ADD INDEX `fk_bs_user_donor_pledge_3_idx` (`currency_id` ASC);

CREATE TABLE IF NOT EXISTS `ebpp`.`ps_currency` (
  `id` VARCHAR(40) NOT NULL,
  `name` VARCHAR(50) NULL DEFAULT NULL,
  `code` VARCHAR(3) NULL DEFAULT NULL,
  `hex_code` VARCHAR(20) NULL DEFAULT NULL,
  `status` CHAR(1) NULL DEFAULT 'N',
  `checksum` VARCHAR(255) NULL DEFAULT NULL,
  `created_by` VARCHAR(40) NOT NULL DEFAULT 'SYSTEM',
  `created_date` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `last_modified_by` VARCHAR(40) NULL DEFAULT NULL,
  `last_modified_date` DATETIME NULL DEFAULT NULL,
  `version` BIGINT(20) NOT NULL DEFAULT '0',
  PRIMARY KEY (`id`))
ENGINE = InnoDB
DEFAULT CHARACTER SET = utf8;

CREATE TABLE IF NOT EXISTS `ebpp`.`ps_payment_method_supported_currency` (
  `id` VARCHAR(40) NOT NULL,
  `payment_method_id` VARCHAR(40) NULL DEFAULT NULL,
  `currency_id` VARCHAR(40) NULL DEFAULT NULL,
  `status` CHAR(1) NULL DEFAULT 'N',
  `checksum` VARCHAR(255) NULL DEFAULT NULL,
  `created_by` VARCHAR(40) NULL DEFAULT NULL,
  `created_date` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `last_modified_by` VARCHAR(40) NULL DEFAULT NULL,
  `last_modified_date` DATETIME NULL DEFAULT NULL,
  `version` BIGINT(20) NOT NULL DEFAULT '0',
  PRIMARY KEY (`id`),
  INDEX `fk_ps_payment_method_supported_currency_1_idx` (`payment_method_id` ASC),
  INDEX `fk_ps_payment_method_supported_currency_2_idx` (`currency_id` ASC),
  CONSTRAINT `fk_ps_payment_method_supported_currency_1`
    FOREIGN KEY (`payment_method_id`)
    REFERENCES `ebpp`.`ps_payment_method` (`id`)
    ON DELETE NO ACTION
    ON UPDATE NO ACTION,
  CONSTRAINT `fk_ps_payment_method_supported_currency_2`
    FOREIGN KEY (`currency_id`)
    REFERENCES `ebpp`.`ps_currency` (`id`)
    ON DELETE NO ACTION
    ON UPDATE NO ACTION)
ENGINE = InnoDB
DEFAULT CHARACTER SET = utf8
COMMENT = 'join table storing all the suppported currency for a particular payment method';

ALTER TABLE `ebpp`.`bs_bill`
ADD CONSTRAINT `fk_bs_bill_1`
  FOREIGN KEY (`currency_id`)
  REFERENCES `ebpp`.`ps_currency` (`id`)
  ON DELETE NO ACTION
  ON UPDATE NO ACTION;

ALTER TABLE `ebpp`.`bs_donation_temp_table`
ADD CONSTRAINT `fk_bs_donation_temp_table_2`
  FOREIGN KEY (`currency_id`)
  REFERENCES `ebpp`.`ps_currency` (`id`)
  ON DELETE NO ACTION
  ON UPDATE NO ACTION;

ALTER TABLE `ebpp`.`bs_user_donor_pledge`
ADD CONSTRAINT `fk_bs_user_donor_pledge_3`
  FOREIGN KEY (`currency_id`)
  REFERENCES `ebpp`.`ps_currency` (`id`)
  ON DELETE NO ACTION
  ON UPDATE NO ACTION;



ALTER TABLE `ebpp`.`ps_currency`
ADD COLUMN `symbol` VARCHAR(10) NULL DEFAULT NULL AFTER `version`;


INSERT INTO `ps_currency` (`id`, `name`, `code`, `hex_code`, `status`, `checksum`, `created_by`, `created_date`, `last_modified_by`, `last_modified_date`, `version`, `symbol`) VALUES
('406BA959E3524F16977951287B3A1A47', 'United States Dollars', 'USD', '&#x0024;', 'N', NULL, 'SYSTEM', '2017-05-10 10:51:55', NULL, '2017-05-10 10:51:55', 0, '$'),
('9481EAF28AA2458683E96A05670F1796', 'Nigerian Naira', 'NGN', '&#x20A6;', 'N', NULL, 'SYSTEM', '2017-05-10 10:51:55', NULL, '2017-05-10 10:51:55', 0, '₦');


 update bs_bill set currency_id = '9481EAF28AA2458683E96A05670F1796';


ALTER TABLE `ebpp`.`bs_charge`
ADD COLUMN `currency_id` VARCHAR(40) NULL DEFAULT NULL AFTER `version`,
ADD INDEX `fk_bs_charge_1_idx` (`currency_id` ASC);

ALTER TABLE `ebpp`.`bs_charge`
ADD CONSTRAINT `fk_bs_charge_1`
  FOREIGN KEY (`currency_id`)
  REFERENCES `ebpp`.`ps_currency` (`id`)
  ON DELETE NO ACTION
  ON UPDATE NO ACTION;


update bs_charge set currency_id = '9481EAF28AA2458683E96A05670F1796';


update bs_user_donor_pledge set currency_id = '9481EAF28AA2458683E96A05670F1796';



CREATE TABLE IF NOT EXISTS `ebpp`.`ps_currency_conversion_rate` (
  `id` VARCHAR(40) NOT NULL,
  `base_currency_id` VARCHAR(40) NULL DEFAULT NULL,
  `target_currency_id` VARCHAR(40) NULL DEFAULT NULL,
  `rate` DECIMAL(18,2) NULL DEFAULT NULL,
  `status` CHAR(1) NULL DEFAULT 'N',
  `checksum` VARCHAR(255) NULL DEFAULT NULL,
  `created_by` VARCHAR(40) NOT NULL DEFAULT 'SYSTEM',
  `created_date` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `last_modified_by` VARCHAR(40) NULL DEFAULT NULL,
  `last_modified_date` DATETIME NULL DEFAULT NULL,
  `version` BIGINT(20) NOT NULL DEFAULT '0',
  PRIMARY KEY (`id`),
  INDEX `fk_ps_currency_conversion_rates_1_idx` (`base_currency_id` ASC),
  INDEX `fk_ps_currency_conversion_rates_2_idx` (`target_currency_id` ASC),
  CONSTRAINT `fk_ps_currency_conversion_rates_1`
    FOREIGN KEY (`base_currency_id`)
    REFERENCES `ebpp`.`ps_currency` (`id`)
    ON DELETE NO ACTION
    ON UPDATE NO ACTION,
  CONSTRAINT `fk_ps_currency_conversion_rates_2`
    FOREIGN KEY (`target_currency_id`)
    REFERENCES `ebpp`.`ps_currency` (`id`)
    ON DELETE NO ACTION
    ON UPDATE NO ACTION)
ENGINE = InnoDB
DEFAULT CHARACTER SET = utf8
COMMENT = 'current currency conversion rates';



ALTER TABLE `ebpp`.`bs_bill_transaction`
ADD COLUMN `dynamic_currency_id` VARCHAR(40) NULL DEFAULT NULL AFTER `custom_bill_header`,
ADD INDEX `fk_bs_bill_transaction_2_idx` (`dynamic_currency_id` ASC);

ALTER TABLE `ebpp`.`bs_bill_transaction`
ADD CONSTRAINT `fk_bs_bill_transaction_2`
  FOREIGN KEY (`dynamic_currency_id`)
  REFERENCES `ebpp`.`ps_currency` (`id`)
  ON DELETE NO ACTION
  ON UPDATE NO ACTION;


CREATE TABLE IF NOT EXISTS `ebpp`.`bs_biller_backdrop` (
  `id` VARCHAR(40) NOT NULL,
  `biller_id` VARCHAR(40) NULL DEFAULT NULL,
  `app_file_path_id` VARCHAR(40) NULL DEFAULT NULL,
  `status` CHAR(1) NULL DEFAULT 'N',
  `checksum` VARCHAR(255) NULL DEFAULT NULL,
  `created_by` VARCHAR(40) NULL DEFAULT NULL,
  `created_date` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `last_modified_by` VARCHAR(40) NULL DEFAULT NULL,
  `last_modified_date` DATETIME NULL DEFAULT NULL,
  `version` BIGINT(20) NOT NULL DEFAULT '0',
  PRIMARY KEY (`id`),
  INDEX `fk_bs_biller_backdrop_1_idx` (`app_file_path_id` ASC),
  INDEX `fk_bs_biller_backdrop_2_idx` (`biller_id` ASC),
  CONSTRAINT `fk_bs_biller_backdrop_1`
    FOREIGN KEY (`app_file_path_id`)
    REFERENCES `ebpp`.`us_app_file_path` (`id`)
    ON DELETE NO ACTION
    ON UPDATE NO ACTION,
  CONSTRAINT `fk_bs_biller_backdrop_2`
    FOREIGN KEY (`biller_id`)
    REFERENCES `ebpp`.`bs_biller` (`id`)
    ON DELETE NO ACTION
    ON UPDATE NO ACTION)
ENGINE = InnoDB
DEFAULT CHARACTER SET = utf8;



INSERT INTO `us_app_file_path` (`id`, `file_name`, `file_type`, `verified`, `status`, `checksum`, `created_by`, `created_date`, `last_modified_by`, `last_modified_date`, `version`) VALUES
('56FF60744F07438F80D97FFCA0A2D92A', 'access-bank-logo', 'png', b'0', 'N', NULL, 'SYSTEM', '2017-05-10 15:58:13', NULL, '2017-05-10 15:58:13', 0);


INSERT INTO `ps_payment_method` (`id`, `name`, `description`, `additional_processing_fee_flag`, `processing_fee_percentage`, `processing_fee_flat_rate_amount`, `call_back_url`, `payment_processor_url`, `switch_transaction_response_field_name`, `app_file_path`, `status`, `checksum`, `created_by`, `created_date`, `last_modified_by`, `last_modified_date`, `version`, `processing_fee_maximum_cap`) VALUES
('DAB3BC4898024BAEAA805AF48B4D906B', 'RavePay', 'RavePay by Access bank', b'0', '3.00', '0.00', 'http://159.122.189.172:9996/app/pay/callback-payment.srf', 'http://flw-pms-dev.eu-west-1.elasticbeanstalk.com/flwv3-pug/getpaidx/api/verify', 'trxref', '56FF60744F07438F80D97FFCA0A2D92A', 'N', NULL, 'SYSTEM', '2017-05-10 15:58:13', NULL, '2017-05-10 15:58:13', 0, '999999999999999.00');


INSERT INTO `ps_payment_method_supported_currency` (`id`, `payment_method_id`, `currency_id`, `status`, `checksum`, `created_by`, `created_date`, `last_modified_by`, `last_modified_date`, `version`) VALUES
('9324AAD5ABAC4676B9C3283AEAAC43DA', 'DAB3BC4898024BAEAA805AF48B4D906B', '406BA959E3524F16977951287B3A1A47', 'N', NULL, 'SYSTEM', '2017-05-10 15:58:14', NULL, '2017-05-10 15:58:14', 0);


SET SQL_MODE=@OLD_SQL_MODE;
SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS;
SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS;
