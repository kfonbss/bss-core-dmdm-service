--liquibase formatted sql

--changeset kfonbss:0.0.141-kerala-address-master-table
CREATE TABLE kerala_address_master (
    id                   BIGSERIAL PRIMARY KEY,
    record_type          VARCHAR(50),
    country              VARCHAR(100),
    state_code           VARCHAR(10),
    state                VARCHAR(100),
    district_code        VARCHAR(20),
    district             VARCHAR(150),
    local_body_type_code VARCHAR(20),
    local_body_type      VARCHAR(100),
    local_body_code      VARCHAR(50),
    local_body           VARCHAR(200),
    local_body_lgd_code  VARCHAR(20),
    lgd_match_status     VARCHAR(100),
    taluk_code           VARCHAR(20),
    taluk                VARCHAR(150),
    village_code         VARCHAR(20),
    village              VARCHAR(200),
    ward_code            VARCHAR(50),
    ward_number          VARCHAR(20),
    ward                 VARCHAR(200),
    post_office_id       VARCHAR(100),
    post_office          VARCHAR(200),
    pin_code             VARCHAR(10),
    source               VARCHAR(300)
);

CREATE INDEX idx_kam_record_type ON kerala_address_master (record_type);
CREATE INDEX idx_kam_district_code ON kerala_address_master (district_code);
CREATE INDEX idx_kam_local_body_code ON kerala_address_master (local_body_code);
CREATE INDEX idx_kam_taluk_code ON kerala_address_master (taluk_code);
CREATE INDEX idx_kam_pin_code ON kerala_address_master (pin_code);
CREATE INDEX idx_kam_record_district ON kerala_address_master (record_type, district_code);
