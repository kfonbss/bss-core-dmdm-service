--liquibase formatted sql

--changeset kfonbss:0.0.143-kerala-missing-taluks
-- Adds the Kerala taluks missing from sub_district and links them in kerala_address_master.
-- Existing sub_district rows are never changed.

-- 1. Link again by code, for sub_district rows loaded after changelog-0.0.142 ran.
UPDATE kerala_address_master k
   SET sub_district_id = s.sub_district_id
  FROM sub_district s
 WHERE k.sub_district_id IS NULL
   AND s.code = LPAD(k.taluk_code, 5, '0')
   AND s.district_id = k.district_id;

-- 2. Link by name within the district, for taluks stored under a different code, so that step 3
--    does not add the same taluk twice.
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

-- 3. Add the rest. A code already used by another district is skipped and stays unlinked.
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

-- 4. Link the added taluks.
UPDATE kerala_address_master k
   SET sub_district_id = s.sub_district_id
  FROM sub_district s
 WHERE k.sub_district_id IS NULL
   AND s.code = LPAD(k.taluk_code, 5, '0')
   AND s.district_id = k.district_id;
--rollback empty

--changeset kfonbss:0.0.143-kerala-missing-villages
-- Adds the Kerala villages missing from village, under the taluk linked above, and links them in
-- kerala_address_master. Existing village rows are never changed.

-- 1. Link again by code, for village rows loaded after changelog-0.0.142 ran.
UPDATE kerala_address_master k
   SET village_id = v.village_id
  FROM village v
  JOIN sub_district s ON s.sub_district_id = v.sub_district_id
 WHERE k.village_id IS NULL
   AND v.code = LPAD(k.village_code, 6, '0')
   AND s.district_id = k.district_id;

-- 2. Add the missing villages.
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

-- 3. Link the added villages.
UPDATE kerala_address_master k
   SET village_id = v.village_id
  FROM village v
  JOIN sub_district s ON s.sub_district_id = v.sub_district_id
 WHERE k.village_id IS NULL
   AND v.code = LPAD(k.village_code, 6, '0')
   AND s.district_id = k.district_id;
--rollback empty
