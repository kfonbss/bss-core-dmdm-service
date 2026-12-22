package in.gov.kfon.dmdm.service;

import in.gov.kfon.dmdm.contract.KeralaAddressLookupDto;
import in.gov.kfon.dmdm.repository.KeralaAddressMasterRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class KeralaAddressServiceImpl implements KeralaAddressService {

  private final KeralaAddressMasterRepository repository;

  @Override
  public List<KeralaAddressLookupDto> fetchDistricts() {
    return repository.findDistinctDistricts().stream()
        .map(row -> KeralaAddressLookupDto.builder()
            .code(str(row[0]))
            .name(str(row[1]))
            .build())
        .toList();
  }

  @Override
  public List<KeralaAddressLookupDto> fetchLocalBodyTypes() {
    return repository.findDistinctLocalBodyTypes().stream()
        .map(row -> KeralaAddressLookupDto.builder()
            .code(str(row[0]))
            .name(str(row[1]))
            .build())
        .toList();
  }

  @Override
  public List<KeralaAddressLookupDto> fetchLocalBodies(
      String districtCode, String localBodyTypeCode) {
    List<Object[]> rows =
        (localBodyTypeCode == null || localBodyTypeCode.isBlank())
            ? repository.findLocalBodiesByDistrict(districtCode)
            : repository.findLocalBodiesByDistrictAndType(districtCode, localBodyTypeCode);
    return rows.stream()
        .map(row -> KeralaAddressLookupDto.builder()
            .code(str(row[0]))
            .name(str(row[1]))
            .subCode(str(row[2]))
            .build())
        .toList();
  }

  @Override
  public List<KeralaAddressLookupDto> fetchTaluks(String districtCode) {
    return repository.findTaluksByDistrict(districtCode).stream()
        .map(row -> KeralaAddressLookupDto.builder()
            .code(str(row[0]))
            .name(str(row[1]))
            .build())
        .toList();
  }

  @Override
  public List<KeralaAddressLookupDto> fetchVillages(String districtCode, String talukCode) {
    List<Object[]> rows =
        (talukCode == null || talukCode.isBlank())
            ? repository.findVillagesByDistrict(districtCode)
            : repository.findVillagesByDistrictAndTaluk(districtCode, talukCode);
    return rows.stream()
        .map(row -> KeralaAddressLookupDto.builder()
            .code(str(row[0]))
            .name(str(row[1]))
            .build())
        .toList();
  }

  @Override
  public List<KeralaAddressLookupDto> fetchWards(String localBodyCode) {
    return repository.findWardsByLocalBody(localBodyCode).stream()
        .map(row -> KeralaAddressLookupDto.builder()
            .code(str(row[0]))
            .subCode(str(row[1]))
            .name(str(row[2]))
            .build())
        .toList();
  }

  @Override
  public List<KeralaAddressLookupDto> fetchPostOffices(String districtCode) {
    return repository.findPostOfficesByDistrict(districtCode).stream()
        .map(row -> KeralaAddressLookupDto.builder()
            .code(str(row[0]))
            .name(str(row[1]))
            .pinCode(str(row[2]))
            .build())
        .toList();
  }

  @Override
  public List<String> fetchPinCodes(String districtCode) {
    return repository.findPinCodesByDistrict(districtCode);
  }

  @Override
  public List<KeralaAddressLookupDto> fetchPostOfficesByPinCode(String pinCode) {
    return repository.findPostOfficesByPinCode(pinCode).stream()
        .map(row -> KeralaAddressLookupDto.builder()
            .subCode(str(row[0]) + " - " + str(row[1]))
            .code(str(row[2]))
            .name(str(row[3]))
            .pinCode(str(row[4]))
            .build())
        .toList();
  }

  private String str(Object o) {
    return o == null ? null : o.toString();
  }
}
