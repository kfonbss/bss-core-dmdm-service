--liquibase formatted sql

--changeset kfonbss:0.0.139-pop-master-district-id
-- pop_master.district_id: district.district_id of the district named in pop_master.district.
ALTER TABLE pop_master ADD COLUMN IF NOT EXISTS district_id UUID;

UPDATE pop_master p
SET district_id = (
  SELECT d.district_id
  FROM district d
  WHERE UPPER(TRIM(d.name)) = UPPER(TRIM(p.district))
  ORDER BY d.is_active DESC NULLS LAST, d.id
  LIMIT 1
)
WHERE p.district_id IS NULL
  AND p.district IS NOT NULL;

CREATE INDEX IF NOT EXISTS idx_pop_master_district_id ON pop_master (district_id);
