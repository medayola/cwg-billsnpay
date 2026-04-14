-- MySQL Workbench Synchronization
-- Generated: 2017-08-25 12:20
-- Model: New Model
-- Version: 1.0
-- Project: Name of the project
-- Author: dusty

SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0;
SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0;
SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='TRADITIONAL,ALLOW_INVALID_DATES';

ALTER TABLE `ebpp`.`bs_biller`
ADD COLUMN `verified` BIT(1) NULL DEFAULT NULL AFTER `back_drop_file_path_id`;

CREATE TABLE IF NOT EXISTS `ebpp`.`rs_report_master` (
  `id` VARCHAR(40) NOT NULL,
  `report_name` VARCHAR(45) NULL DEFAULT NULL,
  `app_file_path_id` VARCHAR(40) NULL DEFAULT NULL,
  `report_parameter_string` TEXT NULL DEFAULT NULL,
  `status` CHAR(1) NULL DEFAULT 'N',
  `created_by` VARCHAR(40) NOT NULL DEFAULT 'SYSTEM',
  `last_modified_by` VARCHAR(40) NULL DEFAULT NULL,
  `created_date` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `last_modified_date` DATETIME NULL DEFAULT NULL,
  `checksum` VARCHAR(255) NULL DEFAULT NULL,
  `version` BIGINT(20) NOT NULL DEFAULT '0',
  PRIMARY KEY (`id`))
ENGINE = InnoDB
DEFAULT CHARACTER SET = utf8;

CREATE TABLE IF NOT EXISTS `ebpp`.`rs_report_parameter_type` (
  `id` VARCHAR(40) NOT NULL,
  `name` VARCHAR(45) NULL DEFAULT NULL,
  `html_code` TEXT NULL DEFAULT NULL,
  `processor` VARCHAR(100) NULL DEFAULT NULL,
  `status` CHAR(1) NULL DEFAULT 'N',
  `created_by` VARCHAR(40) NOT NULL DEFAULT 'SYSTEM',
  `last_modified_by` VARCHAR(40) NULL DEFAULT NULL,
  `created_date` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `last_modified_date` DATETIME NULL DEFAULT NULL,
  `checksum` VARCHAR(255) NULL DEFAULT NULL,
  `version` BIGINT(20) NOT NULL DEFAULT '0',
  PRIMARY KEY (`id`))
ENGINE = InnoDB
DEFAULT CHARACTER SET = utf8;

CREATE TABLE IF NOT EXISTS `ebpp`.`rs_report_custom_parameter` (
  `id` VARCHAR(40) NOT NULL,
  `name` VARCHAR(80) NULL DEFAULT NULL,
  `report_parameter_type_id` VARCHAR(40) NULL DEFAULT NULL,
  `parameter_key` VARCHAR(30) NULL DEFAULT NULL,
  `status` CHAR(1) NULL DEFAULT 'N',
  `created_by` VARCHAR(40) NOT NULL DEFAULT 'SYSTEM',
  `last_modified_by` VARCHAR(40) NULL DEFAULT NULL,
  `created_date` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `last_modified_date` DATETIME NULL DEFAULT NULL,
  `checksum` VARCHAR(255) NULL DEFAULT NULL,
  `version` BIGINT(20) NOT NULL DEFAULT '0',
  PRIMARY KEY (`id`),
  INDEX `fk_rs_report_custom_parameter_1_idx` (`report_parameter_type_id` ASC),
  CONSTRAINT `fk_rs_report_custom_parameter_1`
    FOREIGN KEY (`report_parameter_type_id`)
    REFERENCES `ebpp`.`rs_report_parameter_type` (`id`)
    ON DELETE NO ACTION
    ON UPDATE NO ACTION)
ENGINE = InnoDB
DEFAULT CHARACTER SET = utf8;


ALTER TABLE `ebpp`.`rs_report_parameter_type`
  ADD UNIQUE INDEX `name_UNIQUE` (`name` ASC);




SET SQL_MODE=@OLD_SQL_MODE;
SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS;
SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS;
