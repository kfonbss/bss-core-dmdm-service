package in.gov.kfon.dmdm.controller;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import in.gov.kfon.dmdm.contract.KeralaAddressLookupDto;
import in.gov.kfon.dmdm.service.KeralaAddressService;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

@ExtendWith(SpringExtension.class)
@ContextConfiguration(classes = {KeralaAddressController.class})
class KeralaAddressControllerTest {

  private MockMvc mockMvc;

  @MockBean private KeralaAddressService service;

  @Autowired private KeralaAddressController controller;

  @BeforeEach
  void setUp() {
    mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
  }

  @Test
  void testFetchDistricts() throws Exception {
    List<KeralaAddressLookupDto> districts =
        List.of(
            KeralaAddressLookupDto.builder().code("554").name("Alappuzha").build(),
            KeralaAddressLookupDto.builder().code("555").name("Ernakulam").build());

    when(service.fetchDistricts()).thenReturn(districts);

    mockMvc
        .perform(get("/api/kerala-address/districts"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.message").value("Fetched"))
        .andExpect(jsonPath("$.data").isArray())
        .andExpect(jsonPath("$.data.length()").value(2))
        .andExpect(jsonPath("$.data[0].code").value("554"))
        .andExpect(jsonPath("$.data[0].name").value("Alappuzha"));
  }

  @Test
  void testFetchLocalBodyTypes() throws Exception {
    List<KeralaAddressLookupDto> types =
        List.of(
            KeralaAddressLookupDto.builder().code("3").name("Grama Panchayat").build(),
            KeralaAddressLookupDto.builder().code("5").name("Municipality").build());

    when(service.fetchLocalBodyTypes()).thenReturn(types);

    mockMvc
        .perform(get("/api/kerala-address/local-body-types"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.message").value("Fetched"))
        .andExpect(jsonPath("$.data").isArray())
        .andExpect(jsonPath("$.data.length()").value(2))
        .andExpect(jsonPath("$.data[0].code").value("3"))
        .andExpect(jsonPath("$.data[0].name").value("Grama Panchayat"));
  }

  // Tests of the old code-based lookups, commented out together with their endpoints.

  // @Test
  // void testFetchLocalBodiesWithTypeFilter() throws Exception {
  //   List<KeralaAddressLookupDto> bodies =
  //       List.of(
  //           KeralaAddressLookupDto.builder()
  //               .code("G04070")
  //               .name("Aarattupuzha")
  //               .subCode("221015")
  //               .build());
  //
  //   when(service.fetchLocalBodies("554", "3")).thenReturn(bodies);
  //
  //   mockMvc
  //       .perform(
  //           get("/api/kerala-address/local-bodies")
  //               .param("districtCode", "554")
  //               .param("localBodyTypeCode", "3"))
  //       .andExpect(status().isOk())
  //       .andExpect(jsonPath("$.message").value("Fetched"))
  //       .andExpect(jsonPath("$.data").isArray())
  //       .andExpect(jsonPath("$.data.length()").value(1))
  //       .andExpect(jsonPath("$.data[0].code").value("G04070"))
  //       .andExpect(jsonPath("$.data[0].name").value("Aarattupuzha"))
  //       .andExpect(jsonPath("$.data[0].subCode").value("221015"));
  // }
  //
  // @Test
  // void testFetchLocalBodiesWithoutTypeFilter() throws Exception {
  //   List<KeralaAddressLookupDto> bodies =
  //       List.of(
  //           KeralaAddressLookupDto.builder().code("G04070").name("Aarattupuzha").build(),
  //           KeralaAddressLookupDto.builder().code("B04035").name("Ambalappuzha").build());
  //
  //   when(service.fetchLocalBodies("554", null)).thenReturn(bodies);
  //
  //   mockMvc
  //       .perform(get("/api/kerala-address/local-bodies").param("districtCode", "554"))
  //       .andExpect(status().isOk())
  //       .andExpect(jsonPath("$.message").value("Fetched"))
  //       .andExpect(jsonPath("$.data").isArray())
  //       .andExpect(jsonPath("$.data.length()").value(2));
  // }
  //
  // @Test
  // void testFetchTaluks() throws Exception {
  //   List<KeralaAddressLookupDto> taluks =
  //       List.of(
  //           KeralaAddressLookupDto.builder().code("5674").name("Ambalappuzha").build(),
  //           KeralaAddressLookupDto.builder().code("5675").name("Chengannur").build());
  //
  //   when(service.fetchTaluks("554")).thenReturn(taluks);
  //
  //   mockMvc
  //       .perform(get("/api/kerala-address/taluks").param("districtCode", "554"))
  //       .andExpect(status().isOk())
  //       .andExpect(jsonPath("$.message").value("Fetched"))
  //       .andExpect(jsonPath("$.data").isArray())
  //       .andExpect(jsonPath("$.data.length()").value(2))
  //       .andExpect(jsonPath("$.data[0].code").value("5674"))
  //       .andExpect(jsonPath("$.data[0].name").value("Ambalappuzha"));
  // }
  //
  // @Test
  // void testFetchVillagesWithTalukFilter() throws Exception {
  //   List<KeralaAddressLookupDto> villages =
  //       List.of(
  //           KeralaAddressLookupDto.builder().code("628229").name("Ambalappuzha").build(),
  //           KeralaAddressLookupDto.builder().code("913812").name("Alappuzha West").build());
  //
  //   when(service.fetchVillages("554", "5674")).thenReturn(villages);
  //
  //   mockMvc
  //       .perform(
  //           get("/api/kerala-address/villages")
  //               .param("districtCode", "554")
  //               .param("talukCode", "5674"))
  //       .andExpect(status().isOk())
  //       .andExpect(jsonPath("$.message").value("Fetched"))
  //       .andExpect(jsonPath("$.data").isArray())
  //       .andExpect(jsonPath("$.data.length()").value(2))
  //       .andExpect(jsonPath("$.data[0].code").value("628229"))
  //       .andExpect(jsonPath("$.data[0].name").value("Ambalappuzha"));
  // }
  //
  // @Test
  // void testFetchVillagesWithoutTalukFilter() throws Exception {
  //   List<KeralaAddressLookupDto> villages =
  //       List.of(KeralaAddressLookupDto.builder().code("628229").name("Ambalappuzha").build());
  //
  //   when(service.fetchVillages("554", null)).thenReturn(villages);
  //
  //   mockMvc
  //       .perform(get("/api/kerala-address/villages").param("districtCode", "554"))
  //       .andExpect(status().isOk())
  //       .andExpect(jsonPath("$.message").value("Fetched"))
  //       .andExpect(jsonPath("$.data").isArray())
  //       .andExpect(jsonPath("$.data.length()").value(1));
  // }
  //
  // @Test
  // void testFetchWards() throws Exception {
  //   List<KeralaAddressLookupDto> wards =
  //       List.of(
  //           KeralaAddressLookupDto.builder()
  //               .code("B04035001")
  //               .name("VADACKAL")
  //               .subCode("1")
  //               .build(),
  //           KeralaAddressLookupDto.builder()
  //               .code("B04035002")
  //               .name("BLOCK OFFICE")
  //               .subCode("2")
  //               .build());
  //
  //   when(service.fetchWards("B04035")).thenReturn(wards);
  //
  //   mockMvc
  //       .perform(get("/api/kerala-address/wards").param("localBodyCode", "B04035"))
  //       .andExpect(status().isOk())
  //       .andExpect(jsonPath("$.message").value("Fetched"))
  //       .andExpect(jsonPath("$.data").isArray())
  //       .andExpect(jsonPath("$.data.length()").value(2))
  //       .andExpect(jsonPath("$.data[0].code").value("B04035001"))
  //       .andExpect(jsonPath("$.data[0].name").value("VADACKAL"))
  //       .andExpect(jsonPath("$.data[0].subCode").value("1"));
  // }
  //
  // @Test
  // void testFetchPostOffices() throws Exception {
  //   List<KeralaAddressLookupDto> postOffices =
  //       List.of(
  //           KeralaAddressLookupDto.builder()
  //               .code("PO-379C5AD238EA11B7")
  //               .name("Kidangara BO")
  //               .pinCode("686102")
  //               .build(),
  //           KeralaAddressLookupDto.builder()
  //               .code("PO-B35EEBD20DAF634D")
  //               .name("Kunnamkary BO")
  //               .pinCode("686102")
  //               .build());
  //
  //   when(service.fetchPostOffices("554")).thenReturn(postOffices);
  //
  //   mockMvc
  //       .perform(get("/api/kerala-address/post-offices").param("districtCode", "554"))
  //       .andExpect(status().isOk())
  //       .andExpect(jsonPath("$.message").value("Fetched"))
  //       .andExpect(jsonPath("$.data").isArray())
  //       .andExpect(jsonPath("$.data.length()").value(2))
  //       .andExpect(jsonPath("$.data[0].name").value("Kidangara BO"))
  //       .andExpect(jsonPath("$.data[0].pinCode").value("686102"));
  // }
  //
  // @Test
  // void testFetchPinCodes() throws Exception {
  //   List<String> pinCodes = List.of("686102", "686103", "688001");
  //
  //   when(service.fetchPinCodes("554")).thenReturn(pinCodes);
  //
  //   mockMvc
  //       .perform(get("/api/kerala-address/pin-codes").param("districtCode", "554"))
  //       .andExpect(status().isOk())
  //       .andExpect(jsonPath("$.message").value("Fetched"))
  //       .andExpect(jsonPath("$.data").isArray())
  //       .andExpect(jsonPath("$.data.length()").value(3))
  //       .andExpect(jsonPath("$.data[0]").value("686102"));
  // }

  @Test
  void testFetchByPinCode() throws Exception {
    List<KeralaAddressLookupDto> results =
        List.of(
            KeralaAddressLookupDto.builder()
                .code("PO-379C5AD238EA11B7")
                .name("Kidangara BO")
                .pinCode("686102")
                .subCode("554 - Alappuzha")
                .build());

    when(service.fetchPostOfficesByPinCode("686102")).thenReturn(results);

    mockMvc
        .perform(get("/api/kerala-address/by-pin").param("pinCode", "686102"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.message").value("Fetched"))
        .andExpect(jsonPath("$.data").isArray())
        .andExpect(jsonPath("$.data.length()").value(1))
        .andExpect(jsonPath("$.data[0].pinCode").value("686102"))
        .andExpect(jsonPath("$.data[0].name").value("Kidangara BO"));
  }

  private static final UUID DISTRICT_ID = UUID.randomUUID();
  private static final UUID CHILD_ID = UUID.randomUUID();

  private static List<KeralaAddressLookupDto> entry(UUID id, String name) {
    return List.of(KeralaAddressLookupDto.builder().id(id).name(name).build());
  }

  private void expectEntry(String url, UUID id, String name) throws Exception {
    mockMvc
        .perform(get(url))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.data.length()").value(1))
        .andExpect(jsonPath("$.data[0].id").value(id.toString()))
        .andExpect(jsonPath("$.data[0].name").value(name));
  }

  @Test
  void testDistrictIdSelectsUuidLookups() throws Exception {
    UUID id = UUID.randomUUID();
    when(service.fetchLocalBodyTypesByDistrictId(DISTRICT_ID)).thenReturn(entry(id, "type"));
    when(service.fetchLocalBodiesByDistrictId(DISTRICT_ID, null)).thenReturn(entry(id, "body"));
    when(service.fetchTaluksByDistrictId(DISTRICT_ID)).thenReturn(entry(id, "taluk"));
    when(service.fetchVillagesByDistrictId(DISTRICT_ID, null)).thenReturn(entry(id, "village"));
    when(service.fetchPostOfficesByDistrictId(DISTRICT_ID)).thenReturn(entry(id, "po"));

    String base = "/api/kerala-address/";
    String param = "?districtId=" + DISTRICT_ID;
    expectEntry(base + "local-body-types" + param, id, "type");
    expectEntry(base + "local-bodies" + param, id, "body");
    expectEntry(base + "taluks" + param, id, "taluk");
    expectEntry(base + "villages" + param, id, "village");
    expectEntry(base + "post-offices" + param, id, "po");
  }

  @Test
  void testOptionalUuidFilters() throws Exception {
    UUID id = UUID.randomUUID();
    when(service.fetchLocalBodiesByDistrictId(DISTRICT_ID, CHILD_ID)).thenReturn(entry(id, "body"));
    when(service.fetchVillagesByDistrictId(DISTRICT_ID, CHILD_ID)).thenReturn(entry(id, "village"));

    String param = "?districtId=" + DISTRICT_ID;
    expectEntry(
        "/api/kerala-address/local-bodies" + param + "&localBodyTypeId=" + CHILD_ID, id, "body");
    expectEntry("/api/kerala-address/villages" + param + "&talukId=" + CHILD_ID, id, "village");
  }

  @Test
  void testWardsAndPinCodesByUuid() throws Exception {
    when(service.fetchWardsByLocalBodyId(CHILD_ID))
        .thenReturn(List.of(KeralaAddressLookupDto.builder().code("B04035001").build()));
    when(service.fetchPinCodesByDistrictId(DISTRICT_ID)).thenReturn(List.of("686102"));

    mockMvc
        .perform(get("/api/kerala-address/wards").param("localBodyId", CHILD_ID.toString()))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.data[0].code").value("B04035001"));
    mockMvc
        .perform(get("/api/kerala-address/pin-codes").param("districtId", DISTRICT_ID.toString()))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.data[0]").value("686102"));
  }

  @Test
  void testInvalidUuidIsRejected() throws Exception {
    mockMvc
        .perform(get("/api/kerala-address/taluks").param("districtId", "554"))
        .andExpect(status().isBadRequest());
  }
}
