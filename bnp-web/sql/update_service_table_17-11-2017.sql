SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0;
SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0;
SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='TRADITIONAL,ALLOW_INVALID_DATES';

ALTER TABLE `ebpp`.`bs_service`
ADD COLUMN `check_status_url` TEXT NULL DEFAULT NULL AFTER `service_client_id`,
ADD COLUMN `remote_control_url` TEXT NULL DEFAULT NULL AFTER `check_status_url`;

update bs_service set check_status_url = 'http://www.billsnpay.com', remote_control_url  = 'http://www.billsnpay.com';


SET SQL_MODE=@OLD_SQL_MODE;
SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS;
SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS;


-- MySQL Workbench Synchronization
-- Generated: 2017-11-17 10:56
-- Model: New Model
-- Version: 1.0
-- Project: Name of the project
-- Author: Dusty

SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0;
SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0;
SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='TRADITIONAL,ALLOW_INVALID_DATES';

CREATE TABLE IF NOT EXISTS `ebpp`.`ns_offline_service_notfication_job` (
  `id` VARCHAR(40) NOT NULL,
  `service_id` VARCHAR(40) NULL DEFAULT NULL,
  `status` CHAR(1) NULL DEFAULT 'N',
  `checksum` VARCHAR(255) NULL DEFAULT NULL,
  `created_by` VARCHAR(40) NOT NULL DEFAULT 'SYSTEM',
  `created_date` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `last_modified_by` VARCHAR(40) NULL DEFAULT NULL,
  `last_modified_date` DATETIME NULL DEFAULT NULL,
  `version` BIGINT(20) NOT NULL DEFAULT '0',
  PRIMARY KEY (`id`),
  INDEX `pk_ns_offline_service_notification_job_idx` (`service_id` ASC),
  CONSTRAINT `pk_ns_offline_service_notification_job`
  FOREIGN KEY (`service_id`)
  REFERENCES `ebpp`.`bs_service` (`id`)
    ON DELETE NO ACTION
    ON UPDATE NO ACTION)
  ENGINE = InnoDB
  DEFAULT CHARACTER SET = utf8;


SET SQL_MODE=@OLD_SQL_MODE;
SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS;
SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS;
