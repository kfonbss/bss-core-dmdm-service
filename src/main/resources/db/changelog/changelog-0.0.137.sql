--liquibase formatted sql

--changeset kfonbss:0.0.137-isp-master
-- Master list of Internet Service Providers operating in India.
CREATE TABLE IF NOT EXISTS isp_master (
  id UUID DEFAULT gen_random_uuid() NOT NULL PRIMARY KEY,
  code VARCHAR(64) NOT NULL UNIQUE,
  name VARCHAR(256) NOT NULL,
  brand_name VARCHAR(128),
  ownership_type VARCHAR(32),
  service_type VARCHAR(32),
  headquarters_city VARCHAR(128),
  headquarters_state VARCHAR(128),
  website VARCHAR(256),
  display_order INT DEFAULT 0,
  is_active BOOLEAN DEFAULT TRUE,
  created_date TIMESTAMP,
  modified_date TIMESTAMP,
  created_by UUID,
  modified_by UUID
);

-- ownership_type: CENTRAL_PSU / STATE_GOVT / PRIVATE
-- service_type: FIXED (wired broadband), WIRELESS (fixed wireless), FIXED_MOBILE (wired + mobile data)
INSERT INTO isp_master (code, name, brand_name, ownership_type, service_type, headquarters_city, headquarters_state, website, display_order, is_active, created_date) VALUES
  ('KFON', 'Kerala Fibre Optic Network Limited', 'KFON', 'STATE_GOVT', 'FIXED', 'Thiruvananthapuram', 'Kerala', 'https://kfon.in', 1, TRUE, NOW()),
  ('BSNL', 'Bharat Sanchar Nigam Limited', 'BSNL', 'CENTRAL_PSU', 'FIXED_MOBILE', 'New Delhi', 'Delhi', 'https://www.bsnl.co.in', 2, TRUE, NOW()),
  ('MTNL', 'Mahanagar Telephone Nigam Limited', 'MTNL', 'CENTRAL_PSU', 'FIXED_MOBILE', 'New Delhi', 'Delhi', 'https://www.mtnl.in', 3, TRUE, NOW()),
  ('RAILTEL', 'RailTel Corporation of India Limited', 'RailWire', 'CENTRAL_PSU', 'FIXED', 'Gurugram', 'Haryana', 'https://www.railtelindia.com', 4, TRUE, NOW()),
  ('JIO', 'Reliance Jio Infocomm Limited', 'JioFiber', 'PRIVATE', 'FIXED_MOBILE', 'Navi Mumbai', 'Maharashtra', 'https://www.jio.com', 5, TRUE, NOW()),
  ('AIRTEL', 'Bharti Airtel Limited', 'Airtel Xstream Fiber', 'PRIVATE', 'FIXED_MOBILE', 'New Delhi', 'Delhi', 'https://www.airtel.in', 6, TRUE, NOW()),
  ('VI', 'Vodafone Idea Limited', 'Vi', 'PRIVATE', 'FIXED_MOBILE', 'Mumbai', 'Maharashtra', 'https://www.myvi.in', 7, TRUE, NOW()),
  ('ACT', 'Atria Convergence Technologies Limited', 'ACT Fibernet', 'PRIVATE', 'FIXED', 'Bengaluru', 'Karnataka', 'https://www.actcorp.in', 8, TRUE, NOW()),
  ('HATHWAY', 'Hathway Cable and Datacom Limited', 'Hathway', 'PRIVATE', 'FIXED', 'Mumbai', 'Maharashtra', 'https://www.hathway.com', 9, TRUE, NOW()),
  ('TATA_PLAY_FIBER', 'Tata Play Broadband Private Limited', 'Tata Play Fiber', 'PRIVATE', 'FIXED', 'Mumbai', 'Maharashtra', 'https://www.tataplayfiber.com', 10, TRUE, NOW()),
  ('TATA_COMMUNICATIONS', 'Tata Communications Limited', 'Tata Communications', 'PRIVATE', 'FIXED', 'Mumbai', 'Maharashtra', 'https://www.tatacommunications.com', 11, TRUE, NOW()),
  ('EXCITEL', 'Excitel Broadband Private Limited', 'Excitel', 'PRIVATE', 'FIXED', 'New Delhi', 'Delhi', 'https://www.excitel.com', 12, TRUE, NOW()),
  ('SPECTRA', 'Shyam Spectra Private Limited', 'Spectra', 'PRIVATE', 'FIXED', 'New Delhi', 'Delhi', 'https://www.spectra.co', 13, TRUE, NOW()),
  ('YOU_BROADBAND', 'You Broadband India Limited', 'YOU Broadband', 'PRIVATE', 'FIXED', NULL, NULL, 'https://www.youbroadband.in', 14, TRUE, NOW()),
  ('TIKONA', 'Tikona Infinet Private Limited', 'Tikona', 'PRIVATE', 'WIRELESS', 'Mumbai', 'Maharashtra', 'https://www.tikona.in', 15, TRUE, NOW()),
  ('SIFY', 'Sify Technologies Limited', 'Sify', 'PRIVATE', 'FIXED', 'Chennai', 'Tamil Nadu', 'https://www.sify.com', 16, TRUE, NOW()),
  ('GTPL', 'GTPL Hathway Limited', 'GTPL Broadband', 'PRIVATE', 'FIXED', 'Ahmedabad', 'Gujarat', 'https://www.gtpl.net', 17, TRUE, NOW()),
  ('DEN', 'DEN Networks Limited', 'DEN Broadband', 'PRIVATE', 'FIXED', 'New Delhi', 'Delhi', 'https://www.dennetworks.com', 18, TRUE, NOW()),
  ('ASIANET', 'Asianet Satellite Communications Private Limited', 'Asianet Broadband', 'PRIVATE', 'FIXED', 'Thiruvananthapuram', 'Kerala', 'https://www.asianet.co.in', 19, TRUE, NOW()),
  ('KERALA_VISION', 'Kerala Communicators Cable Limited', 'Kerala Vision Broadband', 'PRIVATE', 'FIXED', 'Kochi', 'Kerala', NULL, 20, TRUE, NOW()),
  ('ALLIANCE', 'Alliance Broadband Services Private Limited', 'Alliance Broadband', 'PRIVATE', 'FIXED', 'Kolkata', 'West Bengal', 'https://www.alliancebroadband.in', 21, TRUE, NOW()),
  ('CONNECT', 'Quadrant Televentures Limited', 'Connect Broadband', 'PRIVATE', 'FIXED_MOBILE', 'Mohali', 'Punjab', 'https://www.connectzone.in', 22, TRUE, NOW()),
  ('OTHERS', 'Others', 'Others', NULL, NULL, NULL, NULL, NULL, 99, TRUE, NOW())
ON CONFLICT (code) DO NOTHING;
