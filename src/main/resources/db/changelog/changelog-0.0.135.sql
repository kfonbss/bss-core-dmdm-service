--liquibase formatted sql

--changeset kfonbss:0.0.135-sys-config-payout-autopay-enabled
ALTER TABLE sys_config ADD COLUMN IF NOT EXISTS payout_enabled boolean NOT NULL DEFAULT true;
ALTER TABLE sys_config ADD COLUMN IF NOT EXISTS autopay_enabled boolean NOT NULL DEFAULT true;
