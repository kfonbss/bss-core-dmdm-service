package in.gov.kfon.dmdm.service;

import in.gov.kfon.dmdm.contract.KeralaAddressLookupDto;
import in.gov.kfon.dmdm.repository.KeralaAddressMasterRepository;
import java.util.List;
import java.util.UUID;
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
        .map(
            row -> {
              KeralaAddressLookupDto dto = toLookup(row, (UUID) row[2]);
              dto.setStateCode(str(row[3]));
              return dto;
            })
        .toList();
  }

  @Override
  public List<KeralaAddressLookupDto> fetchLocalBodyTypes() {
    return repository.findDistinctLocalBodyTypes().stream()
        .map(row -> toLookup(row, null))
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
            .id((UUID) row[5])
            .districtId((UUID) row[6])
            .build())
        .toList();
  }

  @Override
  public List<KeralaAddressLookupDto> fetchLocalBodyTypesByDistrictId(UUID districtId) {
    return repository.findLocalBodyTypesByDistrictId(districtId).stream()
        .map(row -> toLookup(row, districtId))
        .toList();
  }

  @Override
  public List<KeralaAddressLookupDto> fetchLocalBodiesByDistrictId(
      UUID districtId, UUID localBodyTypeId) {
    List<Object[]> rows =
        localBodyTypeId == null
            ? repository.findLocalBodiesByDistrictId(districtId)
            : repository.findLocalBodiesByDistrictIdAndTypeId(districtId, localBodyTypeId);
    return rows.stream()
        .map(
            row -> {
              KeralaAddressLookupDto dto = toLookup(row, districtId);
              dto.setSubCode(str(row[3]));
              return dto;
            })
        .toList();
  }

  @Override
  public List<KeralaAddressLookupDto> fetchTaluksByDistrictId(UUID districtId) {
    return repository.findTaluksByDistrictId(districtId).stream()
        .map(row -> toLookup(row, districtId))
        .toList();
  }

  @Override
  public List<KeralaAddressLookupDto> fetchVillagesByDistrictId(UUID districtId, UUID talukId) {
    List<Object[]> rows =
        talukId == null
            ? repository.findVillagesByDistrictId(districtId)
            : repository.findVillagesByDistrictIdAndTalukId(districtId, talukId);
    return rows.stream().map(row -> toLookup(row, districtId)).toList();
  }

  @Override
  public List<KeralaAddressLookupDto> fetchWardsByLocalBodyId(UUID localBodyId) {
    return repository.findWardsByLocalBodyId(localBodyId).stream()
        .map(
            row ->
                KeralaAddressLookupDto.builder()
                    .code(str(row[0]))
                    .subCode(str(row[1]))
                    .name(str(row[2]))
                    .districtId((UUID) row[3])
                    .id((UUID) row[4])
                    .build())
        .toList();
  }

  @Override
  public List<KeralaAddressLookupDto> fetchPostOfficesByDistrictId(UUID districtId) {
    return repository.findPostOfficesByDistrictId(districtId).stream()
        .map(
            row -> {
              KeralaAddressLookupDto dto = toLookup(row, districtId);
              dto.setPinCode(str(row[3]));
              return dto;
            })
        .toList();
  }

  @Override
  public List<String> fetchPinCodesByDistrictId(UUID districtId) {
    return repository.findPinCodesByDistrictId(districtId);
  }

  /** Maps a (code, name, master id, ...) row. */
  private KeralaAddressLookupDto toLookup(Object[] row, UUID districtId) {
    return KeralaAddressLookupDto.builder()
        .code(str(row[0]))
        .name(str(row[1]))
        .id((UUID) row[2])
        .districtId(districtId)
        .build();
  }

  private String str(Object o) {
    return o == null ? null : o.toString();
  }
}
