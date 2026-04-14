-- MySQL Workbench Synchronization
-- Generated: 2017-05-10 10:16
-- Model: New Model
-- Version: 1.0
-- Project: Name of the project
-- Author: dusty

SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0;
SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0;
SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='TRADITIONAL,ALLOW_INVALID_DATES';


INSERT INTO `bs_template_type` (`id`, `name`, `status`, `checksum`, `created_by`, `created_date`, `last_modified_by`, `last_modified_date`, `version`) VALUES
('C21641FE65B149898BAC882F8B9764F8', 'INVOICE', 'N', NULL, 'SYSTEM', '2017-07-04 12:52:29', NULL, '2017-07-04 12:52:29', 0);



ALTER TABLE `ebpp`.`bs_bill`
  ADD COLUMN `invoice_template_id` VARCHAR(40) NULL DEFAULT NULL AFTER `hidden_bill_flag`,
  ADD INDEX `fk_bs_bill_9_idx` (`invoice_template_id` ASC);

ALTER TABLE `ebpp`.`bs_bill`
  ADD CONSTRAINT `fk_bs_bill_9`
FOREIGN KEY (`invoice_template_id`)
REFERENCES `ebpp`.`bs_template_type` (`id`)
  ON DELETE NO ACTION
  ON UPDATE NO ACTION;


ALTER TABLE `ebpp`.`bs_bill_transaction`
  ADD COLUMN `extra_invoice_data` TEXT NULL DEFAULT NULL AFTER `extra_receipt_data`;


ALTER TABLE `ebpp`.`bs_bill`
  DROP FOREIGN KEY `fk_bs_bill_9`;

ALTER TABLE `ebpp`.`bs_bill`
  ADD INDEX `fk_bs_bill_9_idx` (`invoice_template_id` ASC),
  DROP INDEX `fk_bs_bill_9_idx` ;

ALTER TABLE `ebpp`.`bs_bill`
  ADD CONSTRAINT `fk_bs_bill_9`
FOREIGN KEY (`invoice_template_id`)
REFERENCES `ebpp`.`bs_template` (`id`)
  ON DELETE NO ACTION
  ON UPDATE NO ACTION;



ALTER TABLE `ebpp`.`ps_currency`
  ADD COLUMN `fraction_name` VARCHAR(40) NULL DEFAULT NULL AFTER `symbol`;



update ps_currency set fraction_name = 'kobo' where id = '9481EAF28AA2458683E96A05670F1796';
update ps_currency set fraction_name = 'cents' where id = '406BA959E3524F16977951287B3A1A47';



ALTER TABLE `ebpp`.`ps_currency`
  ADD COLUMN `short_name` VARCHAR(40) NULL DEFAULT NULL AFTER `fraction_name`;


update ps_currency set short_name = 'Naira' where id = '9481EAF28AA2458683E96A05670F1796';
update ps_currency set short_name = 'Dollars' where id = '406BA959E3524F16977951287B3A1A47';




SET SQL_MODE=@OLD_SQL_MODE;
SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS;
SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS;
