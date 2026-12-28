--liquibase formatted sql

-- Links the Kerala post offices and local bodies that changelog-0.0.142 / 0.0.144 could not match on
-- the exact name, then adds the ones that are really missing from the masters.
--   * A link is made only when one unlinked entry and one unlinked master row share the same key.
--   * A master row is added only when no unlinked master row is left that could be the same place
--     under another spelling. Everything else keeps a NULL link, for manual review.
-- Existing master rows are never changed. The pg_temp functions exist only in this session.

--changeset kfonbss:0.0.145-kerala-missing-post-offices splitStatements:false
-- Name without the office type: 'Ala SO Alappuzha' and 'Ala S.O' -> 'ala'.
CREATE OR REPLACE FUNCTION pg_temp.kam_po_key(t TEXT) RETURNS TEXT LANGUAGE sql IMMUTABLE AS $f$
  SELECT REGEXP_REPLACE(
           REGEXP_REPLACE(
             REGEXP_REPLACE(LOWER(t), '\(.*\)', ' ', 'g'),
             '\s+(b|s|h|gp|g\.p)\.?\s*o\.?(\s.*)?$', ''),
           '[^a-z0-9]', '', 'g')
$f$;

-- Evens out common transliteration differences: 'Aarattupuzha' and 'Arattupuzha' give one key.
CREATE OR REPLACE FUNCTION pg_temp.kam_sound_key(t TEXT) RETURNS TEXT LANGUAGE sql IMMUTABLE AS $f$
  SELECT REGEXP_REPLACE(
           REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(
             REGEXP_REPLACE(LOWER(t), '[^a-z0-9]', '', 'g'),
             'zh', 'z'), 'th', 't'), 'dh', 'd'), 'sh', 's'), 'ck', 'k'),
             'oo', 'u'), 'ee', 'i'), 'w', 'v'), 'y', 'i'),
           '(.)\1+', '\1', 'g')
$f$;

-- 1. Pincode + name without the office type.
WITH m AS (
  SELECT (ARRAY_AGG(pd.id))[1] AS id,
         (ARRAY_AGG(pd.district_id))[1] AS district_id,
         CAST(pd.pincode AS VARCHAR) AS pin_code,
         pg_temp.kam_po_key(pd.post_office_name) AS name_key
    FROM pincode_details pd
   WHERE pd.is_active = TRUE
     AND CAST(pd.pincode AS VARCHAR) IN (SELECT pin_code FROM kerala_address_master)
     AND NOT EXISTS (SELECT 1 FROM kerala_address_master x WHERE x.pincode_details_id = pd.id)
   GROUP BY 3, 4
  HAVING COUNT(*) = 1
), p AS (
  SELECT MIN(post_office_id) AS post_office_id,
         pin_code,
         pg_temp.kam_po_key(post_office) AS name_key
    FROM kerala_address_master
   WHERE record_type = 'POST_OFFICE' AND pincode_details_id IS NULL
   GROUP BY 2, 3
  HAVING COUNT(DISTINCT post_office_id) = 1
)
UPDATE kerala_address_master k
   SET pincode_details_id = m.id
  FROM p
  JOIN m ON m.pin_code = p.pin_code AND m.name_key = p.name_key
 WHERE p.name_key <> ''
   AND k.record_type = 'POST_OFFICE'
   AND k.pincode_details_id IS NULL
   AND k.post_office_id = p.post_office_id
   AND k.pin_code = p.pin_code
   AND (m.district_id IS NULL OR m.district_id = k.district_id);

-- 2. Same, allowing for spelling differences.
WITH m AS (
  SELECT (ARRAY_AGG(pd.id))[1] AS id,
         (ARRAY_AGG(pd.district_id))[1] AS district_id,
         CAST(pd.pincode AS VARCHAR) AS pin_code,
         pg_temp.kam_sound_key(pg_temp.kam_po_key(pd.post_office_name)) AS name_key
    FROM pincode_details pd
   WHERE pd.is_active = TRUE
     AND CAST(pd.pincode AS VARCHAR) IN (SELECT pin_code FROM kerala_address_master)
     AND NOT EXISTS (SELECT 1 FROM kerala_address_master x WHERE x.pincode_details_id = pd.id)
   GROUP BY 3, 4
  HAVING COUNT(*) = 1
), p AS (
  SELECT MIN(post_office_id) AS post_office_id,
         pin_code,
         pg_temp.kam_sound_key(pg_temp.kam_po_key(post_office)) AS name_key
    FROM kerala_address_master
   WHERE record_type = 'POST_OFFICE' AND pincode_details_id IS NULL
   GROUP BY 2, 3
  HAVING COUNT(DISTINCT post_office_id) = 1
)
UPDATE kerala_address_master k
   SET pincode_details_id = m.id
  FROM p
  JOIN m ON m.pin_code = p.pin_code AND m.name_key = p.name_key
 WHERE p.name_key <> ''
   AND k.record_type = 'POST_OFFICE'
   AND k.pincode_details_id IS NULL
   AND k.post_office_id = p.post_office_id
   AND k.pin_code = p.pin_code
   AND (m.district_id IS NULL OR m.district_id = k.district_id);

-- 3. Add and link post offices whose pincode has no unlinked row left in pincode_details.
WITH n AS MATERIALIZED (
  SELECT gen_random_uuid() AS id, s.*
    FROM (
          SELECT DISTINCT ON (k.post_office_id)
                 k.post_office_id, k.post_office, k.pin_code, k.district, k.district_id
            FROM kerala_address_master k
           WHERE k.record_type = 'POST_OFFICE'
             AND k.pincode_details_id IS NULL
             AND k.post_office_id IS NOT NULL
             AND k.post_office IS NOT NULL
             AND k.district_id IS NOT NULL
             AND k.pin_code ~ '^[1-9][0-9]{5}$'
             AND NOT EXISTS (
                   SELECT 1
                     FROM pincode_details pd
                    WHERE CAST(pd.pincode AS VARCHAR) = k.pin_code
                      AND NOT EXISTS (SELECT 1 FROM kerala_address_master x
                                       WHERE x.pincode_details_id = pd.id))
           ORDER BY k.post_office_id, k.id
         ) s
), ins AS (
  INSERT INTO pincode_details (id, pincode, post_office_name, name, district, district_id, is_active)
  SELECT id, CAST(pin_code AS INTEGER), post_office, post_office, LEFT(district, 100), district_id, TRUE
    FROM n
)
UPDATE kerala_address_master k
   SET pincode_details_id = n.id
  FROM n
 WHERE k.record_type = 'POST_OFFICE'
   AND k.pincode_details_id IS NULL
   AND k.post_office_id = n.post_office_id;
--rollback empty

--changeset kfonbss:0.0.145-kerala-missing-local-bodies splitStatements:false
CREATE OR REPLACE FUNCTION pg_temp.kam_sound_key(t TEXT) RETURNS TEXT LANGUAGE sql IMMUTABLE AS $f$
  SELECT REGEXP_REPLACE(
           REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(
             REGEXP_REPLACE(LOWER(t), '[^a-z0-9]', '', 'g'),
             'zh', 'z'), 'th', 't'), 'dh', 'd'), 'sh', 's'), 'ck', 'k'),
             'oo', 'u'), 'ee', 'i'), 'w', 'v'), 'y', 'i'),
           '(.)\1+', '\1', 'g')
$f$;

-- 'Municipal Corporation' and any other '... Corporation' spelling are the same type.
CREATE OR REPLACE FUNCTION pg_temp.kam_type_key(t TEXT) RETURNS TEXT LANGUAGE sql IMMUTABLE AS $f$
  SELECT CASE WHEN UPPER(t) LIKE '%CORPORATION%' THEN 'CORPORATION' ELSE UPPER(TRIM(t)) END
$f$;

-- 1. Local body type still without a link (Municipal Corporation).
UPDATE kerala_address_master k
   SET local_body_type_id = v.village_id
  FROM (
        SELECT (ARRAY_AGG(village_id))[1] AS village_id, pg_temp.kam_type_key(village_type) AS type_key
          FROM village_types
         GROUP BY 2
        HAVING COUNT(*) = 1
       ) v
 WHERE k.local_body_type_id IS NULL
   AND v.type_key = pg_temp.kam_type_key(k.local_body_type);

-- 2. District + type + name, allowing for spelling differences. Wards get the link of their body.
WITH m AS (
  SELECT (ARRAY_AGG(b.details_id))[1] AS id,
         b.district_entity AS district_id,
         pg_temp.kam_type_key(b.village_type) AS type_key,
         pg_temp.kam_sound_key(CASE WHEN pg_temp.kam_type_key(b.village_type) = 'BLOCK PANCHAYAT'
                                    THEN b.block_name ELSE b.village_name END) AS name_key
    FROM block_details b
   WHERE b.is_active = TRUE
     AND NOT EXISTS (SELECT 1 FROM kerala_address_master x WHERE x.block_details_id = b.details_id)
   GROUP BY 2, 3, 4
  HAVING COUNT(*) = 1
), p AS (
  SELECT MIN(local_body_code) AS local_body_code,
         district_id,
         pg_temp.kam_type_key(local_body_type) AS type_key,
         pg_temp.kam_sound_key(local_body) AS name_key
    FROM kerala_address_master
   WHERE record_type = 'LOCAL_BODY' AND block_details_id IS NULL
   GROUP BY 2, 3, 4
  HAVING COUNT(DISTINCT local_body_code) = 1
)
UPDATE kerala_address_master k
   SET block_details_id = m.id
  FROM p
  JOIN m ON m.district_id = p.district_id AND m.type_key = p.type_key AND m.name_key = p.name_key
 WHERE p.name_key <> ''
   AND k.block_details_id IS NULL
   AND k.local_body_code = p.local_body_code;

-- 3. Add and link local bodies whose district + type has no unlinked row left in block_details.
--    block_id is 0 (parent block unknown): the panchayat-name / block-name APIs fail on a NULL
--    block_id and leave out 0, so the added rural rows do not show up in those dropdowns.
WITH n AS MATERIALIZED (
  SELECT gen_random_uuid() AS id, s.*
    FROM (
          SELECT DISTINCT ON (k.local_body_code)
                 k.local_body_code, k.local_body, k.district_id,
                 d.id AS district_no, d.name AS district_name,
                 v.village_type, v.village_type_id, v.loc_type
            FROM kerala_address_master k
            JOIN district d ON d.district_id = k.district_id
            JOIN village_types v ON v.village_id = k.local_body_type_id
           WHERE k.record_type = 'LOCAL_BODY'
             AND k.block_details_id IS NULL
             AND k.local_body_code IS NOT NULL
             AND k.local_body IS NOT NULL
             AND NOT EXISTS (
                   SELECT 1
                     FROM block_details b
                    WHERE b.district_entity = k.district_id
                      AND pg_temp.kam_type_key(b.village_type) = pg_temp.kam_type_key(k.local_body_type)
                      AND NOT EXISTS (SELECT 1 FROM kerala_address_master x
                                       WHERE x.block_details_id = b.details_id))
           ORDER BY k.local_body_code, k.id
         ) s
), ins AS (
  INSERT INTO block_details (details_id, village_name, block_id, block_name, village_type,
                             village_type_id, district, district_id, loc_type, district_entity,
                             is_active)
  SELECT id, local_body, 0,
         CASE WHEN pg_temp.kam_type_key(village_type) = 'BLOCK PANCHAYAT' THEN local_body END,
         village_type, village_type_id, LEFT(district_name, 100), district_no, loc_type, district_id,
         TRUE
    FROM n
)
UPDATE kerala_address_master k
   SET block_details_id = n.id
  FROM n
 WHERE k.block_details_id IS NULL
   AND k.local_body_code = n.local_body_code;
--rollback empty
