package in.gov.kfon.dmdm.controller;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import in.gov.kfon.dmdm.contract.IspMasterResponse;
import in.gov.kfon.dmdm.service.IspMasterService;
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
@ContextConfiguration(classes = {IspMasterController.class})
class IspMasterControllerTest {

  private MockMvc mockMvc;

  @MockBean private IspMasterService service;

  @Autowired private IspMasterController controller;

  @BeforeEach
  void setUp() {
    mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
  }

  @Test
  void testFetchAll() throws Exception {
    IspMasterResponse kfon =
        IspMasterResponse.builder().id(UUID.randomUUID()).code("KFON").name("KFON").build();
    IspMasterResponse bsnl =
        IspMasterResponse.builder().id(UUID.randomUUID()).code("BSNL").name("BSNL").build();

    when(service.fetchAll()).thenReturn(List.of(kfon, bsnl));

    mockMvc
        .perform(get("/api/isp-master/fetch-all"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.message").value("Fetched"))
        .andExpect(jsonPath("$.data").isArray())
        .andExpect(jsonPath("$.data.length()").value(2))
        .andExpect(jsonPath("$.data[0].code").value("KFON"));
  }

  @Test
  void testFetchById() throws Exception {
    UUID ispId = UUID.randomUUID();
    IspMasterResponse isp =
        IspMasterResponse.builder()
            .id(ispId)
            .code("JIO")
            .name("Reliance Jio Infocomm Limited")
            .brandName("JioFiber")
            .build();

    when(service.fetchById(ispId)).thenReturn(isp);

    mockMvc
        .perform(get("/api/isp-master/{id}", ispId))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.message").value("Fetched"))
        .andExpect(jsonPath("$.data.id").value(ispId.toString()))
        .andExpect(jsonPath("$.data.code").value("JIO"))
        .andExpect(jsonPath("$.data.brandName").value("JioFiber"));
  }
}
