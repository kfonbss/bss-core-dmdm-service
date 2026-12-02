--liquibase formatted sql

--changeset kfonbss:0.0.134-partner-type-epartner-description
-- EPARTNER (renamed from Veremax in 0.0.133) still carried the vendor name as its description.
UPDATE partner SET description = 'EPARTNER' WHERE name = 'EPARTNER';
