package in.gov.kfon.dmdm.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import in.gov.kfon.dmdm.contract.CommonLookUp;
import in.gov.kfon.dmdm.model.DistributorType;
import in.gov.kfon.dmdm.repository.DistributorTypeRepository;
import jakarta.persistence.EntityNotFoundException;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

class DistributorTypeServiceImplTest {

  @Mock private DistributorTypeRepository repository;

  @InjectMocks private DistributorTypeServiceImpl service;

  @BeforeEach
  void setUp() {
    MockitoAnnotations.openMocks(this);
  }

  private DistributorType type(String code, int order) {
    DistributorType t = new DistributorType();
    t.setId(UUID.randomUUID());
    t.setCode(code);
    t.setName(code);
    t.setDisplayOrder(order);
    t.setIsActive(true);
    return t;
  }

  @Test
  void fetchAll_mapsActiveTypesInOrder() {
    when(repository.findByIsActiveTrueOrderByDisplayOrderAsc())
        .thenReturn(List.of(type("KFON", 1), type("KFON-AGNP", 2), type("KFON-NOTREGISTERED", 3)));

    List<CommonLookUp> result = service.fetchAll();

    assertEquals(
        List.of("KFON", "KFON-AGNP", "KFON-NOTREGISTERED"),
        result.stream().map(CommonLookUp::getCode).toList());
    assertEquals("KFON-AGNP", result.get(1).getName());
    assertTrue(result.get(0).getIsActive());
  }

  @Test
  void fetchById_found_returnsLookUp() {
    DistributorType agnp = type("KFON-AGNP", 2);
    when(repository.findById(agnp.getId())).thenReturn(Optional.of(agnp));

    CommonLookUp result = service.fetchById(agnp.getId());

    assertEquals(agnp.getId(), result.getId());
    assertEquals("KFON-AGNP", result.getCode());
  }

  @Test
  void fetchById_missing_throwsNotFound() {
    UUID id = UUID.randomUUID();
    when(repository.findById(id)).thenReturn(Optional.empty());

    EntityNotFoundException ex =
        assertThrows(EntityNotFoundException.class, () -> service.fetchById(id));

    assertEquals("Distributor Type not found: " + id, ex.getMessage());
  }
}
