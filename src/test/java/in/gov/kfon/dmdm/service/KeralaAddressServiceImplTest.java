package in.gov.kfon.dmdm.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.when;

import in.gov.kfon.dmdm.contract.KeralaAddressLookupDto;
import in.gov.kfon.dmdm.repository.KeralaAddressMasterRepository;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class KeralaAddressServiceImplTest {

  private static final UUID DISTRICT_ID = UUID.randomUUID();
  private static final UUID CHILD_ID = UUID.randomUUID();
  private static final UUID ID = UUID.randomUUID();

  @Mock private KeralaAddressMasterRepository repository;
  @InjectMocks private KeralaAddressServiceImpl service;

  private static List<Object[]> rows(Object... row) {
    return List.<Object[]>of(row);
  }

  @Test
  void districtsCarryMasterId() {
    when(repository.findDistinctDistricts()).thenReturn(rows("554", "Alappuzha", ID, "32"));

    KeralaAddressLookupDto dto = service.fetchDistricts().get(0);

    assertEquals(ID, dto.getId());
    assertEquals(ID, dto.getDistrictId());
    assertEquals("32", dto.getStateCode());
    assertEquals("554", dto.getCode());
    assertEquals("Alappuzha", dto.getName());
  }

  @Test
  void unmatchedEntryHasNullId() {
    when(repository.findTaluksByDistrictId(DISTRICT_ID)).thenReturn(rows("5947", "Punalur", null));

    KeralaAddressLookupDto dto = service.fetchTaluksByDistrictId(DISTRICT_ID).get(0);

    assertNull(dto.getId());
    assertEquals(DISTRICT_ID, dto.getDistrictId());
    assertEquals("5947", dto.getCode());
  }

  @Test
  void localBodiesUseTypeFilterOnlyWhenGiven() {
    when(repository.findLocalBodiesByDistrictId(DISTRICT_ID))
        .thenReturn(rows("G04070", "Aarattupuzha", ID, "221015"));
    when(repository.findLocalBodiesByDistrictIdAndTypeId(DISTRICT_ID, CHILD_ID))
        .thenReturn(rows("B04035", "Ambalappuzha", ID, "6260"));

    assertEquals(
        "221015", service.fetchLocalBodiesByDistrictId(DISTRICT_ID, null).get(0).getSubCode());
    assertEquals(
        "6260", service.fetchLocalBodiesByDistrictId(DISTRICT_ID, CHILD_ID).get(0).getSubCode());
  }

  @Test
  void villagesUseTalukFilterOnlyWhenGiven() {
    when(repository.findVillagesByDistrictId(DISTRICT_ID)).thenReturn(rows("1", "All", ID));
    when(repository.findVillagesByDistrictIdAndTalukId(DISTRICT_ID, CHILD_ID))
        .thenReturn(rows("2", "Filtered", ID));

    assertEquals("All", service.fetchVillagesByDistrictId(DISTRICT_ID, null).get(0).getName());
    assertEquals(
        "Filtered", service.fetchVillagesByDistrictId(DISTRICT_ID, CHILD_ID).get(0).getName());
  }

  @Test
  void postOfficesCarryIdAndPinCode() {
    when(repository.findPostOfficesByDistrictId(DISTRICT_ID))
        .thenReturn(rows("PO-1", "Kidangara BO", ID, "686102"));

    KeralaAddressLookupDto dto = service.fetchPostOfficesByDistrictId(DISTRICT_ID).get(0);

    assertEquals(ID, dto.getId());
    assertEquals("686102", dto.getPinCode());
  }

  @Test
  void pinLookupCarriesPostOfficeAndDistrictIds() {
    when(repository.findPostOfficesByPinCode("686102"))
        .thenReturn(
            rows("554", "Alappuzha", "PO-1", "Kidangara BO", "686102", ID, DISTRICT_ID));

    KeralaAddressLookupDto dto = service.fetchPostOfficesByPinCode("686102").get(0);

    assertEquals(ID, dto.getId());
    assertEquals(DISTRICT_ID, dto.getDistrictId());
    assertEquals("554 - Alappuzha", dto.getSubCode());
  }

  @Test
  void wardsCarryDistrictId() {
    when(repository.findWardsByLocalBodyId(CHILD_ID))
        .thenReturn(rows("B04035001", "1", "VADACKAL", DISTRICT_ID, ID));

    KeralaAddressLookupDto dto = service.fetchWardsByLocalBodyId(CHILD_ID).get(0);

    assertEquals(ID, dto.getId());
    assertEquals(DISTRICT_ID, dto.getDistrictId());
    assertEquals("1", dto.getSubCode());
    assertEquals("VADACKAL", dto.getName());
  }
}
