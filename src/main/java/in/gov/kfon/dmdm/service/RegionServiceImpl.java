package in.gov.kfon.dmdm.service;

import in.gov.kfon.dmdm.Config.CacheNames;
import in.gov.kfon.dmdm.contract.CommonLookUp;
import in.gov.kfon.dmdm.model.Region;
import in.gov.kfon.dmdm.repository.RegionRepository;
import jakarta.persistence.EntityNotFoundException;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class RegionServiceImpl implements RegionService {

  private final RegionRepository repository;

  /**
   * State-capital coordinates keyed by region state code: LD = Kavaratti (Lakshadweep), KL =
   * Thiruvananthapuram (Kerala, the KFON tenant). KFON maps to KL. Add more states here as needed.
   */
  private static final Map<String, double[]> CAPITAL_COORDINATES =
      Map.of(
          "LD", new double[] {10.5669, 72.6420},
          "KL", new double[] {8.5241, 76.9366},
          "KFON", new double[] {8.5241, 76.9366});

  @Override
  @Transactional(readOnly = true)
  @Cacheable(cacheNames = CacheNames.ALL_REGIONS, unless = "#result == null || #result.isEmpty()")
  public List<CommonLookUp> fetchAll() {
    // Circles A-Z by name; sorted in Java too so DB collation / case cannot reorder them.
    return repository.findByStatusOrderByNameAsc(0).stream()
        .sorted(
            Comparator.comparing(
                Region::getName, Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER)))
        .map(this::toLookUp)
        .toList();
  }

  @Override
  @Transactional(readOnly = true)
  @Cacheable(cacheNames = CacheNames.REGION_BY_STATE_CODE, key = "#stateCode.trim().toUpperCase()")
  public CommonLookUp fetchByStateCode(String stateCode) {
    return repository.findByStateCodeIgnoreCase(stateCode.trim()).stream()
        .findFirst()
        .map(this::toLookUp)
        .orElseThrow(
            () -> new EntityNotFoundException("Region not found for state code: " + stateCode));
  }

  private CommonLookUp toLookUp(Region region) {
    double[] capital =
        region.getStateCode() == null
            ? null
            : CAPITAL_COORDINATES.get(region.getStateCode().trim().toUpperCase());
    return CommonLookUp.builder()
        .id(region.getId())
        .masterId(region.getRegionId())
        .code(region.getStateCode())
        .stCode(region.getStCode())
        .name(region.getName())
        .nameInLocal(region.getRegion())
        .isActive(true)
        .latitude(capital == null ? null : capital[0])
        .longitude(capital == null ? null : capital[1])
        .build();
  }
}
