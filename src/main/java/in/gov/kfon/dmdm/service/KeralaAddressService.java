package in.gov.kfon.dmdm.service;

import in.gov.kfon.dmdm.contract.KeralaAddressLookupDto;
import java.util.List;
import java.util.UUID;

public interface KeralaAddressService {

  List<KeralaAddressLookupDto> fetchDistricts();

  List<KeralaAddressLookupDto> fetchLocalBodyTypes();

  List<KeralaAddressLookupDto> fetchLocalBodies(String districtCode, String localBodyTypeCode);

  List<KeralaAddressLookupDto> fetchTaluks(String districtCode);

  List<KeralaAddressLookupDto> fetchVillages(String districtCode, String talukCode);

  List<KeralaAddressLookupDto> fetchWards(String localBodyCode);

  List<KeralaAddressLookupDto> fetchPostOffices(String districtCode);

  List<String> fetchPinCodes(String districtCode);

  List<KeralaAddressLookupDto> fetchPostOfficesByPinCode(String pinCode);

  // Lookups by master UUID; these replace the code-based ones above.

  List<KeralaAddressLookupDto> fetchLocalBodyTypesByDistrictId(UUID districtId);

  /** localBodyTypeId is optional. */
  List<KeralaAddressLookupDto> fetchLocalBodiesByDistrictId(UUID districtId, UUID localBodyTypeId);

  List<KeralaAddressLookupDto> fetchTaluksByDistrictId(UUID districtId);

  /** talukId is optional. */
  List<KeralaAddressLookupDto> fetchVillagesByDistrictId(UUID districtId, UUID talukId);

  List<KeralaAddressLookupDto> fetchWardsByLocalBodyId(UUID localBodyId);

  List<KeralaAddressLookupDto> fetchPostOfficesByDistrictId(UUID districtId);

  List<String> fetchPinCodesByDistrictId(UUID districtId);
}
