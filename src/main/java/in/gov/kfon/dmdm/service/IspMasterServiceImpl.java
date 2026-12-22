package in.gov.kfon.dmdm.service;

import in.gov.kfon.dmdm.contract.IspMasterResponse;
import in.gov.kfon.dmdm.model.IspMaster;
import in.gov.kfon.dmdm.repository.IspMasterRepository;
import jakarta.persistence.EntityNotFoundException;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class IspMasterServiceImpl implements IspMasterService {

  private final IspMasterRepository ispMasterRepository;

  @Override
  public List<IspMasterResponse> fetchAll() {
    return ispMasterRepository.findByIsActiveTrueOrderByDisplayOrderAsc().stream()
        .map(this::toResponse)
        .toList();
  }

  @Override
  public IspMasterResponse fetchById(UUID id) {
    return ispMasterRepository
        .findById(id)
        .map(this::toResponse)
        .orElseThrow(() -> new EntityNotFoundException("ISP not found: " + id));
  }

  private IspMasterResponse toResponse(IspMaster entity) {
    return IspMasterResponse.builder()
        .id(entity.getId())
        .code(entity.getCode())
        .name(entity.getName())
        .brandName(entity.getBrandName())
        .ownershipType(entity.getOwnershipType())
        .serviceType(entity.getServiceType())
        .headquartersCity(entity.getHeadquartersCity())
        .headquartersState(entity.getHeadquartersState())
        .website(entity.getWebsite())
        .displayOrder(entity.getDisplayOrder())
        .isActive(entity.getIsActive())
        .build();
  }
}
