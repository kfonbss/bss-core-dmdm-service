package in.gov.kfon.dmdm.service;

import in.gov.kfon.dmdm.contract.CommonLookUp;
import in.gov.kfon.dmdm.contract.PinCodeDistrictResponse;
import in.gov.kfon.dmdm.contract.PincodePostOfficesResponse;
import java.util.List;
import java.util.UUID;

public interface PincodeService {

  List<CommonLookUp> fetchAllPincodes(String stateCode);

  CommonLookUp fetchPincodeById(UUID id);

  List<CommonLookUp> fetchAllPincodeDetails(String stateCode);

  CommonLookUp fetchPincodeDetailsById(UUID id);

  List<CommonLookUp> fetchPostOfficeByPincode(String pincode);

  List<CommonLookUp> fetchPostOfficeDetailsByPincode(Integer pincode);

  /**
   * Post offices of the pincode, only if it lies in the given circle; otherwise the pincode is
   * reported as not serviceable in that circle.
   */
  List<CommonLookUp> fetchPostOfficeDetailsByPincode(Integer pincode, String stateCode);

  /**
   * Active post offices of the given pincodes, grouped per pincode in ascending order; pincodes
   * with no data are skipped.
   */
  List<PincodePostOfficesResponse> fetchPostOfficeDetailsByPincodes(List<Integer> pincodes);

  PinCodeDistrictResponse getDistrictDetails(Integer pinCode);

  List<CommonLookUp> fetchPincodeDetailsByDistrictIds(List<UUID> districtIds);

  CommonLookUp fetchPincodeDetailByPincode(Integer pincode);
}
