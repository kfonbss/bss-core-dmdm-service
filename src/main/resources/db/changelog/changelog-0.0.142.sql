--liquibase formatted sql

--changeset kfonbss:0.0.142-kerala-address-district-id
-- Links kerala_address_master to the district master by UUID. district_code holds the LGD district
-- code, so it is matched on district.lgd_code (set for Kerala in changelog-0.0.126).
-- Rows without a district (STATE, LOCAL_BODY_TYPE) keep NULL.
ALTER TABLE kerala_address_master ADD COLUMN IF NOT EXISTS district_id UUID;

UPDATE kerala_address_master k
   SET district_id = d.district_id
  FROM district d
 WHERE d.lgd_code = k.district_code
   AND d.state_code = '32';

ALTER TABLE kerala_address_master DROP CONSTRAINT IF EXISTS fk_kam_district;
ALTER TABLE kerala_address_master ADD CONSTRAINT fk_kam_district
  FOREIGN KEY (district_id) REFERENCES district (district_id);
CREATE INDEX IF NOT EXISTS idx_kam_record_district_id
  ON kerala_address_master (record_type, district_id);
--rollback ALTER TABLE kerala_address_master DROP COLUMN IF EXISTS district_id;

--changeset kfonbss:0.0.142-kerala-address-local-body-type-id
-- Links the local body type to the village_types master by UUID, matched on name because the
-- numeric type codes of the two tables are not known to agree. Types with no match keep NULL.
ALTER TABLE kerala_address_master ADD COLUMN IF NOT EXISTS local_body_type_id UUID;

UPDATE kerala_address_master k
   SET local_body_type_id = v.village_id
  FROM village_types v
 WHERE UPPER(TRIM(v.village_type)) = UPPER(TRIM(k.local_body_type));

ALTER TABLE kerala_address_master DROP CONSTRAINT IF EXISTS fk_kam_local_body_type;
ALTER TABLE kerala_address_master ADD CONSTRAINT fk_kam_local_body_type
  FOREIGN KEY (local_body_type_id) REFERENCES village_types (village_id);
CREATE INDEX IF NOT EXISTS idx_kam_local_body_type_id
  ON kerala_address_master (local_body_type_id);
--rollback ALTER TABLE kerala_address_master DROP COLUMN IF EXISTS local_body_type_id;

--changeset kfonbss:0.0.142-kerala-address-sub-district-id
-- Links the taluk to the sub_district master. sub_district.code is the zero-padded 5-digit Census
-- code while taluk_code is the LGD code, so the district must agree too: a newer LGD-only taluk
-- could otherwise hit an unrelated Census code of another state.
ALTER TABLE kerala_address_master ADD COLUMN IF NOT EXISTS sub_district_id UUID;

UPDATE kerala_address_master k
   SET sub_district_id = s.sub_district_id
  FROM sub_district s
 WHERE s.code = LPAD(k.taluk_code, 5, '0')
   AND s.district_id = k.district_id;

ALTER TABLE kerala_address_master DROP CONSTRAINT IF EXISTS fk_kam_sub_district;
ALTER TABLE kerala_address_master ADD CONSTRAINT fk_kam_sub_district
  FOREIGN KEY (sub_district_id) REFERENCES sub_district (sub_district_id);
CREATE INDEX IF NOT EXISTS idx_kam_sub_district_id ON kerala_address_master (sub_district_id);
--rollback ALTER TABLE kerala_address_master DROP COLUMN IF EXISTS sub_district_id;

--changeset kfonbss:0.0.142-kerala-address-village-id
-- Links the village to the village master on the 6-digit Census / LGD code, within the same district.
ALTER TABLE kerala_address_master ADD COLUMN IF NOT EXISTS village_id UUID;

UPDATE kerala_address_master k
   SET village_id = v.village_id
  FROM village v
  JOIN sub_district s ON s.sub_district_id = v.sub_district_id
 WHERE v.code = LPAD(k.village_code, 6, '0')
   AND s.district_id = k.district_id;

ALTER TABLE kerala_address_master DROP CONSTRAINT IF EXISTS fk_kam_village;
ALTER TABLE kerala_address_master ADD CONSTRAINT fk_kam_village
  FOREIGN KEY (village_id) REFERENCES village (village_id);
CREATE INDEX IF NOT EXISTS idx_kam_village_id ON kerala_address_master (village_id);
--rollback ALTER TABLE kerala_address_master DROP COLUMN IF EXISTS village_id;

--changeset kfonbss:0.0.142-kerala-address-pincode-details-id
-- Links the post office to pincode_details on pincode + district + name, ignoring case, spaces and
-- punctuation ('Chennad BO' = 'Chennad B.O'). Linked only when exactly one active row matches.
-- No foreign key: pincode_details.id has no primary key or unique constraint.
ALTER TABLE kerala_address_master ADD COLUMN IF NOT EXISTS pincode_details_id UUID;

UPDATE kerala_address_master k
   SET pincode_details_id = p.id
  FROM (
        SELECT (ARRAY_AGG(pd.id))[1] AS id,
               CAST(pd.pincode AS VARCHAR) AS pin_code,
               pd.district_id,
               REGEXP_REPLACE(LOWER(pd.post_office_name), '[^a-z0-9]', '', 'g') AS name_key
          FROM pincode_details pd
         WHERE pd.is_active = TRUE
         GROUP BY 2, 3, 4
        HAVING COUNT(*) = 1
       ) p
 WHERE k.record_type = 'POST_OFFICE'
   AND p.pin_code = k.pin_code
   AND p.district_id = k.district_id
   AND p.name_key = REGEXP_REPLACE(LOWER(k.post_office), '[^a-z0-9]', '', 'g');

CREATE INDEX IF NOT EXISTS idx_kam_pincode_details_id ON kerala_address_master (pincode_details_id);
--rollback ALTER TABLE kerala_address_master DROP COLUMN IF EXISTS pincode_details_id;

--changeset kfonbss:0.0.142-kerala-address-block-details-id
-- Links the local body (and its wards) to block_details on district + type + name, since
-- block_details has no SEC / LGD local body code. The name is block_name for Block Panchayats and
-- village_name for the other types. Linked only when exactly one active row matches.
ALTER TABLE kerala_address_master ADD COLUMN IF NOT EXISTS block_details_id UUID;

UPDATE kerala_address_master k
   SET block_details_id = b.details_id
  FROM (
        SELECT (ARRAY_AGG(x.details_id))[1] AS details_id, x.district_id, x.type_key, x.name_key
          FROM (
                SELECT bd.details_id,
                       bd.district_entity AS district_id,
                       UPPER(TRIM(bd.village_type)) AS type_key,
                       REGEXP_REPLACE(
                         LOWER(CASE WHEN UPPER(TRIM(bd.village_type)) = 'BLOCK PANCHAYAT'
                                    THEN bd.block_name ELSE bd.village_name END),
                         '[^a-z0-9]', '', 'g') AS name_key
                  FROM block_details bd
                 WHERE bd.is_active = TRUE
               ) x
         GROUP BY x.district_id, x.type_key, x.name_key
        HAVING COUNT(*) = 1
       ) b
 WHERE k.local_body_code IS NOT NULL
   AND b.district_id = k.district_id
   AND b.type_key = UPPER(TRIM(k.local_body_type))
   AND b.name_key = REGEXP_REPLACE(LOWER(k.local_body), '[^a-z0-9]', '', 'g');

ALTER TABLE kerala_address_master DROP CONSTRAINT IF EXISTS fk_kam_block_details;
ALTER TABLE kerala_address_master ADD CONSTRAINT fk_kam_block_details
  FOREIGN KEY (block_details_id) REFERENCES block_details (details_id);
CREATE INDEX IF NOT EXISTS idx_kam_block_details_id ON kerala_address_master (block_details_id);
--rollback ALTER TABLE kerala_address_master DROP COLUMN IF EXISTS block_details_id;
