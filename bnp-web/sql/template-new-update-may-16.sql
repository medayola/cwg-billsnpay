-- MySQL Workbench Synchronization
-- Generated: 2017-05-16 12:11
-- Model: New Model
-- Version: 1.0
-- Project: Name of the project
-- Author: dusty

SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0;
SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0;
SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='TRADITIONAL,ALLOW_INVALID_DATES';

ALTER TABLE `ebpp`.`bs_bill` 
ADD COLUMN `sms_reminder_template_id` VARCHAR(40) NULL DEFAULT NULL AFTER `currency_id`,
ADD COLUMN `new_bill_email_template_id` VARCHAR(40) NULL DEFAULT NULL AFTER `sms_reminder_template_id`,
ADD COLUMN `due_sms_reminder_template_id` VARCHAR(40) NULL DEFAULT NULL AFTER `new_bill_email_template_id`,
ADD COLUMN `receipt_template_id` VARCHAR(40) NULL DEFAULT NULL AFTER `due_sms_reminder_template_id`,
ADD COLUMN `new_bill_sms_template_id` VARCHAR(40) NULL DEFAULT NULL AFTER `receipt_template_id`,
ADD INDEX `fk_bs_bill_2_idx` (`sms_reminder_template_id` ASC),
ADD INDEX `fk_bs_bill_3_idx` (`new_bill_email_template_id` ASC),
ADD INDEX `fk_bs_bill_4_idx` (`due_sms_reminder_template_id` ASC),
ADD INDEX `fk_bs_bill_5_idx` (`receipt_template_id` ASC),
ADD INDEX `fk_bs_bill_6_idx` (`due_sms_reminder_template_id` ASC),
ADD INDEX `fk_bs_bill_7_idx` (`new_bill_sms_template_id` ASC);

CREATE TABLE IF NOT EXISTS `ebpp`.`bs_template` (
  `id` VARCHAR(40) NOT NULL,
  `name` VARCHAR(40) NULL DEFAULT NULL,
  `biller_id` VARCHAR(40) NULL DEFAULT NULL,
  `default_flag` CHAR NULL DEFAULT NULL,
  `app_file_path_id` VARCHAR(40) NULL DEFAULT NULL,
  `status` CHAR(1) NULL DEFAULT 'N',
  `checksum` VARCHAR(255) NULL DEFAULT NULL,
  `created_by` VARCHAR(40) NULL DEFAULT NULL,
  `created_date` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `last_modified_by` VARCHAR(40) NULL DEFAULT NULL,
  `last_modified_date` DATETIME NULL DEFAULT NULL,
  `version` BIGINT(20) NOT NULL DEFAULT '0',
  `template_type_id` VARCHAR(40) NULL DEFAULT NULL,
  PRIMARY KEY (`id`),
  INDEX `fk_bs_template_1_idx` (`biller_id` ASC),
  INDEX `fk_bs_template_2_idx` (`app_file_path_id` ASC),
  INDEX `fk_bs_template_3_idx` (`template_type_id` ASC),
  CONSTRAINT `fk_bs_template_1`
    FOREIGN KEY (`biller_id`)
    REFERENCES `ebpp`.`bs_biller` (`id`)
    ON DELETE NO ACTION
    ON UPDATE NO ACTION,
  CONSTRAINT `fk_bs_template_2`
    FOREIGN KEY (`app_file_path_id`)
    REFERENCES `ebpp`.`us_app_file_path` (`id`)
    ON DELETE NO ACTION
    ON UPDATE NO ACTION,
  CONSTRAINT `fk_bs_template_3`
    FOREIGN KEY (`template_type_id`)
    REFERENCES `ebpp`.`bs_template_type` (`id`)
    ON DELETE NO ACTION
    ON UPDATE NO ACTION)
ENGINE = InnoDB
DEFAULT CHARACTER SET = utf8;

CREATE TABLE IF NOT EXISTS `ebpp`.`bs_template_type` (
  `id` VARCHAR(40) NOT NULL,
  `name` VARCHAR(60) NULL DEFAULT NULL,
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

ALTER TABLE `ebpp`.`bs_bill` 
ADD CONSTRAINT `fk_bs_bill_2`
  FOREIGN KEY (`sms_reminder_template_id`)
  REFERENCES `ebpp`.`bs_template` (`id`)
  ON DELETE NO ACTION
  ON UPDATE NO ACTION,
ADD CONSTRAINT `fk_bs_bill_3`
  FOREIGN KEY (`new_bill_email_template_id`)
  REFERENCES `ebpp`.`bs_template` (`id`)
  ON DELETE NO ACTION
  ON UPDATE NO ACTION,
ADD CONSTRAINT `fk_bs_bill_4`
  FOREIGN KEY (`due_sms_reminder_template_id`)
  REFERENCES `ebpp`.`bs_template` (`id`)
  ON DELETE NO ACTION
  ON UPDATE NO ACTION,
ADD CONSTRAINT `fk_bs_bill_5`
  FOREIGN KEY (`receipt_template_id`)
  REFERENCES `ebpp`.`bs_template` (`id`)
  ON DELETE NO ACTION
  ON UPDATE NO ACTION,
ADD CONSTRAINT `fk_bs_bill_6`
  FOREIGN KEY (`due_sms_reminder_template_id`)
  REFERENCES `ebpp`.`bs_template` (`id`)
  ON DELETE NO ACTION
  ON UPDATE NO ACTION,
ADD CONSTRAINT `fk_bs_bill_7`
  FOREIGN KEY (`new_bill_sms_template_id`)
  REFERENCES `ebpp`.`bs_template` (`id`)
  ON DELETE NO ACTION
  ON UPDATE NO ACTION;


ALTER TABLE `ebpp`.`bs_bill`
  DROP FOREIGN KEY `fk_bs_bill_6`;

ALTER TABLE `ebpp`.`bs_bill`
  DROP INDEX `fk_bs_bill_6_idx` ;

ALTER TABLE `ebpp`.`bs_template`
  CHANGE COLUMN `name` `name` VARCHAR(255) NULL DEFAULT NULL ;

ALTER TABLE `ebpp`.`bs_bill`
  ADD COLUMN `email_reminder_template_id` VARCHAR(40) NULL DEFAULT NULL AFTER `new_bill_sms_template_id`,
  ADD COLUMN `due_email_reminder_template_id` VARCHAR(40) NULL DEFAULT NULL AFTER `email_reminder_template_id`,
  ADD INDEX `fk_bs_bill_6_idx` (`email_reminder_template_id` ASC),
  ADD INDEX `fk_bs_bill_8_idx` (`due_email_reminder_template_id` ASC);

ALTER TABLE `ebpp`.`bs_bill`
  ADD CONSTRAINT `fk_bs_bill_6`
FOREIGN KEY (`email_reminder_template_id`)
REFERENCES `ebpp`.`bs_template` (`id`)
  ON DELETE NO ACTION
  ON UPDATE NO ACTION,
  ADD CONSTRAINT `fk_bs_bill_8`
FOREIGN KEY (`due_email_reminder_template_id`)
REFERENCES `ebpp`.`bs_template` (`id`)
  ON DELETE NO ACTION
  ON UPDATE NO ACTION;





INSERT INTO `us_app_file_path` (`id`, `file_name`, `file_type`, `verified`, `status`, `checksum`, `created_by`, `created_date`, `last_modified_by`, `last_modified_date`, `version`) VALUES
  ('3F94B8FC0FC543B18E1990FD71F42DB9', 'new_bill_sms', 'ftl', b'0', 'N', NULL, 'SYSTEM', '2017-05-16 14:19:31', NULL, '2017-05-16 14:19:31', 0),
  ('49388F4AB0C54764A30679CFC4C80B6B', 'new_email_alert', 'ftl', b'0', 'N', NULL, 'SYSTEM', '2017-05-16 14:19:31', NULL, '2017-05-16 14:19:31', 0),
  ('62FC91C26AE64347834632DD934C0652', 'due_sms_alert', 'ftl', b'0', 'N', NULL, 'SYSTEM', '2017-05-16 14:19:31', NULL, '2017-05-16 14:19:31', 0),
  ('6A6CEAE2D6F344BAB06E5D782BCB45C0', 'payment_receipt', 'ftl', b'0', 'N', NULL, 'SYSTEM', '2017-05-16 14:19:31', NULL, '2017-05-16 14:19:31', 0),
  ('6F69E250E4164FA0A2AA834D72450385', 'due_email_alert', 'ftl', b'0', 'N', NULL, 'SYSTEM', '2017-05-16 14:19:31', NULL, '2017-05-16 14:19:31', 0),
  ('930146F0649D4D62A88627521AB6E729', 'sms_reminder', 'ftl', b'0', 'N', NULL, 'SYSTEM', '2017-05-16 14:19:31', NULL, '2017-05-16 14:19:31', 0),
  ('F318B4C25D044CD0AD4F7836114C14D4', 'email_reminder', 'ftl', b'0', 'N', NULL, 'SYSTEM', '2017-05-16 14:19:31', NULL, '2017-05-16 14:19:31', 0),
  ('9F8153D1D3F74550B4006E14A911B811', 'test-template', 'ftl', b'0', 'N', NULL, 'SYSTEM', '2017-05-16 13:32:05', NULL, '2017-05-16 13:32:05', 0);



INSERT INTO `bs_template_type` (`id`, `name`, `status`, `checksum`, `created_by`, `created_date`, `last_modified_by`, `last_modified_date`, `version`) VALUES
  ('0E8ECC6371324B5E8127F4CBF0033296', 'PAYMENT RECEIPT', 'N', NULL, 'SYSTEM', '2017-05-16 12:45:29', NULL, '2017-05-16 12:45:29', 0),
  ('38918767A8724ABA869A1E036E21DBFF', 'NEW BILL SMS ALERT', 'N', NULL, 'SYSTEM', '2017-05-16 12:45:29', NULL, '2017-05-16 12:45:29', 0),
  ('629024D18C61451FAF39E66836CD7E8E', 'DUE REMINDER EMAIL ALERT', 'N', NULL, 'SYSTEM', '2017-05-16 12:45:29', NULL, '2017-05-16 12:45:29', 0),
  ('A8DFB5B866AA4FF8B683D00FA65DE3E0', 'NEW BILL EMAIL ALERT', 'N', NULL, 'SYSTEM', '2017-05-16 12:45:29', NULL, '2017-05-16 12:45:29', 0),
  ('B49D6DB658764258B003DDD1273DFDEC', 'DUE REMINDER SMS ALERT', 'N', NULL, 'SYSTEM', '2017-05-16 12:45:29', NULL, '2017-05-16 12:45:29', 0),
  ('C0B166BD6709442AA935FE7E6E6C4FEA', 'REMINDER EMAIL ALERT', 'N', NULL, 'SYSTEM', '2017-05-16 12:45:29', NULL, '2017-05-16 12:45:29', 0),
  ('EB40597462204F9A82BE8DE4D9741B90', 'REMINDER SMS ALERT', 'N', NULL, 'SYSTEM', '2017-05-16 12:45:29', NULL, '2017-05-16 12:45:29', 0);

INSERT INTO `bs_template` (`id`, `name`, `biller_id`, `default_flag`, `app_file_path_id`, `status`, `checksum`, `created_by`, `created_date`, `last_modified_by`, `last_modified_date`, `version`, `template_type_id`) VALUES
  ('3FA380FE7F024C689F0450C0BBD6E173', 'EMAIL ALERT REMINDER(Default)', NULL, 'Y', 'F318B4C25D044CD0AD4F7836114C14D4', 'N', NULL, 'SYSTEM', '2017-05-16 14:19:31', NULL, '2017-05-16 14:19:31', 0, 'C0B166BD6709442AA935FE7E6E6C4FEA'),
  ('96141E2186724CFF99597F00DCC31FE8', 'SMS ALERT REMINDER(Default)', NULL, 'Y', '930146F0649D4D62A88627521AB6E729', 'N', NULL, 'SYSTEM', '2017-05-16 14:19:31', NULL, '2017-05-16 14:19:31', 0, 'EB40597462204F9A82BE8DE4D9741B90'),
  ('B2D050F018E74CAA8CCD435877C0815D', 'NEW BILL SMS (Default)', NULL, 'Y', '3F94B8FC0FC543B18E1990FD71F42DB9', 'N', NULL, 'SYSTEM', '2017-05-16 14:19:31', NULL, '2017-05-16 14:19:31', 0, '38918767A8724ABA869A1E036E21DBFF'),
  ('C1DC8FA3D2FA47119EF33A40BF28A1D5', 'Receipt(Default)', NULL, 'Y', '6A6CEAE2D6F344BAB06E5D782BCB45C0', 'N', NULL, 'SYSTEM', '2017-05-16 14:19:31', NULL, '2017-05-16 14:19:31', 0, '0E8ECC6371324B5E8127F4CBF0033296'),
  ('CF357EB70E4D46E5A603074042AAC2CE', 'DUE SMS ALERT(Default)', NULL, 'Y', '62FC91C26AE64347834632DD934C0652', 'N', NULL, 'SYSTEM', '2017-05-16 14:19:31', NULL, '2017-05-16 14:19:31', 0, 'B49D6DB658764258B003DDD1273DFDEC'),
  ('DE2312983882497BAE9E7314FF8191E8', 'NEW BILL EMAIL ALERT(Default)', NULL, 'Y', '49388F4AB0C54764A30679CFC4C80B6B', 'N', NULL, 'SYSTEM', '2017-05-16 14:19:31', NULL, '2017-05-16 14:19:31', 0, 'A8DFB5B866AA4FF8B683D00FA65DE3E0'),
  ('FADD7EF5E5BD4B0E8E14B5518BA909A0', 'DUE EMAIL ALERT(Default)', NULL, 'Y', '6F69E250E4164FA0A2AA834D72450385', 'N', NULL, 'SYSTEM', '2017-05-16 14:19:31', NULL, '2017-05-16 14:19:31', 0, '629024D18C61451FAF39E66836CD7E8E');


update bs_bill set
  sms_reminder_template_id = '96141E2186724CFF99597F00DCC31FE8' ,
  new_bill_email_template_id = 'DE2312983882497BAE9E7314FF8191E8',
  due_sms_reminder_template_id = 'CF357EB70E4D46E5A603074042AAC2CE',
  receipt_template_id = 'C1DC8FA3D2FA47119EF33A40BF28A1D5',
  new_bill_sms_template_id = 'B2D050F018E74CAA8CCD435877C0815D',
  email_reminder_template_id = '3FA380FE7F024C689F0450C0BBD6E173',
  due_email_reminder_template_id = 'FADD7EF5E5BD4B0E8E14B5518BA909A0';

INSERT INTO `bs_charge` (`id`, `biller_id`, `name`, `hidden`, `amount`, `status`, `checksum`, `created_by`, `created_date`, `last_modified_by`, `last_modified_date`, `version`, `currency_id`) VALUES
  ('403BA9939BF54F679F1AB434F63B25A5', 'E213B1BE6CF44C70B49F2B5C7597B2BF', 'Convenience fee $', b'1', '0.00', 'N', NULL, 'SYSTEM', '2017-05-15 09:54:29', NULL, '2017-05-15 09:54:29', 0, '406BA959E3524F16977951287B3A1A47')
;
  INSERT INTO `ps_currency_conversion_rate` (`id`, `base_currency_id`, `target_currency_id`, `rate`, `status`, `checksum`, `created_by`, `created_date`, `last_modified_by`, `last_modified_date`, `version`) VALUES
  ('823DBFB3BF214B5685BEAFDE814F192C', '406BA959E3524F16977951287B3A1A47', '9481EAF28AA2458683E96A05670F1796', '340.00', 'N', NULL, 'SYSTEM', '2017-05-10 16:46:11', NULL, '2017-05-10 16:46:11', 0);


SET SQL_MODE=@OLD_SQL_MODE;
SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS;
SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS;
