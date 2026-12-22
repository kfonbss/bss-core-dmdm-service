--liquibase formatted sql

--changeset kfonbss:0.0.140-distributor-type-kfon-registered-agnp-name
-- The KFON-AGNP distributor type is shown as "KFON - REGISTERED AGNP". Only the name changes; the
-- code stays KFON-AGNP.
UPDATE distributor_type
   SET name = 'KFON - REGISTERED AGNP',
       modified_date = NOW()
 WHERE code = 'KFON-AGNP';
