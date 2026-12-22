package in.gov.kfon.dmdm.repository;

import in.gov.kfon.dmdm.model.KeralaAddressMaster;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface KeralaAddressMasterRepository extends JpaRepository<KeralaAddressMaster, Long> {

  @Query(
      "SELECT DISTINCT k.districtCode, k.district FROM KeralaAddressMaster k"
          + " WHERE k.recordType = 'DISTRICT' AND k.districtCode IS NOT NULL"
          + " ORDER BY k.district")
  List<Object[]> findDistinctDistricts();

  @Query(
      "SELECT DISTINCT k.localBodyTypeCode, k.localBodyType FROM KeralaAddressMaster k"
          + " WHERE k.recordType = 'LOCAL_BODY_TYPE' AND k.localBodyTypeCode IS NOT NULL"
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
      "SELECT DISTINCT k.districtCode, k.district, k.postOfficeId, k.postOffice, k.pinCode"
          + " FROM KeralaAddressMaster k"
          + " WHERE k.recordType = 'POST_OFFICE' AND k.pinCode = :pinCode"
          + " ORDER BY k.postOffice")
  List<Object[]> findPostOfficesByPinCode(@Param("pinCode") String pinCode);
}
