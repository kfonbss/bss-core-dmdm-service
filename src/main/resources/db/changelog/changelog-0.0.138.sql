--liquibase formatted sql

--changeset kfonbss:0.0.138-distributor-type
-- Distributor type master.
CREATE TABLE IF NOT EXISTS distributor_type (
  id UUID DEFAULT gen_random_uuid() NOT NULL PRIMARY KEY,
  code VARCHAR(64) NOT NULL UNIQUE,
  name VARCHAR(128) NOT NULL,
  display_order INT DEFAULT 0,
  is_active BOOLEAN DEFAULT TRUE,
  created_date TIMESTAMP,
  modified_date TIMESTAMP,
  created_by UUID,
  modified_by UUID
);

INSERT INTO distributor_type (code, name, display_order, is_active, created_date) VALUES
  ('KFON', 'KFON', 1, TRUE, NOW()),
  ('KFON-AGNP', 'KFON-AGNP', 2, TRUE, NOW()),
  ('KFON-NOTREGISTERED', 'KFON-NOTREGISTERED', 3, TRUE, NOW())
ON CONFLICT (code) DO NOTHING;
