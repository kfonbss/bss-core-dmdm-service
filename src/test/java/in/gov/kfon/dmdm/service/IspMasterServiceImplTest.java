package in.gov.kfon.dmdm.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import in.gov.kfon.dmdm.contract.IspMasterResponse;
import in.gov.kfon.dmdm.model.IspMaster;
import in.gov.kfon.dmdm.repository.IspMasterRepository;
import jakarta.persistence.EntityNotFoundException;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

class IspMasterServiceImplTest {

  @Mock private IspMasterRepository repository;

  @InjectMocks private IspMasterServiceImpl service;

  private IspMaster isp;
  private UUID ispId;

  @BeforeEach
  void setUp() {
    MockitoAnnotations.openMocks(this);

    ispId = UUID.randomUUID();

    isp = new IspMaster();
    isp.setId(ispId);
    isp.setCode("KFON");
    isp.setName("Kerala Fibre Optic Network Limited");
    isp.setBrandName("KFON");
    isp.setOwnershipType("STATE_GOVT");
    isp.setServiceType("FIXED");
    isp.setHeadquartersCity("Thiruvananthapuram");
    isp.setHeadquartersState("Kerala");
    isp.setWebsite("https://kfon.in");
    isp.setDisplayOrder(1);
    isp.setIsActive(true);
  }

  @Test
  void testFetchAll() {
    when(repository.findByIsActiveTrueOrderByDisplayOrderAsc()).thenReturn(List.of(isp));

    List<IspMasterResponse> result = service.fetchAll();

    assertEquals(1, result.size());
    IspMasterResponse response = result.get(0);
    assertEquals(ispId, response.getId());
    assertEquals("KFON", response.getCode());
    assertEquals("Kerala Fibre Optic Network Limited", response.getName());
    assertEquals("KFON", response.getBrandName());
    assertEquals("STATE_GOVT", response.getOwnershipType());
    assertEquals("FIXED", response.getServiceType());
    assertEquals("Thiruvananthapuram", response.getHeadquartersCity());
    assertEquals("Kerala", response.getHeadquartersState());
    assertEquals("https://kfon.in", response.getWebsite());
    assertEquals(1, response.getDisplayOrder());
    assertTrue(response.getIsActive());
    verify(repository).findByIsActiveTrueOrderByDisplayOrderAsc();
  }

  @Test
  void testFetchAllEmpty() {
    when(repository.findByIsActiveTrueOrderByDisplayOrderAsc()).thenReturn(List.of());

    assertTrue(service.fetchAll().isEmpty());
  }

  @Test
  void testFetchById() {
    when(repository.findById(ispId)).thenReturn(Optional.of(isp));

    IspMasterResponse result = service.fetchById(ispId);

    assertEquals(ispId, result.getId());
    assertEquals("KFON", result.getCode());
    verify(repository).findById(ispId);
  }

  @Test
  void testFetchByIdNotFound() {
    UUID missingId = UUID.randomUUID();
    when(repository.findById(missingId)).thenReturn(Optional.empty());

    EntityNotFoundException ex =
        assertThrows(EntityNotFoundException.class, () -> service.fetchById(missingId));
    assertEquals("ISP not found: " + missingId, ex.getMessage());
  }
}
