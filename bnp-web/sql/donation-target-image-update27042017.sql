-- MySQL Workbench Synchronization
-- Generated: 2017-04-27 10:47
-- Model: New Model
-- Version: 1.0
-- Project: Name of the project
-- Author: dusty

SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0;
SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0;
SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='TRADITIONAL,ALLOW_INVALID_DATES';

CREATE TABLE IF NOT EXISTS `ebpp`.`bs_bill_app_file_path` (
  `id` VARCHAR(40) NOT NULL,
  `bill_id` VARCHAR(40) NULL DEFAULT NULL,
  `app_file_path_id` VARCHAR(40) NULL DEFAULT NULL,
  `status` CHAR(1) NULL DEFAULT 'N',
  `checksum` VARCHAR(255) NULL DEFAULT NULL,
  `created_by` VARCHAR(40) NULL DEFAULT NULL,
  `created_date` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `last_modified_by` VARCHAR(40) NULL DEFAULT NULL,
  `last_modified_date` DATETIME NULL DEFAULT NULL,
  `version` BIGINT(20) NOT NULL DEFAULT '0',
  PRIMARY KEY (`id`),
  INDEX `fk_bs_bill_app_file_path_1_idx` (`bill_id` ASC),
  INDEX `fk_bs_bill_app_file_path_2_idx` (`app_file_path_id` ASC),
  CONSTRAINT `fk_bs_bill_app_file_path_1`
    FOREIGN KEY (`bill_id`)
    REFERENCES `ebpp`.`bs_bill` (`id`)
    ON DELETE NO ACTION
    ON UPDATE NO ACTION,
  CONSTRAINT `fk_bs_bill_app_file_path_2`
    FOREIGN KEY (`app_file_path_id`)
    REFERENCES `ebpp`.`us_app_file_path` (`id`)
    ON DELETE NO ACTION
    ON UPDATE NO ACTION)
ENGINE = InnoDB
DEFAULT CHARACTER SET = utf8;


SET SQL_MODE=@OLD_SQL_MODE;
SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS;
SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS;
