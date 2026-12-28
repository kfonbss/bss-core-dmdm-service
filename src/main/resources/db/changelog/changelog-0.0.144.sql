--liquibase formatted sql

-- changelog-0.0.142 linked districts with state_code = '32' only, but some databases hold the Kerala
-- districts as 'KL', so nothing was linked there. Every other link except the local body type needs
-- district_id, so they are all repeated here. Only empty links are filled; master rows are not changed.

--changeset kfonbss:0.0.144-kerala-address-relink-district
UPDATE kerala_address_master k
   SET district_id = d.district_id
  FROM district d
 WHERE k.district_id IS NULL
   AND d.lgd_code = k.district_code
   AND d.state_code IN ('32', 'KL');
--rollback empty

--changeset kfonbss:0.0.144-kerala-address-relink-taluk
-- Same steps as changelog-0.0.143: link by code, link by name, add the missing taluks, link those.
UPDATE kerala_address_master k
   SET sub_district_id = s.sub_district_id
  FROM sub_district s
 WHERE k.sub_district_id IS NULL
   AND s.code = LPAD(k.taluk_code, 5, '0')
   AND s.district_id = k.district_id;

UPDATE kerala_address_master k
   SET sub_district_id = s.sub_district_id
  FROM (
        SELECT (ARRAY_AGG(sub_district_id))[1] AS sub_district_id,
               district_id,
               REGEXP_REPLACE(LOWER(name), '[^a-z0-9]', '', 'g') AS name_key
          FROM sub_district
         GROUP BY 2, 3
        HAVING COUNT(*) = 1
       ) s
 WHERE k.sub_district_id IS NULL
   AND k.taluk_code IS NOT NULL
   AND s.district_id = k.district_id
   AND s.name_key = REGEXP_REPLACE(LOWER(k.taluk), '[^a-z0-9]', '', 'g');

INSERT INTO sub_district (code, name, district_id)
SELECT DISTINCT ON (k.taluk_code) LPAD(k.taluk_code, 5, '0'), k.taluk, k.district_id
  FROM kerala_address_master k
 WHERE k.record_type = 'TALUK'
   AND k.sub_district_id IS NULL
   AND k.taluk_code IS NOT NULL
   AND k.taluk IS NOT NULL
   AND k.district_id IS NOT NULL
 ORDER BY k.taluk_code, k.id
ON CONFLICT (code) DO NOTHING;

UPDATE kerala_address_master k
   SET sub_district_id = s.sub_district_id
  FROM sub_district s
 WHERE k.sub_district_id IS NULL
   AND s.code = LPAD(k.taluk_code, 5, '0')
   AND s.district_id = k.district_id;
--rollback empty

--changeset kfonbss:0.0.144-kerala-address-relink-village
-- Same steps as changelog-0.0.143: link by code, add the missing villages, link those.
UPDATE kerala_address_master k
   SET village_id = v.village_id
  FROM village v
  JOIN sub_district s ON s.sub_district_id = v.sub_district_id
 WHERE k.village_id IS NULL
   AND v.code = LPAD(k.village_code, 6, '0')
   AND s.district_id = k.district_id;

INSERT INTO village (code, name, sub_district_id)
SELECT DISTINCT ON (k.village_code) LPAD(k.village_code, 6, '0'), k.village, k.sub_district_id
  FROM kerala_address_master k
 WHERE k.record_type = 'VILLAGE'
   AND k.village_id IS NULL
   AND k.village_code IS NOT NULL
   AND k.village IS NOT NULL
   AND k.sub_district_id IS NOT NULL
 ORDER BY k.village_code, k.id
ON CONFLICT (code) DO NOTHING;

UPDATE kerala_address_master k
   SET village_id = v.village_id
  FROM village v
  JOIN sub_district s ON s.sub_district_id = v.sub_district_id
 WHERE k.village_id IS NULL
   AND v.code = LPAD(k.village_code, 6, '0')
   AND s.district_id = k.district_id;
--rollback empty

--changeset kfonbss:0.0.144-kerala-address-relink-post-office
-- Same match as changelog-0.0.142: pincode + district + name, only when exactly one row matches.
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
   AND k.pincode_details_id IS NULL
   AND p.pin_code = k.pin_code
   AND p.district_id = k.district_id
   AND p.name_key = REGEXP_REPLACE(LOWER(k.post_office), '[^a-z0-9]', '', 'g');
--rollback empty

--changeset kfonbss:0.0.144-kerala-address-relink-local-body
-- Same match as changelog-0.0.142: district + type + name, only when exactly one row matches.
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
   AND k.block_details_id IS NULL
   AND b.district_id = k.district_id
   AND b.type_key = UPPER(TRIM(k.local_body_type))
   AND b.name_key = REGEXP_REPLACE(LOWER(k.local_body), '[^a-z0-9]', '', 'g');
--rollback empty
