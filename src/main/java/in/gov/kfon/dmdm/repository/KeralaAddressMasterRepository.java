package in.gov.kfon.dmdm.repository;

import in.gov.kfon.dmdm.model.KeralaAddressMaster;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface KeralaAddressMasterRepository extends JpaRepository<KeralaAddressMaster, Long> {

  /**
   * Leaves out District Panchayat (1) and Block Panchayat (2). An address is picked by its Grama
   * Panchayat, Municipality or Municipal Corporation.
   */
  String ADDRESS_LOCAL_BODY_TYPES = " AND k.localBodyTypeCode NOT IN ('1', '2')";

  @Query(
      "SELECT DISTINCT k.districtCode, k.district, k.districtId, k.stateCode"
          + " FROM KeralaAddressMaster k"
          + " WHERE k.recordType = 'DISTRICT' AND k.districtCode IS NOT NULL"
          + " ORDER BY k.district")
  List<Object[]> findDistinctDistricts();

  @Query(
      "SELECT DISTINCT k.localBodyTypeCode, k.localBodyType, k.localBodyTypeId"
          + " FROM KeralaAddressMaster k"
          + " WHERE k.recordType = 'LOCAL_BODY_TYPE' AND k.localBodyTypeCode IS NOT NULL"
          + ADDRESS_LOCAL_BODY_TYPES
          + " ORDER BY k.localBodyType")
  List<Object[]> findDistinctLocalBodyTypes();

  @Query(
      "SELECT DISTINCT k.localBodyCode, k.localBody, k.localBodyLgdCode FROM KeralaAddressMaster k"
          + " WHERE k.recordType = 'LOCAL_BODY' AND k.districtCode = :districtCode"
          + " ORDER BY k.localBody")
  List<Object[]> findLocalBodiesByDistrict(@Param("districtCode") String districtCode);

  @Query(
      "SELECT DISTINCT k.localBodyCode, k.localBody, k.localBodyLgdCode FROM KeralaAddressMaster k"
          + " WHERE k.recordType = 'LOCAL_BODY'"
          + " AND k.districtCode = :districtCode"
          + " AND k.localBodyTypeCode = :localBodyTypeCode"
          + " ORDER BY k.localBody")
  List<Object[]> findLocalBodiesByDistrictAndType(
      @Param("districtCode") String districtCode,
      @Param("localBodyTypeCode") String localBodyTypeCode);

  @Query(
      "SELECT DISTINCT k.talukCode, k.taluk FROM KeralaAddressMaster k"
          + " WHERE k.recordType = 'TALUK' AND k.districtCode = :districtCode"
          + " AND k.talukCode IS NOT NULL"
          + " ORDER BY k.taluk")
  List<Object[]> findTaluksByDistrict(@Param("districtCode") String districtCode);

  @Query(
      "SELECT DISTINCT k.villageCode, k.village FROM KeralaAddressMaster k"
          + " WHERE k.recordType = 'VILLAGE' AND k.districtCode = :districtCode"
          + " AND k.villageCode IS NOT NULL"
          + " ORDER BY k.village")
  List<Object[]> findVillagesByDistrict(@Param("districtCode") String districtCode);

  @Query(
      "SELECT DISTINCT k.villageCode, k.village FROM KeralaAddressMaster k"
          + " WHERE k.recordType = 'VILLAGE'"
          + " AND k.districtCode = :districtCode"
          + " AND k.talukCode = :talukCode"
          + " ORDER BY k.village")
  List<Object[]> findVillagesByDistrictAndTaluk(
      @Param("districtCode") String districtCode, @Param("talukCode") String talukCode);

  @Query(
      value =
          "SELECT DISTINCT ward_code, ward_number, ward FROM kerala_address_master"
              + " WHERE record_type = 'WARD' AND local_body_code = :localBodyCode"
              + " ORDER BY LPAD(ward_number, 5, '0')",
      nativeQuery = true)
  List<Object[]> findWardsByLocalBody(@Param("localBodyCode") String localBodyCode);

  @Query(
      "SELECT DISTINCT k.postOfficeId, k.postOffice, k.pinCode FROM KeralaAddressMaster k"
          + " WHERE k.recordType = 'POST_OFFICE' AND k.districtCode = :districtCode"
          + " ORDER BY k.postOffice")
  List<Object[]> findPostOfficesByDistrict(@Param("districtCode") String districtCode);

  @Query(
      "SELECT DISTINCT k.pinCode FROM KeralaAddressMaster k"
          + " WHERE k.recordType = 'POST_OFFICE' AND k.districtCode = :districtCode"
          + " AND k.pinCode IS NOT NULL"
          + " ORDER BY k.pinCode")
  List<String> findPinCodesByDistrict(@Param("districtCode") String districtCode);

  @Query(
      "SELECT DISTINCT k.districtCode, k.district, k.postOfficeId, k.postOffice, k.pinCode,"
          + " k.pincodeDetailsId, k.districtId, k.stateCode"
          + " FROM KeralaAddressMaster k"
          + " WHERE k.recordType = 'POST_OFFICE' AND k.pinCode = :pinCode"
          + " ORDER BY k.postOffice")
  List<Object[]> findPostOfficesByPinCode(@Param("pinCode") String pinCode);

  // Lookups by master UUID. Rows are (code, name, master id[, extra]).

  /** Read from the LOCAL_BODY rows, since the LOCAL_BODY_TYPE rows carry no district. */
  @Query(
      "SELECT DISTINCT k.localBodyTypeCode, k.localBodyType, k.localBodyTypeId"
          + " FROM KeralaAddressMaster k"
          + " WHERE k.recordType = 'LOCAL_BODY' AND k.districtId = :districtId"
          + " AND k.localBodyTypeCode IS NOT NULL"
          + ADDRESS_LOCAL_BODY_TYPES
          + " ORDER BY k.localBodyType")
  List<Object[]> findLocalBodyTypesByDistrictId(@Param("districtId") UUID districtId);

  @Query(
      "SELECT DISTINCT k.localBodyCode, k.localBody, k.blockDetailsId, k.localBodyLgdCode"
          + " FROM KeralaAddressMaster k"
          + " WHERE k.recordType = 'LOCAL_BODY' AND k.districtId = :districtId"
          + ADDRESS_LOCAL_BODY_TYPES
          + " ORDER BY k.localBody")
  List<Object[]> findLocalBodiesByDistrictId(@Param("districtId") UUID districtId);

  @Query(
      "SELECT DISTINCT k.localBodyCode, k.localBody, k.blockDetailsId, k.localBodyLgdCode"
          + " FROM KeralaAddressMaster k"
          + " WHERE k.recordType = 'LOCAL_BODY'"
          + " AND k.districtId = :districtId"
          + " AND k.localBodyTypeId = :localBodyTypeId"
          + ADDRESS_LOCAL_BODY_TYPES
          + " ORDER BY k.localBody")
  List<Object[]> findLocalBodiesByDistrictIdAndTypeId(
      @Param("districtId") UUID districtId, @Param("localBodyTypeId") UUID localBodyTypeId);

  /**
   * Local bodies linked to the pin code, either directly (URBAN_BODY_PIN) or through the villages of
   * the pin code. Rows are (code, name, master id, LGD code, type code, type, type id, district id).
   */
  @Query(
      "SELECT DISTINCT k.localBodyCode, k.localBody, k.blockDetailsId, k.localBodyLgdCode,"
          + " k.localBodyTypeCode, k.localBodyType, k.localBodyTypeId, k.districtId"
          + " FROM KeralaAddressMaster k"
          + " WHERE k.recordType = 'LOCAL_BODY' AND k.districtId IS NOT NULL"
          + " AND (k.localBodyCode IN (SELECT u.localBodyCode FROM KeralaAddressMaster u"
          + " WHERE u.recordType = 'URBAN_BODY_PIN' AND u.pinCode = :pinCode)"
          + " OR k.localBodyCode IN (SELECT l.localBodyCode"
          + " FROM KeralaAddressMaster l, KeralaAddressMaster v"
          + " WHERE l.recordType = 'LOCAL_BODY_VILLAGE' AND v.recordType = 'VILLAGE_PIN'"
          + " AND l.villageCode = v.villageCode AND v.pinCode = :pinCode))"
          + ADDRESS_LOCAL_BODY_TYPES
          + " ORDER BY k.localBodyType, k.localBody")
  List<Object[]> findLocalBodiesByPinCode(@Param("pinCode") String pinCode);

  @Query(
      "SELECT DISTINCT k.talukCode, k.taluk, k.subDistrictId FROM KeralaAddressMaster k"
          + " WHERE k.recordType = 'TALUK' AND k.districtId = :districtId"
          + " AND k.talukCode IS NOT NULL"
          + " ORDER BY k.taluk")
  List<Object[]> findTaluksByDistrictId(@Param("districtId") UUID districtId);

  @Query(
      "SELECT DISTINCT k.villageCode, k.village, k.villageId FROM KeralaAddressMaster k"
          + " WHERE k.recordType = 'VILLAGE' AND k.districtId = :districtId"
          + " AND k.villageCode IS NOT NULL"
          + " ORDER BY k.village")
  List<Object[]> findVillagesByDistrictId(@Param("districtId") UUID districtId);

  @Query(
      "SELECT DISTINCT k.villageCode, k.village, k.villageId FROM KeralaAddressMaster k"
          + " WHERE k.recordType = 'VILLAGE'"
          + " AND k.districtId = :districtId"
          + " AND k.subDistrictId = :talukId"
          + " AND k.villageCode IS NOT NULL"
          + " ORDER BY k.village")
  List<Object[]> findVillagesByDistrictIdAndTalukId(
      @Param("districtId") UUID districtId, @Param("talukId") UUID talukId);

  /**
   * Rows are (ward code, ward number, ward name, district id, ward id). DISTINCT is in a subquery
   * because Postgres does not allow SELECT DISTINCT to be ordered by an expression that is not
   * selected.
   */
  @Query(
      value =
          "SELECT w.ward_code, w.ward_number, w.ward, w.district_id, w.ward_id FROM ("
              + "SELECT DISTINCT ward_code, ward_number, ward, district_id, ward_id"
              + " FROM kerala_address_master"
              + " WHERE record_type = 'WARD' AND block_details_id = :localBodyId) w"
              + " ORDER BY LPAD(w.ward_number, 5, '0')",
      nativeQuery = true)
  List<Object[]> findWardsByLocalBodyId(@Param("localBodyId") UUID localBodyId);

  @Query(
      "SELECT DISTINCT k.postOfficeId, k.postOffice, k.pincodeDetailsId, k.pinCode,"
          + " k.stateCode, k.district"
          + " FROM KeralaAddressMaster k"
          + " WHERE k.recordType = 'POST_OFFICE' AND k.districtId = :districtId"
          + " ORDER BY k.postOffice")
  List<Object[]> findPostOfficesByDistrictId(@Param("districtId") UUID districtId);

  /** Rows are (code, name, master id, taluk id, taluk code, taluk, pin code). */
  @Query(
      "SELECT DISTINCT k.villageCode, k.village, k.villageId, k.subDistrictId, k.talukCode,"
          + " k.taluk, k.pinCode"
          + " FROM KeralaAddressMaster k"
          + " WHERE k.recordType = 'VILLAGE_PIN' AND k.districtId = :districtId"
          + " AND k.villageCode IS NOT NULL AND k.pinCode IS NOT NULL"
          + " ORDER BY k.taluk, k.village")
  List<Object[]> findPinCodeVillagesByDistrictId(@Param("districtId") UUID districtId);

  /** Rows are (code, name, master id, taluk id, taluk code, taluk, district id). */
  @Query(
      "SELECT DISTINCT k.villageCode, k.village, k.villageId, k.subDistrictId, k.talukCode,"
          + " k.taluk, k.districtId"
          + " FROM KeralaAddressMaster k"
          + " WHERE k.recordType = 'VILLAGE_PIN' AND k.pinCode = :pinCode"
          + " AND k.villageCode IS NOT NULL AND k.districtId IS NOT NULL"
          + " ORDER BY k.taluk, k.village")
  List<Object[]> findVillagesByPinCode(@Param("pinCode") String pinCode);

  @Query(
      "SELECT DISTINCT k.pinCode FROM KeralaAddressMaster k"
          + " WHERE k.recordType = 'POST_OFFICE' AND k.districtId = :districtId"
          + " AND k.pinCode IS NOT NULL"
          + " ORDER BY k.pinCode")
  List<String> findPinCodesByDistrictId(@Param("districtId") UUID districtId);
}
