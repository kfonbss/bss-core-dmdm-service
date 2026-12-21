package in.gov.kfon.dmdm.service;

import in.gov.kfon.dmdm.Config.CacheNames;
import in.gov.kfon.dmdm.contract.CommonLookUp;
import in.gov.kfon.dmdm.contract.PinCodeDistrictResponse;
import in.gov.kfon.dmdm.contract.PincodePostOfficesResponse;
import in.gov.kfon.dmdm.model.PincodeDetails;
import in.gov.kfon.dmdm.model.Pincodes;
import in.gov.kfon.dmdm.model.State;
import in.gov.kfon.dmdm.repository.PincodeDetailsRepository;
import in.gov.kfon.dmdm.repository.PincodesRepository;
import in.gov.kfon.dmdm.repository.StateRepository;
import in.gov.kfon.dmdm.util.TenantStateCodeResolver;
import jakarta.persistence.EntityNotFoundException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class PincodeServiceImpl implements PincodeService {

  private final PincodesRepository pincodesRepository;
  private final PincodeDetailsRepository pincodeDetailsRepository;
  private final StateRepository stateRepository;
  private final ModelMapper modelMapper;

  @Override
  @Transactional(readOnly = true)
  @Cacheable(cacheNames = CacheNames.ALL_PINCODES, key = "#stateCode")
  public List<CommonLookUp> fetchAllPincodes(String stateCode) {
    stateCode = TenantStateCodeResolver.resolve(stateCode);
    return pincodesRepository.findByStateCode(stateCode).stream()
        .map(
            pincodes -> {
              CommonLookUp response = modelMapper.map(pincodes, CommonLookUp.class);
              response.setCode(pincodes.getPincode());
              return response;
            })
        .toList();
  }

  @Override
  @Transactional(readOnly = true)
  @Cacheable(cacheNames = CacheNames.PINCODE_BY_ID, key = "#id")
  public CommonLookUp fetchPincodeById(UUID id) {
    Pincodes p =
        pincodesRepository
            .findById(id)
            .orElseThrow(() -> new EntityNotFoundException("Pincode not found with id: " + id));
    return modelMapper.map(p, CommonLookUp.class);
  }

  @Override
  @Transactional(readOnly = true)
  @Cacheable(cacheNames = CacheNames.ALL_PINCODE_DETAILS, key = "#stateCode")
  public List<CommonLookUp> fetchAllPincodeDetails(String stateCode) {
    stateCode = TenantStateCodeResolver.resolve(stateCode);
    return pincodeDetailsRepository.findByDistrictMasterStateCode(stateCode).stream()
        .filter(pd -> pd.getPincode() != null)
        .filter(distinctByKey(PincodeDetails::getPincode))
        .map(this::mapToCommonLookUp)
        .toList();
  }

  private <T> Predicate<T> distinctByKey(Function<? super T, Object> keyExtractor) {
    Set<Object> seen = ConcurrentHashMap.newKeySet();
    return t -> seen.add(keyExtractor.apply(t));
  }

  private CommonLookUp mapToCommonLookUp(PincodeDetails pd) {
    return CommonLookUp.builder()
        .id(pd.getId())
        .code(pd.getCode())
        .pincode(pd.getPincode())
        .name(pd.getPostOfficeName())
        .nameInLocal(pd.getNameInLocal())
        .isActive(pd.getIsActive())
        .district(pd.getDistrict())
        .districtCode(pd.getDistrictCode())
        .districtId(pd.getDistrictMaster() != null ? pd.getDistrictMaster().getDistrictId() : null)
        .build();
  }

  @Override
  @Transactional(readOnly = true)
  @Cacheable(cacheNames = CacheNames.PINCODE_DETAILS_BY_ID, key = "#id")
  public CommonLookUp fetchPincodeDetailsById(UUID id) {
    PincodeDetails pd =
        pincodeDetailsRepository
            .findById(id)
            .orElseThrow(
                () -> new EntityNotFoundException("PincodeDetails not found with id: " + id));
    return modelMapper.map(pd, CommonLookUp.class);
  }

  @Override
  @Transactional(readOnly = true)
  @Cacheable(cacheNames = CacheNames.POST_OFFICE_BY_PINCODE, key = "#pincode")
  public List<CommonLookUp> fetchPostOfficeByPincode(String pincode) {
    List<Pincodes> entities = pincodesRepository.findAllByPincodeAndIsActiveTrue(pincode);

    if (entities.isEmpty()) {
      throw new EntityNotFoundException("Post office not found for pincode: " + pincode);
    }

    return entities.stream()
        .map(
            entity -> {
              CommonLookUp lookup = new CommonLookUp();
              lookup.setId(entity.getId());
              lookup.setCode(entity.getPincode());
              lookup.setName(entity.getPostOfficeName());
              lookup.setNameInLocal(entity.getNameInLocal());
              lookup.setIsActive(entity.getIsActive());
              lookup.setDistrict(entity.getDistrict());
              return lookup;
            })
        .toList();
  }

  @Override
  @Transactional(readOnly = true)
  @Cacheable(cacheNames = CacheNames.POST_OFFICE_DETAILS_BY_PINCODE, key = "#pincode")
  public List<CommonLookUp> fetchPostOfficeDetailsByPincode(Integer pincode) {

    List<PincodeDetails> entities =
        pincodeDetailsRepository.findAllByPincodeAndIsActiveTrue(pincode);

    if (entities.isEmpty()) {
      throw new EntityNotFoundException("No post offices found for pincode: " + pincode);
    }

    return toPostOfficeDetails(entities);
  }

  @Override
  @Transactional(readOnly = true)
  @Cacheable(
      cacheNames = CacheNames.POST_OFFICE_DETAILS_BY_PINCODE,
      key = "#pincode + ':' + #stateCode")
  public List<CommonLookUp> fetchPostOfficeDetailsByPincode(Integer pincode, String stateCode) {
    stateCode = TenantStateCodeResolver.resolve(stateCode);
    List<PincodeDetails> entities =
        pincodeDetailsRepository.findActiveByPincodeInCircle(pincode, stateCode);

    if (entities.isEmpty()) {
      // Not in the master at all -> no data; present but in another state -> outside the circle.
      if (!pincodeDetailsRepository.existsByPincodeAndIsActiveTrue(pincode)) {
        throw new EntityNotFoundException("No data found for pincode: " + pincode);
      }
      throw new EntityNotFoundException(
          "Pincode "
              + pincode
              + " is not a serviceable area for the "
              + circleName(stateCode)
              + " circle. Please enter a pincode within the circle.");
    }

    return toPostOfficeDetails(entities);
  }

  @Override
  @Transactional(readOnly = true)
  public List<PincodePostOfficesResponse> fetchPostOfficeDetailsByPincodes(List<Integer> pincodes) {
    List<Integer> distinct =
        pincodes == null
            ? List.of()
            : pincodes.stream().filter(Objects::nonNull).distinct().toList();
    if (distinct.isEmpty()) {
      return List.of();
    }
    // Rows come sorted by pincode then post office name; LinkedHashMap keeps that order.
    Map<String, List<CommonLookUp>> byPincode =
        toPostOfficeDetails(
                pincodeDetailsRepository
                    .findAllByPincodeInAndIsActiveTrueOrderByPincodeAscPostOfficeNameAsc(distinct))
            .stream()
            .collect(
                Collectors.groupingBy(
                    CommonLookUp::getCode, LinkedHashMap::new, Collectors.toList()));
    return byPincode.entrySet().stream()
        .map(
            e ->
                PincodePostOfficesResponse.builder()
                    .pincode(e.getKey())
                    .postOffices(e.getValue())
                    .build())
        .toList();
  }

  private String circleName(String stateCode) {
    return stateRepository.findByCodeAndIsActive(stateCode, true).stream()
        .map(State::getName)
        .filter(name -> name != null && !name.isBlank())
        .findFirst()
        .orElse(stateCode);
  }

  private List<CommonLookUp> toPostOfficeDetails(List<PincodeDetails> entities) {
    return entities.stream()
        .map(
            entity -> {
              CommonLookUp lookup = new CommonLookUp();
              lookup.setId(entity.getId());
              lookup.setCode(String.valueOf(entity.getPincode()));
              lookup.setName(entity.getPostOfficeName());
              lookup.setNameInLocal(entity.getNameInLocal());
              lookup.setIsActive(entity.getIsActive());
              if (entity.getDistrictMaster() != null) {
                lookup.setDistrict(entity.getDistrictMaster().getName());
                lookup.setDistrictId(entity.getDistrictMaster().getDistrictId());
              }
              lookup.setDistrictCode(entity.getDistrictCode());
              return lookup;
            })
        .toList();
  }

  @Cacheable(cacheNames = CacheNames.DISTRICT_DETAILS_BY_PINCODE, key = "#pinCode")
  public PinCodeDistrictResponse getDistrictDetails(Integer pinCode) {
    PincodeDetails pincodeDetails =
        pincodeDetailsRepository.findAllByPincodeAndIsActiveTrue(pinCode).stream()
            .findFirst()
            .orElseThrow(() -> new EntityNotFoundException("Pincode not found: " + pinCode));

    return PinCodeDistrictResponse.builder()
        .pinCode(pinCode)
        .district(pincodeDetails.getDistrict())
        .districtId(
            pincodeDetails.getDistrictMaster() != null
                ? pincodeDetails.getDistrictMaster().getDistrictId()
                : null)
        .build();
  }

  @Override
  @Transactional(readOnly = true)
  @Cacheable(
      cacheNames = CacheNames.PINCODE_DETAILS_BY_DISTRICT,
      key = "T(in.gov.kfon.dmdm.Config.CacheKeyUtil).sortedUuids(#districtIds)")
  public List<CommonLookUp> fetchPincodeDetailsByDistrictIds(List<UUID> districtIds) {
    List<PincodeDetails> entities =
        pincodeDetailsRepository.findAllByDistrictMasterDistrictIdIn(districtIds);

    if (entities.isEmpty()) {
      throw new EntityNotFoundException("No pincode details found for the given district IDs");
    }

    return entities.stream().map(this::mapToCommonLookUp).toList();
  }

  @Override
  @Transactional(readOnly = true)
  @Cacheable(cacheNames = CacheNames.PINCODE_DETAIL_BY_PINCODE, key = "#pincode")
  public CommonLookUp fetchPincodeDetailByPincode(Integer pincode) {
    PincodeDetails pd =
        pincodeDetailsRepository.findAllByPincodeAndIsActiveTrue(pincode).stream()
            .findFirst()
            .orElseThrow(
                () ->
                    new EntityNotFoundException(
                        "Pincode details not found for pincode: " + pincode));
    return mapToCommonLookUp(pd);
  }
}
