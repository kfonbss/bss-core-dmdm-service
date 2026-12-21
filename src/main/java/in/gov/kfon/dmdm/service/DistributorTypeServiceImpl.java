package in.gov.kfon.dmdm.service;

import in.gov.kfon.dmdm.contract.CommonLookUp;
import in.gov.kfon.dmdm.model.DistributorType;
import in.gov.kfon.dmdm.repository.DistributorTypeRepository;
import jakarta.persistence.EntityNotFoundException;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class DistributorTypeServiceImpl implements DistributorTypeService {

  private final DistributorTypeRepository distributorTypeRepository;

  @Override
  public List<CommonLookUp> fetchAll() {
    return distributorTypeRepository.findByIsActiveTrueOrderByDisplayOrderAsc().stream()
        .map(this::toLookUp)
        .toList();
  }

  @Override
  public CommonLookUp fetchById(UUID id) {
    return distributorTypeRepository
        .findById(id)
        .map(this::toLookUp)
        .orElseThrow(() -> new EntityNotFoundException("Distributor Type not found: " + id));
  }

  private CommonLookUp toLookUp(DistributorType entity) {
    return CommonLookUp.builder()
        .id(entity.getId())
        .code(entity.getCode())
        .name(entity.getName())
        .isActive(entity.getIsActive())
        .build();
  }
}
