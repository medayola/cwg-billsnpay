-- MySQL Workbench Synchronization
-- Generated: 2017-05-08 16:33
-- Model: New Model
-- Version: 1.0
-- Project: Name of the project
-- Author: dusty

SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0;
SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0;
SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='TRADITIONAL,ALLOW_INVALID_DATES';

CREATE TABLE IF NOT EXISTS `ebpp`.`bs_pledge_donation_transaction` (
  `id` VARCHAR(40) NOT NULL,
  `user_donor_pledge_id` VARCHAR(40) NULL DEFAULT NULL,
  `bill_transaction_id` VARCHAR(40) NULL DEFAULT NULL,
  `status` CHAR(1) NULL DEFAULT 'N',
  `checksum` VARCHAR(255) NULL DEFAULT NULL,
  `created_by` VARCHAR(40) NULL DEFAULT NULL,
  `created_date` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `last_modified_by` VARCHAR(40) NULL DEFAULT NULL,
  `last_modified_date` DATETIME NULL DEFAULT NULL,
  `version` BIGINT(20) NOT NULL DEFAULT '0',
  PRIMARY KEY (`id`),
  INDEX `fk_bs_pledge_donation_transaction_1_idx` (`bill_transaction_id` ASC),
  INDEX `fk_bs_pledge_donation_transaction_2_idx` (`user_donor_pledge_id` ASC),
  CONSTRAINT `fk_bs_pledge_donation_transaction_1`
    FOREIGN KEY (`bill_transaction_id`)
    REFERENCES `ebpp`.`bs_bill_transaction` (`id`)
    ON DELETE NO ACTION
    ON UPDATE NO ACTION,
  CONSTRAINT `fk_bs_pledge_donation_transaction_2`
    FOREIGN KEY (`user_donor_pledge_id`)
    REFERENCES `ebpp`.`bs_user_donor_pledge` (`id`)
    ON DELETE NO ACTION
    ON UPDATE NO ACTION)
ENGINE = InnoDB
DEFAULT CHARACTER SET = utf8;


SET SQL_MODE=@OLD_SQL_MODE;
SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS;
SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS;
