-- MySQL Workbench Synchronization
-- Generated: 2017-09-06 14:02
-- Model: New Model
-- Version: 1.0
-- Project: Name of the project
-- Author: Dusty

SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0;
SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0;
SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='TRADITIONAL,ALLOW_INVALID_DATES';

ALTER TABLE `ebpp`.`bs_bill`
ADD COLUMN `sys_revenue_type_id` VARCHAR(40) NULL DEFAULT NULL AFTER `invoice_template_id`,
ADD INDEX `fk_bs_bill_12_idx` (`sys_revenue_type_id` ASC);

ALTER TABLE `ebpp`.`ps_payment`
ADD COLUMN `custom_convinience_fee_id` VARCHAR(40) NULL DEFAULT NULL AFTER `version`,
ADD COLUMN `custom_commision_set_up_id` VARCHAR(40) NULL DEFAULT NULL AFTER `custom_convinience_fee_id`,
ADD INDEX `fk_ps_payment_fk1_idx` (`custom_commision_set_up_id` ASC),
ADD INDEX `fk_ps_payment_fk2_idx` (`custom_convinience_fee_id` ASC);

CREATE TABLE IF NOT EXISTS `ebpp`.`ps_sys_revenue_type` (
  `id` VARCHAR(40) NOT NULL,
  `name` VARCHAR(25) NOT NULL,
  `description` TEXT NULL DEFAULT NULL,
  `status` CHAR(1) NULL DEFAULT 'N',
  `checksum` VARCHAR(255) NULL DEFAULT NULL,
  `created_by` VARCHAR(40) NULL DEFAULT NULL,
  `created_date` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `last_modified_by` VARCHAR(40) NULL DEFAULT NULL,
  `last_modified_date` DATETIME NULL DEFAULT NULL,
  `version` BIGINT(20) NOT NULL DEFAULT '0',
  PRIMARY KEY (`id`),
  UNIQUE INDEX `name_UNIQUE` (`name` ASC))
ENGINE = InnoDB
DEFAULT CHARACTER SET = utf8;

CREATE TABLE IF NOT EXISTS `ebpp`.`ps_custom_bill_commision_set_up` (
  `id` VARCHAR(40) NOT NULL,
  `commision_percentage` DECIMAL(18,2) NULL DEFAULT NULL,
  `max_revenue_cap` DECIMAL(18,2) NULL DEFAULT NULL,
  `bill_id` VARCHAR(40) NULL DEFAULT NULL,
  `status` CHAR(1) NULL DEFAULT 'N',
  `checksum` VARCHAR(255) NULL DEFAULT NULL,
  `created_by` VARCHAR(40) NULL DEFAULT NULL,
  `created_date` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `last_modified_by` VARCHAR(40) NULL DEFAULT NULL,
  `last_modified_date` DATETIME NULL DEFAULT NULL,
  `version` BIGINT(20) NOT NULL DEFAULT '0',
  `currency_id` VARCHAR(40) NULL DEFAULT NULL,
  `active` BIT(1) NULL DEFAULT NULL,
  `date_activated` DATETIME NULL DEFAULT NULL,
  `date_deactivated` DATETIME NULL DEFAULT NULL,
  `activated_by` VARCHAR(40) NULL DEFAULT NULL,
  `deactivated_by` VARCHAR(40) NULL DEFAULT NULL,
  PRIMARY KEY (`id`),
  INDEX `fk_bill_commision_setup_idx` (`bill_id` ASC),
  INDEX `fk_bill_commision_setup_currency_id_idx` (`currency_id` ASC),
  INDEX `fk_bill_commision_activated_by_idx` (`activated_by` ASC),
  INDEX `fk_bill_commision_deactivated_by_idx` (`deactivated_by` ASC),
  CONSTRAINT `fk_bill_commision_setup`
    FOREIGN KEY (`bill_id`)
    REFERENCES `ebpp`.`bs_bill` (`id`)
    ON DELETE NO ACTION
    ON UPDATE NO ACTION,
  CONSTRAINT `fk_bill_commision_setup_currency_id`
    FOREIGN KEY (`currency_id`)
    REFERENCES `ebpp`.`ps_currency` (`id`)
    ON DELETE NO ACTION
    ON UPDATE NO ACTION,
  CONSTRAINT `fk_bill_commision_activated_by`
    FOREIGN KEY (`activated_by`)
    REFERENCES `ebpp`.`us_app_user` (`id`)
    ON DELETE NO ACTION
    ON UPDATE NO ACTION,
  CONSTRAINT `fk_bill_commision_deactivated_by`
    FOREIGN KEY (`deactivated_by`)
    REFERENCES `ebpp`.`us_app_user` (`id`)
    ON DELETE NO ACTION
    ON UPDATE NO ACTION)
ENGINE = InnoDB
DEFAULT CHARACTER SET = utf8;

CREATE TABLE IF NOT EXISTS `ebpp`.`ps_custom_bill_convinience_fee` (
  `id` INT(11) NOT NULL,
  `convinience_amount` DECIMAL(18,2) NULL DEFAULT NULL,
  `bill_id` VARCHAR(40) NULL DEFAULT NULL,
  `active` BIT(1) NULL DEFAULT NULL,
  `date_activated` DATETIME NULL DEFAULT NULL,
  `date_deactivated` DATETIME NULL DEFAULT NULL,
  `activated_by` VARCHAR(40) NULL DEFAULT NULL,
  `deactivated_by` VARCHAR(40) NULL DEFAULT NULL,
  `status` CHAR(1) NULL DEFAULT 'N',
  `checksum` VARCHAR(255) NULL DEFAULT NULL,
  `created_by` VARCHAR(40) NULL DEFAULT NULL,
  `created_date` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `last_modified_by` VARCHAR(40) NULL DEFAULT NULL,
  `last_modified_date` DATETIME NULL DEFAULT NULL,
  `version` BIGINT(20) NOT NULL DEFAULT '0',
  `currency_id` VARCHAR(40) NULL DEFAULT NULL,
  PRIMARY KEY (`id`),
  INDEX `fk_custom_convinience_fee_bill_idx` (`bill_id` ASC),
  INDEX `fk_custom_convinience_fee_activated_by_idx` (`activated_by` ASC),
  INDEX `fk_custom_convinience_fee_deactivated_by_idx` (`deactivated_by` ASC),
  INDEX `fk_custom_convi_currency_id_idx` (`currency_id` ASC),
  CONSTRAINT `fk_custom_convinience_fee_bill`
    FOREIGN KEY (`bill_id`)
    REFERENCES `ebpp`.`bs_bill` (`id`)
    ON DELETE NO ACTION
    ON UPDATE NO ACTION,
  CONSTRAINT `fk_custom_convinience_fee_activated_by`
    FOREIGN KEY (`activated_by`)
    REFERENCES `ebpp`.`us_app_user` (`id`)
    ON DELETE NO ACTION
    ON UPDATE NO ACTION,
  CONSTRAINT `fk_custom_convinience_fee_deactivated_by`
    FOREIGN KEY (`deactivated_by`)
    REFERENCES `ebpp`.`us_app_user` (`id`)
    ON DELETE NO ACTION
    ON UPDATE NO ACTION,
  CONSTRAINT `fk_custom_convi_currency_id`
    FOREIGN KEY (`currency_id`)
    REFERENCES `ebpp`.`ps_currency` (`id`)
    ON DELETE NO ACTION
    ON UPDATE NO ACTION)
ENGINE = InnoDB
DEFAULT CHARACTER SET = utf8;

ALTER TABLE `ebpp`.`bs_bill`
ADD CONSTRAINT `fk_bs_bill_12`
  FOREIGN KEY (`sys_revenue_type_id`)
  REFERENCES `ebpp`.`ps_sys_revenue_type` (`id`)
  ON DELETE NO ACTION
  ON UPDATE NO ACTION;

ALTER TABLE `ebpp`.`ps_payment`
ADD CONSTRAINT `fk_ps_payment_fk1`
  FOREIGN KEY (`custom_commision_set_up_id`)
  REFERENCES `ebpp`.`ps_custom_bill_commision_set_up` (`id`)
  ON DELETE NO ACTION
  ON UPDATE NO ACTION,
ADD CONSTRAINT `fk_ps_payment_fk2`
  FOREIGN KEY (`custom_convinience_fee_id`)
  REFERENCES `ebpp`.`ps_custom_bill_convinience_fee` (`bill_id`)
  ON DELETE NO ACTION
  ON UPDATE NO ACTION;


  ALTER TABLE `ebpp`.`ps_payment`
DROP FOREIGN KEY `fk_ps_payment_fk1`;

ALTER TABLE `ebpp`.`ps_custom_bill_commision_set_up`
CHANGE COLUMN `commision_percentage` `commission_percentage` DECIMAL(18,2) NULL DEFAULT NULL , RENAME TO  `ebpp`.`ps_custom_bill_commission_set_up` ;

ALTER TABLE `ebpp`.`ps_payment`
ADD CONSTRAINT `fk_ps_payment_fk1`
  FOREIGN KEY (`custom_commision_set_up_id`)
  REFERENCES `ebpp`.`ps_custom_bill_commission_set_up` (`id`)
  ON DELETE NO ACTION
  ON UPDATE NO ACTION;


ALTER TABLE `ebpp`.`ps_payment`
DROP FOREIGN KEY `fk_ps_payment_fk2`;

ALTER TABLE `ebpp`.`ps_custom_bill_convinience_fee`
CHANGE COLUMN `convinience_amount` `convenience_amount` DECIMAL(18,2) NULL DEFAULT NULL , RENAME TO  `ebpp`.`ps_custom_bill_convenience_fee` ;

ALTER TABLE `ebpp`.`ps_payment`
ADD CONSTRAINT `fk_ps_payment_fk2`
  FOREIGN KEY (`custom_convinience_fee_id`)
  REFERENCES `ebpp`.`ps_custom_bill_convenience_fee` (`bill_id`)
  ON DELETE NO ACTION
  ON UPDATE NO ACTION;


ALTER TABLE `ebpp`.`ps_payment`
DROP FOREIGN KEY `fk_ps_payment_fk1`,
DROP FOREIGN KEY `fk_ps_payment_fk2`;

ALTER TABLE `ebpp`.`ps_payment`
CHANGE COLUMN `custom_convinience_fee_id` `custom_convenience_fee_id` VARCHAR(40) NULL DEFAULT NULL ,
CHANGE COLUMN `custom_commision_set_up_id` `custom_commission_set_up_id` VARCHAR(40) NULL DEFAULT NULL ;

ALTER TABLE `ebpp`.`ps_payment`
ADD CONSTRAINT `fk_ps_payment_fk1`
  FOREIGN KEY (`custom_commission_set_up_id`)
  REFERENCES `ebpp`.`ps_custom_bill_commission_set_up` (`id`)
  ON DELETE NO ACTION
  ON UPDATE NO ACTION,
ADD CONSTRAINT `fk_ps_payment_fk2`
  FOREIGN KEY (`custom_convenience_fee_id`)
  REFERENCES `ebpp`.`ps_custom_bill_convenience_fee` (`bill_id`)
  ON DELETE NO ACTION
  ON UPDATE NO ACTION;


INSERT INTO `ps_sys_revenue_type` (`id`, `name`, `description`, `status`, `checksum`, `created_by`, `created_date`, `last_modified_by`, `last_modified_date`, `version`) VALUES
('0C7DA442DC86468BB158B27F8A6AE919', 'Convenience Fee', 'Revenue to be made by a Convenience fee which will be charged to the customer', 'N', NULL, 'SYSTEM', '2017-09-07 13:03:54', NULL, '2017-09-07 13:03:54', 0),
('D14D4F8DCD274226BD97C0A208F091BB', 'Commission', 'revenue to made from a Commission amount, which will be deducted from the total bill amount', 'N', NULL, 'SYSTEM', '2017-09-07 13:03:59', NULL, '2017-09-07 13:03:59', 0);

update bs_bill set `sys_revenue_type_id` = '0C7DA442DC86468BB158B27F8A6AE919';



ALTER TABLE `ebpp`.`ps_custom_bill_convenience_fee`
  CHANGE COLUMN `id` `id` VARCHAR(40) NOT NULL ;


ALTER TABLE `ebpp`.`bs_service`
  ADD COLUMN `service_client_id` VARCHAR(100) NULL DEFAULT NULL AFTER `description`;



ALTER TABLE `ebpp`.`bs_biller`
  ADD COLUMN `verified` BIT(1) NULL DEFAULT NULL AFTER `back_drop_file_path_id`;

update `ebpp`.`bs_biller` set verified = true;



SET SQL_MODE=@OLD_SQL_MODE;
SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS;
SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS;
