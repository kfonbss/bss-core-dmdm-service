--liquibase formatted sql

--changeset kfonbss:0.0.146-kerala-local-body-spelling
-- Links the 121 local bodies whose name is spelled too differently in block_details for the rules of
-- changelog-0.0.145. Each pair below was matched by hand: SEC local body code -> master name.
-- The master row is looked up by district + type + name, since its UUID differs per environment. The
-- type comes from the first letter of the code (B block, G grama, M municipality, C corporation).
-- Only empty links are filled, wards included, and master rows are not changed.
WITH map (code, master_name) AS (
  VALUES
  -- Alappuzha
  ('B04031', 'Thycattussery'), ('G04057', 'Chennithala Thriperumthura'), ('G04009', 'Kodamthuruthu'),
  ('G04008', 'Kuthiathodu'), ('G04034', 'Pulinkunnu'), ('G04005', 'Thaicattussery'),
  -- Ernakulam
  ('B07070', 'Mulamthuruthy'), ('B07073', 'Pampakuda'), ('B07071', 'Vadavucode'),
  ('G07052', 'Aikaranad'), ('G07071', 'Chengamanad'), ('G07029', 'Keezhmad'),
  ('G07040', 'Kumbalangy'), ('G07017', 'Malayattoor Neeleswaram'), ('G07047', 'Maneed'),
  ('G07043', 'Mulumthuruthy'), ('G07032', 'Mulavukad'), ('C07003', 'Cochin'),
  -- Idukki
  ('B06056', 'Nedumkandam'), ('G06003', 'Bisonvalley'), ('G06019', 'Nedumkandam'),
  ('G06051', 'Peerumedu'),
  -- Kannur
  ('G13050', 'Dharmadom'), ('G13026', 'Eruvassey'), ('G13012', 'Kangole Alapadamba'),
  ('G13076', 'Kelakom'), ('G13058', 'Kunnathuparamba'), ('G13027', 'Malapattom'),
  ('G13053', 'New Mahi'), ('G13055', 'Triprangottur'),
  -- Kasaragod
  ('B14149', 'Kasargod'), ('B14148', 'Manjewswaram'), ('B14152', 'Neeleswaram'),
  ('G14006', 'Bedaduka'), ('G14030', 'Kinanoor Karinthalam'), ('G14015', 'Kumbala'),
  ('G14008', 'Manjewswaram'), ('M14058', 'Kanjhangad'), ('M14059', 'Kasargod'),
  -- Kollam (East Kallada = Kizhakkekallada, kizhakku = east)
  ('G02028', 'Alayamon'), ('G02033', 'Ariencavu'), ('G02046', 'Kizhakkekallada'),
  ('G02047', 'Muntrothuruthu'), ('G02017', 'Mylam'), ('G02048', 'Thekkumbhagom'),
  -- Kottayam
  ('G05031', 'Kadanad'), ('G05024', 'Kuravilangad'), ('G05048', 'Manarcad'),
  ('G05052', 'Paippad'), ('G05047', 'Pallikkathode'), ('G05070', 'Panachikkad'),
  ('G05068', 'Parathode'), ('G05040', 'Thalanad'), ('G05042', 'Thidanad'), ('M05019', 'Pala'),
  -- Kozhikode
  ('G11042', 'Chemanachery'), ('G11045', 'Chengottukavu'), ('G11054', 'Koodaranji'),
  ('G11017', 'Maruthomkara'), ('G11018', 'Naripetta'), ('G11039', 'Unnikulum'),
  ('M11080', 'Feroke'), ('M11049', 'Quilandy'),
  -- Malappuram
  ('B10109', 'Areekkode'), ('G10072', 'Abdul Rahiman Nagar'), ('G10096', 'Alamcode'),
  ('G10029', 'Areekkode'), ('G10034', 'Chekkode'), ('G10015', 'Chelambra'),
  ('G10059', 'Irimbiliyam'), ('G10077', 'Uragam'), ('G10071', 'Perumana klari'),
  ('G10099', 'Perumpadappu'), ('G10035', 'Pulpatta'), ('G10074', 'Thennala'),
  -- Palakkad
  ('B09101', 'Kollamgode'), ('B09099', 'Kuzhalmannam'), ('G09034', 'Kottappadam'),
  ('G09019', 'Lakkidi-perur'), ('G09080', 'Marutharode'), ('G09049', 'Parali'),
  ('G09070', 'Pattencherry'), ('G09067', 'Puthunagaram'), ('G09088', 'Puducode'),
  ('G09042', 'Sholayar'), ('G09006', 'Thirumittacode'), ('G09021', 'Thrikkadeeri'),
  ('G09090', 'Vadakkancheri'), ('M09070', 'Cherpulassery'),
  -- Pathanamthitta
  ('B03030', 'Parakkode'), ('G03001', 'Anicadu'), ('G03022', 'Cherukole'), ('G03049', 'Erathu'),
  ('G03051', 'Kadampanadu'), ('G03015', 'Koipuram'), ('G03003', 'Kottanadu'),
  ('G03023', 'Kozhencherry'), ('G03006', 'Kunnathanam'), ('G03011', 'Nedumpuram'),
  ('G03042', 'Pandalam Thekkekara'), ('G03037', 'Pramadom'), ('G03018', 'Puramattom'),
  ('G03029', 'Ranni Perunad'), ('G03039', 'Vallicode'),
  -- Thiruvananthapuram
  ('G01043', 'Anad'), ('G01061', 'Anjuthengu'), ('G01011', 'Aryancode'),
  ('G01023', 'Malayinkeezh'), ('G01012', 'Ottasekharamangalam'),
  -- Thrissur
  ('G08057', 'Arimpoor'), ('G08088', 'Athirappally'), ('G08033', 'Kaiparamba'),
  ('G08034', 'Mulakunnathukavu'), ('G08005', 'Vadekkekad'), ('G08042', 'Vatanappilly'),
  ('G08022', 'Vallathol Nagar'), ('G08068', 'Varandarappilly'),
  -- Wayanad
  ('G12025', 'Mullamkolly'), ('G12020', 'Padinharethara'), ('G12004', 'Thondernad'),
  ('M12082', 'Sulthan Bathery')
), master AS (
  SELECT (ARRAY_AGG(x.details_id))[1] AS details_id, x.district_id, x.type_letter, x.name_key
    FROM (
          SELECT b.details_id,
                 b.district_entity AS district_id,
                 CASE WHEN UPPER(b.village_type) LIKE '%CORPORATION%' THEN 'C'
                      WHEN UPPER(TRIM(b.village_type)) = 'BLOCK PANCHAYAT' THEN 'B'
                      WHEN UPPER(TRIM(b.village_type)) = 'GRAMA PANCHAYAT' THEN 'G'
                      WHEN UPPER(TRIM(b.village_type)) = 'MUNICIPALITY' THEN 'M' END AS type_letter,
                 LOWER(TRIM(CASE WHEN UPPER(TRIM(b.village_type)) = 'BLOCK PANCHAYAT'
                                 THEN b.block_name ELSE b.village_name END)) AS name_key
            FROM block_details b
           WHERE b.is_active = TRUE
             AND NOT EXISTS (SELECT 1 FROM kerala_address_master u
                              WHERE u.block_details_id = b.details_id)
         ) x
   GROUP BY x.district_id, x.type_letter, x.name_key
  HAVING COUNT(*) = 1
)
UPDATE kerala_address_master k
   SET block_details_id = master.details_id
  FROM map
  JOIN master ON master.type_letter = LEFT(map.code, 1)
             AND master.name_key = LOWER(map.master_name)
 WHERE k.local_body_code = map.code
   AND k.district_id = master.district_id
   AND k.block_details_id IS NULL;
--rollback empty

--changeset kfonbss:0.0.146-kerala-ward-id
-- There is no ward master to link to, so kerala_address_master is the ward master itself and each
-- ward code gets its own UUID here.
ALTER TABLE kerala_address_master ADD COLUMN IF NOT EXISTS ward_id UUID;

WITH w AS MATERIALIZED (
  SELECT c.ward_code, gen_random_uuid() AS ward_id
    FROM (SELECT DISTINCT ward_code
            FROM kerala_address_master
           WHERE record_type = 'WARD' AND ward_code IS NOT NULL) c
)
UPDATE kerala_address_master k
   SET ward_id = w.ward_id
  FROM w
 WHERE k.record_type = 'WARD'
   AND k.ward_code = w.ward_code
   AND k.ward_id IS NULL;

CREATE INDEX IF NOT EXISTS idx_kam_ward_id ON kerala_address_master (ward_id);
--rollback ALTER TABLE kerala_address_master DROP COLUMN IF EXISTS ward_id;

--changeset kfonbss:0.0.146-kerala-post-office-spelling
-- Links the 98 post offices left after changelog-0.0.145. Each pair was matched by hand:
-- post_office_id -> pincode + name in pincode_details.

-- 1. Six of them are not in pincode_details under any similar name, so they are added.
INSERT INTO pincode_details (id, pincode, post_office_name, name, district, district_id, is_active)
SELECT gen_random_uuid(), CAST(map.pin_code AS INTEGER), map.master_name, map.master_name,
       k.district, k.district_id, TRUE
  FROM (VALUES
  ('PO-FD3A33247199E2C3', '670301', 'Madakkara'),
  ('PO-21137668A84F0469', '671552', 'Sheni'),
  ('PO-911EB6C220C39166', '685535', 'Viswanathapuram'),
  ('PO-92ED17FE24179D29', '686582', 'Kunnonni'),
  ('PO-7F34829BCD2C49A8', '691531', 'Court Complex'),
  ('PO-1ADE150F4A110CF1', '695141', 'Sivagiri mutt')
  ) AS map (post_office_id, pin_code, master_name)
  JOIN kerala_address_master k
    ON k.record_type = 'POST_OFFICE'
   AND k.post_office_id = map.post_office_id
   AND k.pin_code = map.pin_code
 WHERE k.pincode_details_id IS NULL
   AND NOT EXISTS (SELECT 1 FROM pincode_details pd
                    WHERE pd.pincode = CAST(map.pin_code AS INTEGER)
                      AND LOWER(TRIM(pd.post_office_name)) = LOWER(map.master_name));

-- 2. Link all 98. The district is not compared, because some post offices are listed under a
--    neighbouring district in one of the two tables, and five are listed under two districts in the
--    Kerala data. The pincode and name still identify the same post office.
UPDATE kerala_address_master k
   SET pincode_details_id = pd.id
  FROM (VALUES
  ('PO-016158AAB0AFA9B7', '670011', 'Chirakk R.S.'),
  ('PO-09599EACCF85B39F', '670301', 'Cherukun R.S.'),
  ('PO-FD3A33247199E2C3', '670301', 'Madakkara'),
  ('PO-54588E1EB203760E', '670307', 'Chalakkode'),
  ('PO-9D18D2D3C421114C', '670307', 'Payyan R.S.'),
  ('PO-D56E2F5B68F66640', '670307', 'Vellur'),
  ('PO-0EED13C99C0EBADF', '670307', 'Vellur'),
  ('PO-F74D8CA5A8646A39', '670582', 'Pulikurumba'),
  ('PO-CF5F0F7813B9F4C9', '670612', 'Kezhallur'),
  ('PO-8E32F68DDCF3FD8E', '670612', 'Vengad'),
  ('PO-56E0D509549AB86A', '670612', 'Vengad'),
  ('PO-FC452826B1C3B681', '670631', 'Nediyenga'),
  ('PO-F938721CABA3AE7E', '670633', 'Kanjirakolly'),
  ('PO-A035E6151BD147CD', '670644', 'Cherakkara(wayanad)'),
  ('PO-38AC42731688DAB7', '670644', 'Porur(wayanad)'),
  ('PO-CE9050BDB21DA609', '671312', 'Valiaparaba'),
  ('PO-D845546C7B5CC8C1', '671314', 'Padnekkad'),
  ('PO-916C2BB0D98A5651', '671318', 'Paniyal'),
  ('PO-6A4F0D10DC77266B', '671319', 'Umda - Padinhare'),
  ('PO-782A5714D57AF827', '671324', 'Ichlangodu'),
  ('PO-BE81191868B16A8D', '671531', 'Kanhiradkam'),
  ('PO-B95E82025E0FE9AD', '671541', 'Chengala'),
  ('PO-E6356EC78F0F9F4A', '671541', 'Manimoole'),
  ('PO-15C8E4CE90E7B816', '671543', 'Belluru'),
  ('PO-032758DC126C1584', '671552', 'Balemoole'),
  ('PO-21137668A84F0469', '671552', 'Sheni'),
  ('PO-11C4D6076CA92FCF', '673122', 'Kottathara'),
  ('PO-1149AEF0FC4C1BCC', '673572', 'Valiyaparamba'),
  ('PO-11760E4BD988B8A1', '673572', 'Valiyaparamba'),
  ('PO-EABE38EEE1D80240', '673577', 'Chembra'),
  ('PO-2C3E7E7AF259752F', '673577', 'Chembra'),
  ('PO-CDDF38713BBDF972', '673579', 'Pakkom'),
  ('PO-47E6642FCE1D3CCA', '673579', 'Pakkom'),
  ('PO-03FD6F9CBF8BBF30', '673633', 'Puducode - Feroke'),
  ('PO-4887B8CD1F81FD3B', '673641', 'Palakkad(MLP)'),
  ('PO-9CD6723A0A88D11C', '676101', 'Tirur(kerala)'),
  ('PO-5C5A02B8763EAF1A', '679301', 'Mangalam(OPM)'),
  ('PO-629D250348029DF8', '679506', 'Thekkumuri (CPL)'),
  ('PO-5F681BD57641FAA5', '679522', 'Edakode(Pavukonam)'),
  ('PO-4E5D7B1496ED693A', '679534', 'Kottapadam(TTL)'),
  ('PO-835331AB211B45C6', '680741', 'Alathur(Thrissur)'),
  ('PO-71E432A64FADD191', '683544', 'Cheranalloor(PBR)'),
  ('PO-F5FC9052E29AC4CD', '683594', 'Kuthiathode(EKM)'),
  ('PO-041935F959396202', '685533', 'Pampa Dam'),
  ('PO-911EB6C220C39166', '685535', 'Viswanathapuram'),
  ('PO-ADFE023CFD10FBE4', '685619', 'Vattappara (UBC)'),
  ('PO-9263D1441F5CBADB', '686008', 'Apporkara'),
  ('PO-503E2ED05087AEAE', '686509', 'Prpose'),
  ('PO-5DA87E0DAB92E395', '686510', 'Mukkoottuthara'),
  ('PO-A10428AA947FDD5F', '686510', 'Venkurinji'),
  ('PO-1807076C2F9B6740', '686574', 'Ponand-karur'),
  ('PO-9798EC125EA4A0DC', '686575', 'Palai'),
  ('PO-B2397954171425D1', '686575', 'Palai Market Junction'),
  ('PO-92ED17FE24179D29', '686582', 'Kunnonni'),
  ('PO-C2358F02FDC3B8CD', '686605', 'Vadakara - Thalayolaparabu'),
  ('PO-E322378BFA74F7FE', '686693', 'Perumannoor(KGM)'),
  ('PO-68268A965BF243A5', '688503', 'Nedumudy EDB.O'),
  ('PO-15CE6D8C974414D9', '688522', 'Kattoor Kalavoor EDB.O'),
  ('PO-5469E88AA5275D52', '688522', 'Pollethai EDB.O'),
  ('PO-6962BFF7F56C00F2', '688523', 'Mararikulam North EDB.O'),
  ('PO-F3F1BDC0E645F624', '688526', 'Manappuram EDB.O'),
  ('PO-867FF042CB829FAE', '688526', 'Naduvathnagar EDB.O'),
  ('PO-D49CD4B574169E0B', '688526', 'Panavally EDB.O'),
  ('PO-8B1F79872A1ABF69', '688526', 'Trichattukulam EDB.O'),
  ('PO-E67A2D12F1C988DE', '688529', 'Vettackal EDB.O'),
  ('PO-A0A3DB3291394BD6', '688530', 'Chethy GDB.O'),
  ('PO-57CD3338FC8A03F8', '688530', 'Thaickal EDB.O'),
  ('PO-181AEB06552096D2', '688537', 'Chandiroor EDB.O'),
  ('PO-79CBBE35C66F97F9', '688537', 'Ezhupunna EDB.O'),
  ('PO-E764C2CB0FDC4C8A', '688537', 'Ezhupunna South EDB.O'),
  ('PO-CA77D41B4F05D286', '688538', 'Aryad North EDB.O'),
  ('PO-D75C9ADF11B91E3C', '688539', 'Cherthala South EDB.O'),
  ('PO-AF21B6104B99B44E', '688539', 'Maruthorvattom EDB.O'),
  ('PO-F1626E8A9FC5134E', '688539', 'Varanadu EDB.O'),
  ('PO-88D46C451F86C3B8', '688541', 'Kochuramapuram EDB.O'),
  ('PO-C80E172ADE6F6383', '688541', 'Thirunallur EDB.O'),
  ('PO-313CA09B7B6F9A09', '688561', 'Ambalapuzha East EDB.O'),
  ('PO-208CCB53DD205702', '688561', 'Karumady EDB.O'),
  ('PO-C224B6B79B57F5E1', '688561', 'Purakad EDB.O'),
  ('PO-A700C8D69AABF5B8', '688561', 'Thottappally EDB.O'),
  ('PO-7C950E0D50A9CBC3', '688582', 'Kanichukulangara EDB.O'),
  ('PO-5582826733E278C8', '689621', 'Vdakkumbhagom'),
  ('PO-A50AEA714EEC0506', '689694', 'Mancode'),
  ('PO-7F9C871AA7193B6F', '689695', 'Kurumbakara'),
  ('PO-BF860A7D9839B6CE', '690547', 'Prayar'),
  ('PO-68A428A6A6B59883', '691509', 'Thrioppilazhikom'),
  ('PO-23DFE8B3BE51EDDB', '691523', 'Adur( Kla)'),
  ('PO-07823F756261CFE0', '691526', 'Thazhathuvadakku'),
  ('PO-7F34829BCD2C49A8', '691531', 'Court Complex'),
  ('PO-18B34E2A5E61F593', '691536', 'Chariparabu'),
  ('PO-9C9D299D9771DA26', '691552', 'Edakkad'),
  ('PO-FC434765E897B441', '691556', 'Chelikuzhy'),
  ('PO-B0BC1D6F4EB57A11', '691574', 'Kizhakkenela'),
  ('PO-D350C08E30BF5D45', '695124', 'Kottackal (TVM)'),
  ('PO-1ADE150F4A110CF1', '695141', 'Sivagiri mutt'),
  ('PO-CC0C3743F490B33C', '695505', 'Koothali(TVM)'),
  ('PO-20B95A0E5CFF9B20', '695562', 'Vattakarikkakom'),
  ('PO-C5BE68C697F08081', '695574', 'Kottoor(TVM)')
  ) AS map (post_office_id, pin_code, master_name)
  JOIN (
        SELECT (ARRAY_AGG(id))[1] AS id, pincode, LOWER(TRIM(post_office_name)) AS name_key
          FROM pincode_details
         WHERE is_active = TRUE
         GROUP BY 2, 3
        HAVING COUNT(*) = 1
       ) pd ON pd.pincode = CAST(map.pin_code AS INTEGER)
           AND pd.name_key = LOWER(map.master_name)
 WHERE k.record_type = 'POST_OFFICE'
   AND k.post_office_id = map.post_office_id
   AND k.pin_code = map.pin_code
   AND k.pincode_details_id IS NULL;
--rollback empty
