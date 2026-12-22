package in.gov.kfon.dmdm.service;

import in.gov.kfon.dmdm.contract.KeralaAddressLookupDto;
import java.util.List;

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
}
