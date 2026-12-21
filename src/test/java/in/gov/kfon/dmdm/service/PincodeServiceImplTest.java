package in.gov.kfon.dmdm.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import in.gov.kfon.dmdm.contract.CommonLookUp;
import in.gov.kfon.dmdm.contract.PincodePostOfficesResponse;
import in.gov.kfon.dmdm.model.District;
import in.gov.kfon.dmdm.model.PincodeDetails;
import in.gov.kfon.dmdm.model.Pincodes;
import in.gov.kfon.dmdm.model.State;
import in.gov.kfon.dmdm.repository.PincodeDetailsRepository;
import in.gov.kfon.dmdm.repository.PincodesRepository;
import in.gov.kfon.dmdm.repository.StateRepository;
import jakarta.persistence.EntityNotFoundException;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.modelmapper.ModelMapper;

class PincodeServiceImplTest {

  @Mock private PincodesRepository pincodesRepository;
  @Mock private PincodeDetailsRepository pincodeDetailsRepository;
  @Mock private StateRepository stateRepository;
  @Mock private ModelMapper modelMapper;

  @InjectMocks private PincodeServiceImpl service;

  private UUID id;
  private Pincodes pincodes;
  private PincodeDetails pincodeDetails;
  private CommonLookUp commonLookUp;

  @BeforeEach
  void setUp() {
    MockitoAnnotations.openMocks(this);
    id = UUID.randomUUID();

    pincodes = new Pincodes();
    pincodes.setId(id);
    pincodes.setName("Pincode Sample");

    pincodeDetails = new PincodeDetails();
    pincodeDetails.setId(id);
    pincodeDetails.setName("Pincode Detail Sample");

    commonLookUp = new CommonLookUp();
    commonLookUp.setId(id);
    commonLookUp.setName("TestName");
  }

  @Test
  void testFetchAllPincodes() {
    when(pincodesRepository.findByStateCode("KL")).thenReturn(List.of(pincodes));
    when(modelMapper.map(pincodes, CommonLookUp.class)).thenReturn(commonLookUp);

    List<CommonLookUp> result = service.fetchAllPincodes("KL");

    assertNotNull(result);
    assertEquals(1, result.size());
    assertEquals(id, result.get(0).getId());

    verify(pincodesRepository, times(1)).findByStateCode("KL");
    verify(modelMapper, times(1)).map(pincodes, CommonLookUp.class);
  }

  @Test
  void testFetchPincodeById_Success() {
    when(pincodesRepository.findById(id)).thenReturn(Optional.of(pincodes));
    when(modelMapper.map(pincodes, CommonLookUp.class)).thenReturn(commonLookUp);

    CommonLookUp result = service.fetchPincodeById(id);

    assertNotNull(result);
    assertEquals(id, result.getId());

    verify(pincodesRepository, times(1)).findById(id);
    verify(modelMapper, times(1)).map(pincodes, CommonLookUp.class);
  }

  @Test
  void testFetchPincodeById_NotFound() {
    when(pincodesRepository.findById(id)).thenReturn(Optional.empty());

    EntityNotFoundException exception =
        assertThrows(EntityNotFoundException.class, () -> service.fetchPincodeById(id));

    assertEquals("Pincode not found with id: " + id, exception.getMessage());

    verify(pincodesRepository, times(1)).findById(id);
    verifyNoInteractions(modelMapper);
  }

  @Test
  void testFetchPincodeDetailById_Success() {
    when(pincodeDetailsRepository.findById(id)).thenReturn(Optional.of(pincodeDetails));
    when(modelMapper.map(pincodeDetails, CommonLookUp.class)).thenReturn(commonLookUp);

    CommonLookUp result = service.fetchPincodeDetailsById(id);

    assertNotNull(result);
    assertEquals(id, result.getId());

    verify(pincodeDetailsRepository, times(1)).findById(id);
    verify(modelMapper, times(1)).map(pincodeDetails, CommonLookUp.class);
  }

  @Test
  void testFetchPincodeDetailById_NotFound() {
    when(pincodeDetailsRepository.findById(id)).thenReturn(Optional.empty());

    EntityNotFoundException exception =
        assertThrows(EntityNotFoundException.class, () -> service.fetchPincodeDetailsById(id));

    assertEquals("PincodeDetails not found with id: " + id, exception.getMessage());

    verify(pincodeDetailsRepository, times(1)).findById(id);
    verifyNoInteractions(modelMapper);
  }

  @Test
  void testFetchPostOfficeByPincode_Success() {
    String pincodeValue = "682001";

    pincodes.setId(id);
    pincodes.setPincode(pincodeValue);
    pincodes.setPostOfficeName("Ernakulam Head Post Office");

    List<Pincodes> pincodesList = List.of(pincodes);

    when(pincodesRepository.findAllByPincodeAndIsActiveTrue(pincodeValue)).thenReturn(pincodesList);

    List<CommonLookUp> result = service.fetchPostOfficeByPincode(pincodeValue);

    assertNotNull(result);
    assertEquals(1, result.size());

    CommonLookUp lookup = result.get(0);
    assertEquals(pincodeValue, lookup.getCode());
    assertEquals("Ernakulam Head Post Office", lookup.getName());

    verify(pincodesRepository, times(1)).findAllByPincodeAndIsActiveTrue(pincodeValue);
  }

  @Test
  void testFetchPostOfficeByPincode_NotFound() {
    String pincodeValue = "999999";

    when(pincodesRepository.findAllByPincodeAndIsActiveTrue(pincodeValue))
        .thenReturn(Collections.emptyList());

    EntityNotFoundException exception =
        assertThrows(
            EntityNotFoundException.class, () -> service.fetchPostOfficeByPincode(pincodeValue));

    assertEquals("Post office not found for pincode: " + pincodeValue, exception.getMessage());

    verify(pincodesRepository, times(1)).findAllByPincodeAndIsActiveTrue(pincodeValue);
  }

  @Test
  void testFetchPostOfficeDetailsByPincode_Success() {

    Integer pincodeValue = 695001;

    UUID districtId = UUID.randomUUID();
    District district = new District();
    district.setDistrictId(districtId);
    district.setName("Thiruvananthapuram");

    PincodeDetails details = new PincodeDetails();
    details.setId(id);
    details.setPincode(pincodeValue);
    details.setPostOfficeName("Thiruvananthapuram GPO");
    details.setNameInLocal("തിരുവനന്തപുരം ജിപിഒ");
    details.setIsActive(true);
    details.setDistrictCode(1);
    details.setDistrict("Thiruvananthapuram");
    details.setDistrictMaster(district);

    when(pincodeDetailsRepository.findAllByPincodeAndIsActiveTrue(pincodeValue))
        .thenReturn(List.of(details));

    List<CommonLookUp> result = service.fetchPostOfficeDetailsByPincode(pincodeValue);

    assertNotNull(result);
    assertEquals(1, result.size());

    CommonLookUp lookup = result.get(0);

    assertEquals(id, lookup.getId());
    assertEquals("695001", lookup.getCode());
    assertEquals("Thiruvananthapuram GPO", lookup.getName());
    assertEquals("തിരുവനന്തപുരം ജിപിഒ", lookup.getNameInLocal());
    assertTrue(lookup.getIsActive());
    assertEquals("Thiruvananthapuram", lookup.getDistrict());
    assertEquals(districtId, lookup.getDistrictId());
    assertEquals(1, lookup.getDistrictCode());

    verify(pincodeDetailsRepository, times(1)).findAllByPincodeAndIsActiveTrue(pincodeValue);
  }

  @Test
  void testFetchPostOfficeDetailsByPincode_NotFound() {

    Integer pincodeValue = 999999;

    when(pincodeDetailsRepository.findAllByPincodeAndIsActiveTrue(pincodeValue))
        .thenReturn(Collections.emptyList());

    EntityNotFoundException exception =
        assertThrows(
            EntityNotFoundException.class,
            () -> service.fetchPostOfficeDetailsByPincode(pincodeValue));

    assertEquals("No post offices found for pincode: " + pincodeValue, exception.getMessage());

    verify(pincodeDetailsRepository, times(1)).findAllByPincodeAndIsActiveTrue(pincodeValue);
  }

  @Test
  void fetchPostOfficeDetailsByPincodeInCircle_pincodeNotInMaster_returnsNoDataFound() {
    when(pincodeDetailsRepository.findActiveByPincodeInCircle(180001, "JK"))
        .thenReturn(Collections.emptyList());
    when(pincodeDetailsRepository.existsByPincodeAndIsActiveTrue(180001)).thenReturn(false);

    EntityNotFoundException ex =
        assertThrows(
            EntityNotFoundException.class,
            () -> service.fetchPostOfficeDetailsByPincode(180001, "JK"));

    assertEquals("No data found for pincode: 180001", ex.getMessage());
    verifyNoInteractions(stateRepository);
  }

  @Test
  void fetchPostOfficeDetailsByPincodeInCircle_pincodeOfOtherState_returnsNotServiceable() {
    when(pincodeDetailsRepository.findActiveByPincodeInCircle(600001, "JK"))
        .thenReturn(Collections.emptyList());
    when(pincodeDetailsRepository.existsByPincodeAndIsActiveTrue(600001)).thenReturn(true);
    State jk = new State();
    jk.setName("Jammu & Kashmir");
    when(stateRepository.findByCodeAndIsActive("JK", true)).thenReturn(List.of(jk));

    EntityNotFoundException ex =
        assertThrows(
            EntityNotFoundException.class,
            () -> service.fetchPostOfficeDetailsByPincode(600001, "JK"));

    assertEquals(
        "Pincode 600001 is not a serviceable area for the Jammu & Kashmir circle."
            + " Please enter a pincode within the circle.",
        ex.getMessage());
  }

  @Test
  void fetchPostOfficeDetailsByPincodes_returnsPostOfficesOfAllPincodes() {
    UUID districtId = UUID.randomUUID();
    District district = new District();
    district.setDistrictId(districtId);
    district.setName("Thiruvananthapuram");

    PincodeDetails changanacherry = postOffice(686102, "Changanacherry", null);
    PincodeDetails fort = postOffice(695001, "Fort", district);
    PincodeDetails gpo = postOffice(695001, "Thiruvananthapuram GPO", district);

    when(pincodeDetailsRepository
            .findAllByPincodeInAndIsActiveTrueOrderByPincodeAscPostOfficeNameAsc(
                List.of(695001, 686102)))
        .thenReturn(List.of(changanacherry, fort, gpo));

    List<PincodePostOfficesResponse> result =
        service.fetchPostOfficeDetailsByPincodes(
            java.util.Arrays.asList(695001, 686102, 695001, null));

    assertEquals(2, result.size());

    assertEquals("686102", result.get(0).getPincode());
    assertEquals(1, result.get(0).getPostOffices().size());
    assertEquals("Changanacherry", result.get(0).getPostOffices().get(0).getName());
    assertNull(result.get(0).getPostOffices().get(0).getDistrictId());

    assertEquals("695001", result.get(1).getPincode());
    List<CommonLookUp> tvm = result.get(1).getPostOffices();
    assertEquals(
        List.of("Fort", "Thiruvananthapuram GPO"),
        tvm.stream().map(CommonLookUp::getName).toList());
    assertEquals(districtId, tvm.get(0).getDistrictId());
    assertEquals("Thiruvananthapuram", tvm.get(0).getDistrict());
  }

  private PincodeDetails postOffice(int pincode, String name, District district) {
    PincodeDetails po = new PincodeDetails();
    po.setId(UUID.randomUUID());
    po.setPincode(pincode);
    po.setPostOfficeName(name);
    po.setIsActive(true);
    po.setDistrictMaster(district);
    return po;
  }

  @Test
  void fetchPostOfficeDetailsByPincodes_noMatch_returnsEmptyList() {
    when(pincodeDetailsRepository
            .findAllByPincodeInAndIsActiveTrueOrderByPincodeAscPostOfficeNameAsc(List.of(999999)))
        .thenReturn(Collections.emptyList());

    assertTrue(service.fetchPostOfficeDetailsByPincodes(List.of(999999)).isEmpty());
  }

  @Test
  void fetchPostOfficeDetailsByPincodes_nullOrEmpty_returnsEmptyWithoutQuery() {
    assertTrue(service.fetchPostOfficeDetailsByPincodes(null).isEmpty());
    assertTrue(service.fetchPostOfficeDetailsByPincodes(List.of()).isEmpty());
    assertTrue(
        service
            .fetchPostOfficeDetailsByPincodes(java.util.Arrays.asList((Integer) null))
            .isEmpty());
    verifyNoInteractions(pincodeDetailsRepository);
  }
}
