package in.gov.kfon.dmdm.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import in.gov.kfon.dmdm.contract.CommonLookUp;
import in.gov.kfon.dmdm.contract.DfPopListResponse;
import in.gov.kfon.dmdm.model.DfPopList;
import in.gov.kfon.dmdm.model.PopMaster;
import in.gov.kfon.dmdm.model.PopMasterBackup;
import in.gov.kfon.dmdm.repository.DfPopListRepository;
import in.gov.kfon.dmdm.repository.PopMasterBackupRepository;
import in.gov.kfon.dmdm.repository.PopMasterRepository;
import jakarta.persistence.EntityNotFoundException;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.modelmapper.ModelMapper;

class PopServiceImplTest {

  @Mock private PopMasterRepository popMasterRepository;
  @Mock private PopMasterBackupRepository popMasterBackupRepository;
  @Mock private DfPopListRepository dfPopListRepository;
  @Mock private ModelMapper modelMapper;

  @InjectMocks private PopServiceImpl service;

  private UUID id;
  private UUID districtId;
  private PopMaster popMaster;
  private PopMasterBackup popBackup;
  private CommonLookUp commonLookUp;

  private UUID dfPopListId;
  private DfPopList dfPopList;
  private CommonLookUp dfPopLookup;

  @BeforeEach
  void setUp() {
    MockitoAnnotations.openMocks(this);
    id = UUID.randomUUID();

    popMaster = new PopMaster();
    popMaster.setId(id);
    popMaster.setName("POP Master Sample");
    districtId = UUID.randomUUID();
    popMaster.setMasterId(7);
    popMaster.setPopname("Kollam POP");
    popMaster.setCode("POP07");
    popMaster.setNameInLocal("കൊല്ലം POP");
    popMaster.setIsActive(true);
    popMaster.setDistrict("Kollam");
    popMaster.setDistrictId(districtId);

    popBackup = new PopMasterBackup();
    popBackup.setId(id);
    popBackup.setName("POP Backup Sample");

    commonLookUp = new CommonLookUp();
    commonLookUp.setId(id);
    commonLookUp.setName("TestName");

    dfPopListId = UUID.randomUUID();
    dfPopList = new DfPopList();
    dfPopList.setId(dfPopListId);
    dfPopList.setName("Thiruvananthapuram POP");
    dfPopList.setNameInLocal("തിരുവനന്തപുരം POP");
    dfPopList.setCode("POP01");
    dfPopList.setIsActive(true);

    dfPopLookup = new CommonLookUp();
    dfPopLookup.setId(dfPopListId);
    dfPopLookup.setName("Thiruvananthapuram POP");
    dfPopLookup.setNameInLocal("തിരുവനന്തപുരം POP");
    dfPopLookup.setCode("POP01");
    dfPopLookup.setIsActive(true);
  }

  private void assertPopLookUp(CommonLookUp lookUp) {
    assertEquals(id, lookUp.getId());
    assertEquals(7, lookUp.getMasterId());
    assertEquals("POP07", lookUp.getCode());
    assertEquals("POP Master Sample", lookUp.getName());
    assertEquals("കൊല്ലം POP", lookUp.getNameInLocal());
    assertTrue(lookUp.getIsActive());
    assertEquals("Kollam", lookUp.getDistrict());
    assertEquals(districtId, lookUp.getDistrictId());
  }

  @Test
  void testFetchAllPopMaster() {
    when(popMasterRepository.findByStateCode("KL")).thenReturn(List.of(popMaster));

    List<CommonLookUp> result = service.fetchAllPopMasters("KL");

    assertNotNull(result);
    assertEquals(1, result.size());
    assertPopLookUp(result.get(0));

    verify(popMasterRepository, times(1)).findByStateCode("KL");
    verifyNoInteractions(modelMapper);
  }

  @Test
  void testFetchPopMasterById_Success() {
    when(popMasterRepository.findById(id)).thenReturn(Optional.of(popMaster));

    CommonLookUp result = service.fetchPopMasterById(id);

    assertNotNull(result);
    assertPopLookUp(result);

    verify(popMasterRepository, times(1)).findById(id);
    verifyNoInteractions(modelMapper);
  }

  @Test
  void testFetchPopMasterById_NameEmptyFallsBackToPopname() {
    popMaster.setName(null);
    when(popMasterRepository.findById(id)).thenReturn(Optional.of(popMaster));

    CommonLookUp result = service.fetchPopMasterById(id);

    assertEquals("Kollam POP", result.getName());
  }

  @Test
  void testFetchPopMastersByDistrictId() {
    when(popMasterRepository.findActiveByDistrictId(districtId)).thenReturn(List.of(popMaster));

    List<CommonLookUp> result = service.fetchPopMastersByDistrictId(districtId);

    assertEquals(1, result.size());
    assertPopLookUp(result.get(0));

    verify(popMasterRepository, times(1)).findActiveByDistrictId(districtId);
    verifyNoInteractions(modelMapper);
  }

  @Test
  void testFetchPopMastersByDistrictId_NoPops() {
    UUID otherDistrict = UUID.randomUUID();
    when(popMasterRepository.findActiveByDistrictId(otherDistrict)).thenReturn(List.of());

    List<CommonLookUp> result = service.fetchPopMastersByDistrictId(otherDistrict);

    assertTrue(result.isEmpty());
    verify(popMasterRepository, times(1)).findActiveByDistrictId(otherDistrict);
  }

  @Test
  void testFetchPopMasterById_NotFound() {
    when(popMasterRepository.findById(id)).thenReturn(Optional.empty());

    EntityNotFoundException exception =
        assertThrows(EntityNotFoundException.class, () -> service.fetchPopMasterById(id));

    assertEquals("PopMaster not found with id: " + id, exception.getMessage());

    verify(popMasterRepository, times(1)).findById(id);
    verifyNoInteractions(modelMapper);
  }

  @Test
  void testFetchAllPopBackup() {
    when(popMasterBackupRepository.findAll()).thenReturn(List.of(popBackup));
    when(modelMapper.map(popBackup, CommonLookUp.class)).thenReturn(commonLookUp);

    List<CommonLookUp> result = service.fetchAllPopMasterBackups();

    assertNotNull(result);
    assertEquals(1, result.size());
    assertEquals(id, result.get(0).getId());

    verify(popMasterBackupRepository, times(1)).findAll();
    verify(modelMapper, times(1)).map(popBackup, CommonLookUp.class);
  }

  @Test
  void testFetchPopBackupById_Success() {
    when(popMasterBackupRepository.findById(id)).thenReturn(Optional.of(popBackup));
    when(modelMapper.map(popBackup, CommonLookUp.class)).thenReturn(commonLookUp);

    CommonLookUp result = service.fetchPopMasterBackupById(id);

    assertNotNull(result);
    assertEquals(id, result.getId());

    verify(popMasterBackupRepository, times(1)).findById(id);
    verify(modelMapper, times(1)).map(popBackup, CommonLookUp.class);
  }

  @Test
  void testFetchPopBackupById_NotFound() {
    when(popMasterBackupRepository.findById(id)).thenReturn(Optional.empty());

    EntityNotFoundException exception =
        assertThrows(EntityNotFoundException.class, () -> service.fetchPopMasterBackupById(id));

    assertEquals("PopMasterBackup not found with id: " + id, exception.getMessage());

    verify(popMasterBackupRepository, times(1)).findById(id);
    verifyNoInteractions(modelMapper);
  }

  @Test
  void testFetchAllDfPopList() {
    when(dfPopListRepository.findAll()).thenReturn(List.of(dfPopList));
    DfPopListResponse dfPopResponse =
        DfPopListResponse.builder().id(dfPopListId).name("Thiruvananthapuram POP").build();
    when(modelMapper.map(dfPopList, DfPopListResponse.class)).thenReturn(dfPopResponse);

    List<DfPopListResponse> result = service.fetchAllDfPopLists();

    assertNotNull(result);
    assertEquals(1, result.size());
    assertEquals(dfPopListId, result.get(0).getId());

    verify(dfPopListRepository, times(1)).findAll();
    verify(modelMapper, times(1)).map(dfPopList, DfPopListResponse.class);
  }

  @Test
  void testFetchDfPopListById_Success() {
    when(dfPopListRepository.findById(dfPopListId)).thenReturn(Optional.of(dfPopList));
    when(modelMapper.map(dfPopList, CommonLookUp.class)).thenReturn(dfPopLookup);

    CommonLookUp result = service.fetchDfPopById(dfPopListId);

    assertNotNull(result);
    assertEquals(dfPopListId, result.getId());

    verify(dfPopListRepository, times(1)).findById(dfPopListId);
    verify(modelMapper, times(1)).map(dfPopList, CommonLookUp.class);
  }

  @Test
  void testFetchDfPopListById_NotFound() {
    when(dfPopListRepository.findById(dfPopListId)).thenReturn(Optional.empty());

    EntityNotFoundException exception =
        assertThrows(EntityNotFoundException.class, () -> service.fetchDfPopById(dfPopListId));

    assertEquals("DfPopList not found with id: " + dfPopListId, exception.getMessage());

    verify(dfPopListRepository, times(1)).findById(dfPopListId);
    verifyNoInteractions(modelMapper);
  }
}
