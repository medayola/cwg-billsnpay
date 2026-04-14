-- MySQL Workbench Synchronization
-- Generated: 2017-10-17 11:29
-- Model: New Model
-- Version: 1.0
-- Project: Name of the project
-- Author: Dusty

SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0;
SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0;
SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='TRADITIONAL,ALLOW_INVALID_DATES';

CREATE TABLE IF NOT EXISTS `ebpp`.`bs_bill_discount_setting` (
  `id` VARCHAR(40) NOT NULL,
  `discount_percentage` DECIMAL(18,2) NULL DEFAULT NULL,
  `bill_id` VARCHAR(40) NULL DEFAULT NULL,
  `active` BIT(1) NULL DEFAULT NULL,
  `status` CHAR(1) NULL DEFAULT 'N',
  `checksum` VARCHAR(255) NULL DEFAULT NULL,
  `created_by` VARCHAR(40) NULL DEFAULT NULL,
  `created_date` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `last_modified_by` VARCHAR(40) NULL DEFAULT NULL,
  `last_modified_date` DATETIME NULL DEFAULT NULL,
  `set_up_by` VARCHAR(40) NULL DEFAULT NULL,
  PRIMARY KEY (`id`),
  INDEX `pk_bill_discount_idx` (`bill_id` ASC),
  INDEX `pk_app_user_discount_settings_idx` (`set_up_by` ASC),
  CONSTRAINT `pk_bill_discount`
    FOREIGN KEY (`bill_id`)
    REFERENCES `ebpp`.`bs_bill` (`id`)
    ON DELETE NO ACTION
    ON UPDATE NO ACTION,
  CONSTRAINT `pk_app_user_discount_settings`
    FOREIGN KEY (`set_up_by`)
    REFERENCES `ebpp`.`us_app_user` (`id`)
    ON DELETE NO ACTION
    ON UPDATE NO ACTION)
ENGINE = InnoDB
DEFAULT CHARACTER SET = utf8;


SET SQL_MODE=@OLD_SQL_MODE;
SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS;
SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS;


SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0;
SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0;
SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='TRADITIONAL,ALLOW_INVALID_DATES';

ALTER TABLE `ebpp`.`bs_bill_discount_setting`
ADD COLUMN `version` BIGINT(20) NULL DEFAULT NULL AFTER `set_up_by`;

ALTER TABLE `ebpp`.`ps_payment`
ADD COLUMN `used_discount_settings_id` VARCHAR(40) NULL DEFAULT NULL AFTER `custom_commission_set_up_id`,
ADD INDEX `ps_payment_disc_fk_idx` (`used_discount_settings_id` ASC);

ALTER TABLE `ebpp`.`ps_payment`
ADD CONSTRAINT `ps_payment_disc_fk`
  FOREIGN KEY (`used_discount_settings_id`)
  REFERENCES `ebpp`.`bs_bill_discount_setting` (`id`)
  ON DELETE NO ACTION
  ON UPDATE NO ACTION;



SET SQL_MODE=@OLD_SQL_MODE;
SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS;
SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS;
