--liquibase formatted sql

--changeset kfonbss:0.0.136-sys-config-drop-payout-autopay-enabled
-- Payout and AutoPay are switched per partner on partnerdetail instead.
ALTER TABLE sys_config DROP COLUMN IF EXISTS payout_enabled;
ALTER TABLE sys_config DROP COLUMN IF EXISTS autopay_enabled;
