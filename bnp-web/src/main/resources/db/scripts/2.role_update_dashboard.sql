--liquibase formatted sql
--changeset chidum:100000001
--

INSERT INTO `us_app_role` (`id`, `name`, `description`, `hidden`, `status`, `checksum`, `created_by`, `created_date`, `last_modified_by`, `last_modified_date`, `version`) VALUES
('57002CF6A1B24BD0A57CFA9295ABB805', 'ROLE_VIEW_REVENUE_DASHBOARD', 'View revenue dashboard', b'1', 'N', NULL, 'SYSTEM', '2018-03-06 11:13:34', NULL, '2018-03-06 11:13:34', 0);

INSERT INTO `us_app_group` (`id`, `name`, `description`, `hidden`, `status`, `checksum`, `created_by`, `created_date`, `last_modified_by`, `last_modified_date`, `version`) VALUES
('66DC4FFF7B5043A5984B36E2881432B3', 'Platform admin', 'group for platform  admins', b'1', 'N', NULL, 'SYSTEM', '2018-03-06 11:16:12', NULL, '2018-03-06 11:16:12', 0);


INSERT INTO `us_app_group_role` (`id`, `group_id`, `role_id`, `status`, `checksum`, `created_by`, `created_date`, `last_modified_by`, `last_modified_date`, `version`) VALUES
('55C333D710E441F89CBDDA00D21DB46D', '66DC4FFF7B5043A5984B36E2881432B3', '6C33F257D23A491F9B62B703E99A7395', 'N', NULL, 'SYSTEM', '2018-03-06 11:29:07', NULL, '2018-03-06 11:29:07', 0),
('9091B7364ADE46DBBBC91984D2AC9527', '66DC4FFF7B5043A5984B36E2881432B3', '57002CF6A1B24BD0A57CFA9295ABB805', 'N', NULL, 'SYSTEM', '2018-03-06 11:29:07', NULL, '2018-03-06 11:29:07', 0),
('D82BC1AB9A9C40FB8481864FF77568C6', '66DC4FFF7B5043A5984B36E2881432B3', '0E8B5931D02942A29AAAA907BA220084', 'N', NULL, 'SYSTEM', '2018-03-06 11:29:06', NULL, '2018-03-06 11:29:06', 0);


INSERT INTO `us_app_group_role` (`id`, `group_id`, `role_id`, `status`, `checksum`, `created_by`, `created_date`, `last_modified_by`, `last_modified_date`, `version`) VALUES
('1C08A7A65D1649CD952B8B168F57CAF2', 'C03017537E94483982A9DB0C05EF35F3', '57002CF6A1B24BD0A57CFA9295ABB805', 'N', NULL, 'SYSTEM', '2018-03-06 11:33:37', NULL, '2018-03-06 11:33:37', 0);
