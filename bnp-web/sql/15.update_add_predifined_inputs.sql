-- MySQL Workbench Synchronization
-- Generated: 2018-01-18 09:09
-- Model: New Model
-- Version: 1.0
-- Project: Name of the project
-- Author: Dusty

SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0;
SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0;
SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='TRADITIONAL,ALLOW_INVALID_DATES';

ALTER TABLE `ebpp`.`bs_service`
ADD COLUMN `service_input_scheme_id` VARCHAR(40) NULL DEFAULT NULL AFTER `service_category_id`,
ADD INDEX `fk_bs_service_5_idx1` (`service_input_scheme_id` ASC);

CREATE TABLE IF NOT EXISTS `ebpp`.`bs_service_input_scheme` (
  `id` VARCHAR(40) NOT NULL,
  `name` VARCHAR(50) NULL DEFAULT NULL,
  `description` TEXT NULL DEFAULT NULL,
  `checksum` VARCHAR(255) NULL DEFAULT NULL,
  `created_by` VARCHAR(40) NULL DEFAULT NULL,
  `created_date` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `last_modified_by` VARCHAR(40) NULL DEFAULT NULL,
  `last_modified_date` DATETIME NULL DEFAULT NULL,
  `version` BIGINT(20) NOT NULL DEFAULT '0',
  PRIMARY KEY (`id`))
ENGINE = InnoDB
DEFAULT CHARACTER SET = utf8;

CREATE TABLE IF NOT EXISTS `ebpp`.`bs_service_predefined_input` (
  `id` VARCHAR(40) NOT NULL,
  `amount` DECIMAL(18,2) NULL DEFAULT NULL,
  `amount_description` TEXT NULL DEFAULT NULL,
  `checksum` VARCHAR(255) NULL DEFAULT NULL,
  `created_by` VARCHAR(40) NULL DEFAULT NULL,
  `created_date` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `last_modified_by` VARCHAR(40) NULL DEFAULT NULL,
  `last_modified_date` DATETIME NULL DEFAULT NULL,
  `version` BIGINT(20) NOT NULL DEFAULT '0',
  `service_id` VARCHAR(40) NULL DEFAULT NULL,
  PRIMARY KEY (`id`),
  INDEX `fk_service_predifined_input_1_idx` (`service_id` ASC),
  CONSTRAINT `fk_service_predifined_input_1`
    FOREIGN KEY (`service_id`)
    REFERENCES `ebpp`.`bs_service` (`id`)
    ON DELETE NO ACTION
    ON UPDATE NO ACTION)
ENGINE = InnoDB
DEFAULT CHARACTER SET = utf8;


SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0;
SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0;
SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='TRADITIONAL,ALLOW_INVALID_DATES';

ALTER TABLE `ebpp`.`bs_service_input_scheme`
ADD COLUMN `status` CHAR(1) NULL DEFAULT NULL AFTER `version`;

ALTER TABLE `ebpp`.`bs_service_predefined_input`
ADD COLUMN `status` CHAR(1) NULL DEFAULT NULL AFTER `service_id`;

INSERT INTO `bs_service_input_scheme` (`id`, `name`, `description`, `checksum`, `created_by`, `created_date`, `last_modified_by`, `last_modified_date`, `version`, `status`) VALUES
('672A0806024B4159A47A440CF6DE064C', 'Variable', 'Users can purchase amount he/she chooses', NULL, 'SYSTEM', '2018-01-18 09:57:47', NULL, '2018-01-18 09:57:47', 0, 'N'),
('DB408B95F31E40DAA6E1A2D23ECC99AF', 'Fixed', 'Users can only select from a predefined set of amounts', NULL, 'SYSTEM', '2018-01-18 09:57:46', NULL, '2018-01-18 09:57:46', 0, 'N');
update bs_service set service_input_scheme_id = '672A0806024B4159A47A440CF6DE064C';

SET SQL_MODE=@OLD_SQL_MODE;
SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS;
SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS;


SET SQL_MODE=@OLD_SQL_MODE;
SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS;
SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS;
