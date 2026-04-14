-- MySQL Workbench Synchronization
-- Generated: 2017-05-30 12:28
-- Model: New Model
-- Version: 1.0
-- Project: Name of the project
-- Author: dusty

SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0;
SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0;
SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='TRADITIONAL,ALLOW_INVALID_DATES';

ALTER TABLE `ebpp`.`bs_bill` 
ADD COLUMN `hidden_bill_flag` TINYINT(1) NULL DEFAULT NULL AFTER `due_email_reminder_template_id`;

CREATE TABLE IF NOT EXISTS `ebpp`.`bs_service` (
  `id` VARCHAR(40) NOT NULL,
  `name` VARCHAR(255) NULL DEFAULT NULL,
  `bill_id` VARCHAR(40) NULL DEFAULT NULL,
  `unit_amount` DECIMAL(18,2) NULL DEFAULT NULL,
  `call_back_url` TEXT NULL DEFAULT NULL,
  `service_type_id` VARCHAR(40) NULL DEFAULT NULL,
  `linked_bill_id` VARCHAR(40) NULL DEFAULT NULL,
  `manual_receipt_required` CHAR NULL DEFAULT NULL,
  `usage_time_measurement` VARCHAR(40) NULL DEFAULT NULL,
  `unit_dynamic_item_json` TEXT NULL DEFAULT NULL,
  `status` CHAR(1) NULL DEFAULT 'N',
  `checksum` VARCHAR(255) NULL DEFAULT NULL,
  `created_by` VARCHAR(40) NULL DEFAULT NULL,
  `created_date` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `last_modified_by` VARCHAR(40) NULL DEFAULT NULL,
  `last_modified_date` DATETIME NULL DEFAULT NULL,
  `version` BIGINT(20) NOT NULL DEFAULT '0',
  `app_file_path_id` VARCHAR(40) NULL DEFAULT NULL,
  PRIMARY KEY (`id`),
  INDEX `fk_bs_service_1_idx` (`service_type_id` ASC),
  INDEX `fk_bs_service_2_idx` (`bill_id` ASC),
  INDEX `fk_bs_service_3_idx` (`linked_bill_id` ASC),
  UNIQUE INDEX `bill_id_UNIQUE` (`bill_id` ASC),
  INDEX `fk_bs_service_4_idx` (`app_file_path_id` ASC),
  CONSTRAINT `fk_bs_service_1`
    FOREIGN KEY (`service_type_id`)
    REFERENCES `ebpp`.`bs_service_type` (`id`)
    ON DELETE NO ACTION
    ON UPDATE NO ACTION,
  CONSTRAINT `fk_bs_service_2`
    FOREIGN KEY (`bill_id`)
    REFERENCES `ebpp`.`bs_bill` (`id`)
    ON DELETE NO ACTION
    ON UPDATE NO ACTION,
  CONSTRAINT `fk_bs_service_3`
    FOREIGN KEY (`linked_bill_id`)
    REFERENCES `ebpp`.`bs_bill` (`id`)
    ON DELETE NO ACTION
    ON UPDATE NO ACTION,
  CONSTRAINT `fk_bs_service_4`
    FOREIGN KEY (`app_file_path_id`)
    REFERENCES `ebpp`.`bs_bill_app_file_path` (`id`)
    ON DELETE NO ACTION
    ON UPDATE NO ACTION)
ENGINE = InnoDB
DEFAULT CHARACTER SET = utf8;

CREATE TABLE IF NOT EXISTS `ebpp`.`bs_service_type` (
  `id` VARCHAR(40) NOT NULL,
  `name` VARCHAR(40) NULL DEFAULT NULL,
  `description` TEXT NULL DEFAULT NULL,
  `status` CHAR(1) NULL DEFAULT 'N',
  `checksum` VARCHAR(255) NULL DEFAULT NULL,
  `created_by` VARCHAR(40) NULL DEFAULT NULL,
  `created_date` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `last_modified_by` VARCHAR(40) NULL DEFAULT NULL,
  `last_modified_date` DATETIME NULL DEFAULT NULL,
  `version` BIGINT(20) NOT NULL DEFAULT '0',
  PRIMARY KEY (`id`))
ENGINE = InnoDB
DEFAULT CHARACTER SET = utf8;

CREATE TABLE IF NOT EXISTS `ebpp`.`bs_service_wallet` (
  `id` VARCHAR(40) NOT NULL,
  `deposit_transaction_id` VARCHAR(40) NULL DEFAULT NULL,
  `service_id` VARCHAR(40) NULL DEFAULT NULL,
  `expected_usage_count` INT(11) NULL DEFAULT NULL,
  `usage_count` INT(11) NULL DEFAULT NULL,
  `status` CHAR(1) NULL DEFAULT 'N',
  `checksum` VARCHAR(255) NULL DEFAULT NULL,
  `created_by` VARCHAR(40) NULL DEFAULT NULL,
  `created_date` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `last_modified_by` VARCHAR(40) NULL DEFAULT NULL,
  `last_modified_date` DATETIME NULL DEFAULT NULL,
  `version` BIGINT(20) NOT NULL DEFAULT '0',
  PRIMARY KEY (`id`),
  INDEX `fk_bs_service_wallet_1_idx` (`deposit_transaction_id` ASC),
  INDEX `fk_bs_service_wallet_2_idx` (`service_id` ASC),
  CONSTRAINT `fk_bs_service_wallet_1`
    FOREIGN KEY (`deposit_transaction_id`)
    REFERENCES `ebpp`.`bs_bill_transaction` (`id`)
    ON DELETE NO ACTION
    ON UPDATE NO ACTION,
  CONSTRAINT `fk_bs_service_wallet_2`
    FOREIGN KEY (`service_id`)
    REFERENCES `ebpp`.`bs_service` (`id`)
    ON DELETE NO ACTION
    ON UPDATE NO ACTION)
ENGINE = InnoDB
DEFAULT CHARACTER SET = utf8;

CREATE TABLE IF NOT EXISTS `ebpp`.`bs_service_wallet_transaction` (
  `id` VARCHAR(40) NOT NULL,
  `service_wallet_id` VARCHAR(40) NULL DEFAULT NULL,
  `bill_transaction_id` VARCHAR(40) NULL DEFAULT NULL,
  `usage_count_index` INT(11) NULL DEFAULT NULL,
  `status` CHAR(1) NULL DEFAULT 'N',
  `checksum` VARCHAR(255) NULL DEFAULT NULL,
  `created_by` VARCHAR(40) NULL DEFAULT NULL,
  `created_date` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `last_modified_by` VARCHAR(40) NULL DEFAULT NULL,
  `last_modified_date` DATETIME NULL DEFAULT NULL,
  `version` BIGINT(20) NOT NULL DEFAULT '0',
  PRIMARY KEY (`id`),
  INDEX `fk_bs_service_wallet_transaction_1_idx` (`service_wallet_id` ASC),
  INDEX `fk_bs_service_wallet_transaction_2_idx` (`bill_transaction_id` ASC),
  CONSTRAINT `fk_bs_service_wallet_transaction_1`
    FOREIGN KEY (`service_wallet_id`)
    REFERENCES `ebpp`.`bs_service_wallet` (`id`)
    ON DELETE NO ACTION
    ON UPDATE NO ACTION,
  CONSTRAINT `fk_bs_service_wallet_transaction_2`
    FOREIGN KEY (`bill_transaction_id`)
    REFERENCES `ebpp`.`bs_bill_transaction` (`id`)
    ON DELETE NO ACTION
    ON UPDATE NO ACTION)
ENGINE = InnoDB
DEFAULT CHARACTER SET = utf8;


ALTER TABLE `ebpp`.`bs_service`
  DROP FOREIGN KEY `fk_bs_service_4`;

ALTER TABLE `ebpp`.`bs_service`
  ADD CONSTRAINT `fk_bs_service_4`
FOREIGN KEY (`app_file_path_id`)
REFERENCES `ebpp`.`us_app_file_path` (`id`)
  ON DELETE NO ACTION
  ON UPDATE NO ACTION;



ALTER TABLE `ebpp`.`bs_service`
  ADD COLUMN `minimum_amount` DECIMAL(18,2) NULL DEFAULT NULL AFTER `app_file_path_id`,
  ADD COLUMN `maximum_amount` DECIMAL(18,2) NULL DEFAULT NULL AFTER `minimum_amount`;

update bs_bill set hidden_bill_flag = false;


INSERT INTO `bs_service_type` (`id`, `name`, `description`, `status`, `checksum`, `created_by`, `created_date`, `last_modified_by`, `last_modified_date`, `version`) VALUES
  ('6575BE1C88FA48B5B54C6A759585479A', 'Adhoc', 'Utility service for users to pay for predefined services, can either use a call back or not ', 'N', NULL, 'SYSTEM', '2017-05-30 13:54:17', NULL, '2017-05-30 13:54:17', 0),
  ('B8E5032516B8415FAB9400FD17F5EF58', 'Linked', 'Linked, linked to a system already defined system template, users can use this to offset their bills as they are paid. does not support call back integration ', 'N', NULL, 'SYSTEM', '2017-05-30 13:54:17', NULL, '2017-05-30 13:54:17', 0);

ALTER TABLE `ebpp`.`bs_service`
  ADD COLUMN `service_identifier_name` VARCHAR(70) NULL DEFAULT NULL AFTER `maximum_amount`;

ALTER TABLE `ebpp`.`bs_service`
  ADD COLUMN `identifier_validation_url` TEXT NULL DEFAULT NULL AFTER `service_identifier_name`,
  ADD COLUMN `service_generated_key` TEXT NULL DEFAULT NULL AFTER `identifier_validation_url`;


ALTER TABLE `ebpp`.`bs_biller`
  ADD COLUMN `short_name` VARCHAR(50) NULL DEFAULT NULL AFTER `biller_type`,
  ADD UNIQUE INDEX `short_name_UNIQUE` (`short_name` ASC);


ALTER TABLE `ebpp`.`bs_service`
  ADD COLUMN `description` TEXT NULL DEFAULT NULL AFTER `service_generated_key`;


CREATE TABLE IF NOT EXISTS `ebpp`.`bs_service_temp` (
  `id` VARCHAR(40) NOT NULL,
  `request_json` TEXT NULL DEFAULT NULL,
  `status` CHAR(1) NULL DEFAULT 'N',
  `checksum` VARCHAR(255) NULL DEFAULT NULL,
  `created_by` VARCHAR(40) NULL DEFAULT NULL,
  `created_date` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `last_modified_by` VARCHAR(40) NULL DEFAULT NULL,
  `last_modified_date` DATETIME NULL DEFAULT NULL,
  `version` BIGINT(20) NOT NULL DEFAULT '0',
  `amount` DECIMAL(18,2) NULL DEFAULT NULL,
  PRIMARY KEY (`id`))
  ENGINE = InnoDB
  DEFAULT CHARACTER SET = utf8;


ALTER TABLE `ebpp`.`bs_bill_transaction`
  ADD COLUMN `extra_receipt_data` TEXT NULL DEFAULT NULL AFTER `dynamic_currency_id`;


--here

CREATE TABLE IF NOT EXISTS `ebpp`.`ps_switch_payment_response_track_job` (
  `id` VARCHAR(40) NOT NULL,
  `switch_bill_payment_id` VARCHAR(40) NULL DEFAULT NULL,
  `trigger_time` DATETIME NULL DEFAULT NULL,
  `retry_count` INT(11) NULL DEFAULT NULL,
  `status` CHAR(1) NULL DEFAULT 'N',
  `checksum` VARCHAR(255) NULL DEFAULT NULL,
  `created_by` VARCHAR(40) NULL DEFAULT NULL,
  `created_date` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `last_modified_by` VARCHAR(40) NULL DEFAULT NULL,
  `last_modified_date` DATETIME NULL DEFAULT NULL,
  `version` BIGINT(20) NOT NULL DEFAULT '0',
  PRIMARY KEY (`id`),
  UNIQUE INDEX `switch_bill_payment_id_UNIQUE` (`switch_bill_payment_id` ASC),
  CONSTRAINT `fk_ps_switch_payment_response_track_job_1`
  FOREIGN KEY (`switch_bill_payment_id`)
  REFERENCES `ebpp`.`ps_switch_bill_payment` (`id`)
    ON DELETE NO ACTION
    ON UPDATE NO ACTION)
  ENGINE = InnoDB
  DEFAULT CHARACTER SET = utf8
  COMMENT = 'switch payment response job track, post track job is kept here, where we track the status of a transaction until we get a response from there server\n';


ALTER TABLE `ebpp`.`bs_donation_temp_table`
  ADD COLUMN `switch_transaction_id` VARCHAR(40) NULL DEFAULT NULL AFTER `currency_id`;

ALTER TABLE `ebpp`.`bs_service_temp`
  ADD COLUMN `switch_transaction_id` VARCHAR(40) NULL DEFAULT NULL AFTER `amount`;



ALTER TABLE `ebpp`.`ps_switch_bill_payment`
ADD COLUMN `original_amount` VARCHAR(50) NULL DEFAULT NULL AFTER `version`;



ALTER TABLE `ebpp`.`bs_biller`
ADD COLUMN `back_drop_file_path_id` VARCHAR(40) NULL DEFAULT NULL AFTER `short_name`,
ADD INDEX `fk_bs_biller_3_idx` (`back_drop_file_path_id` ASC);

ALTER TABLE `ebpp`.`bs_biller`
ADD CONSTRAINT `fk_bs_biller_3`
  FOREIGN KEY (`back_drop_file_path_id`)
  REFERENCES `ebpp`.`us_app_file_path` (`id`)
  ON DELETE NO ACTION
  ON UPDATE NO ACTION;





SET SQL_MODE=@OLD_SQL_MODE;
SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS;
SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS;
