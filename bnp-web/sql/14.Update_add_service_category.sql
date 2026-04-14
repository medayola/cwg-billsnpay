-- MySQL Workbench Synchronization
-- Generated: 2018-01-09 13:10
-- Model: New Model
-- Version: 1.0
-- Project: Name of the project
-- Author: Dusty

SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0;
SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0;
SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='TRADITIONAL,ALLOW_INVALID_DATES';

ALTER TABLE `ebpp`.`bs_service`
ADD COLUMN `service_category_id` VARCHAR(40) NULL DEFAULT NULL AFTER `remote_control_url`,
ADD INDEX `fk_bs_service_5_idx` (`service_category_id` ASC);

CREATE TABLE IF NOT EXISTS `ebpp`.`bs_service_category` (
  `id` VARCHAR(40) NOT NULL,
  `name` VARCHAR(100) NULL DEFAULT NULL,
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

ALTER TABLE `ebpp`.`bs_service`
ADD CONSTRAINT `fk_bs_service_5`
  FOREIGN KEY (`service_category_id`)
  REFERENCES `ebpp`.`bs_service_category` (`id`)
  ON DELETE NO ACTION
  ON UPDATE NO ACTION;


SET SQL_MODE=@OLD_SQL_MODE;
SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS;
SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS;
