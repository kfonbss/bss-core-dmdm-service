package in.gov.kfon.dmdm.service;

import in.gov.kfon.dmdm.Config.CacheNames;
import in.gov.kfon.dmdm.contract.CommonLookUp;
import in.gov.kfon.dmdm.contract.DfPopListResponse;
import in.gov.kfon.dmdm.model.DfPopList;
import in.gov.kfon.dmdm.model.PopMaster;
import in.gov.kfon.dmdm.model.PopMasterBackup;
import in.gov.kfon.dmdm.repository.DfPopListRepository;
import in.gov.kfon.dmdm.repository.PopMasterBackupRepository;
import in.gov.kfon.dmdm.repository.PopMasterRepository;
import in.gov.kfon.dmdm.util.TenantStateCodeResolver;
import jakarta.persistence.EntityNotFoundException;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class PopServiceImpl implements PopService {

  private final PopMasterRepository popMasterRepository;
  private final PopMasterBackupRepository popMasterBackupRepository;
  private final DfPopListRepository dfPopListRepository;
  private final ModelMapper modelMapper;

  @Override
  @Transactional(readOnly = true)
  @Cacheable(cacheNames = CacheNames.ALL_POP_MASTERS, key = "#stateCode")
  public List<CommonLookUp> fetchAllPopMasters(String stateCode) {
    stateCode = TenantStateCodeResolver.resolve(stateCode);
    return popMasterRepository.findByStateCode(stateCode).stream().map(this::toLookUp).toList();
  }

  @Override
  @Transactional(readOnly = true)
  @Cacheable(cacheNames = CacheNames.POP_MASTERS_BY_DISTRICT, key = "#districtId")
  public List<CommonLookUp> fetchPopMastersByDistrictId(UUID districtId) {
    return popMasterRepository.findActiveByDistrictId(districtId).stream()
        .map(this::toLookUp)
        .toList();
  }

  @Override
  @Transactional(readOnly = true)
  @Cacheable(cacheNames = CacheNames.POP_MASTER_BY_ID, key = "#id")
  public CommonLookUp fetchPopMasterById(UUID id) {
    PopMaster popMaster =
        popMasterRepository
            .findById(id)
            .orElseThrow(() -> new EntityNotFoundException("PopMaster not found with id: " + id));
    return toLookUp(popMaster);
  }

  /**
   * Explicit mapping: implicit ModelMapper matching is ambiguous for districtId / districtCode
   * (district + id, district + code).
   */
  private CommonLookUp toLookUp(PopMaster pm) {
    return CommonLookUp.builder()
        .id(pm.getId())
        .masterId(pm.getMasterId())
        .code(pm.getCode())
        .name(pm.getName() != null ? pm.getName() : pm.getPopname())
        .nameInLocal(pm.getNameInLocal())
        .isActive(pm.getIsActive())
        .district(pm.getDistrict())
        .districtId(pm.getDistrictId())
        .build();
  }

  @Override
  @Transactional(readOnly = true)
  @Cacheable(cacheNames = CacheNames.ALL_POP_MASTER_BACKUPS)
  public List<CommonLookUp> fetchAllPopMasterBackups() {
    return popMasterBackupRepository.findAll().stream()
        .map(pb -> modelMapper.map(pb, CommonLookUp.class))
        .toList();
  }

  @Override
  @Transactional(readOnly = true)
  @Cacheable(cacheNames = CacheNames.POP_MASTER_BACKUP_BY_ID, key = "#id")
  public CommonLookUp fetchPopMasterBackupById(UUID id) {
    PopMasterBackup popMasterBackup =
        popMasterBackupRepository
            .findById(id)
            .orElseThrow(
                () -> new EntityNotFoundException("PopMasterBackup not found with id: " + id));
    return modelMapper.map(popMasterBackup, CommonLookUp.class);
  }

  @Override
  @Transactional(readOnly = true)
  @Cacheable(cacheNames = CacheNames.ALL_DF_POP_LISTS)
  public List<DfPopListResponse> fetchAllDfPopLists() {
    return dfPopListRepository.findAll().stream()
        .map(df -> modelMapper.map(df, DfPopListResponse.class))
        .toList();
  }

  @Override
  @Transactional(readOnly = true)
  @Cacheable(cacheNames = CacheNames.DF_POP_BY_ID, key = "#id")
  public CommonLookUp fetchDfPopById(UUID id) {
    DfPopList dfPop =
        dfPopListRepository
            .findById(id)
            .orElseThrow(() -> new EntityNotFoundException("DfPopList not found with id: " + id));
    return modelMapper.map(dfPop, CommonLookUp.class);
  }

  @Override
  @Transactional(readOnly = true)
  @Cacheable(cacheNames = CacheNames.DF_POP_DETAIL_BY_ID, key = "#id")
  public DfPopListResponse fetchDfPopDetailById(UUID id) {
    DfPopList dfPop =
        dfPopListRepository
            .findById(id)
            .orElseThrow(() -> new EntityNotFoundException("DfPopList not found with id: " + id));
    return modelMapper.map(dfPop, DfPopListResponse.class);
  }
}
