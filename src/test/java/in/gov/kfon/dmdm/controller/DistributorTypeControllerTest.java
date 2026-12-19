package in.gov.kfon.dmdm.controller;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import in.gov.kfon.dmdm.contract.CommonLookUp;
import in.gov.kfon.dmdm.service.DistributorTypeService;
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
@ContextConfiguration(classes = {DistributorTypeController.class})
class DistributorTypeControllerTest {

  private MockMvc mockMvc;

  @MockBean private DistributorTypeService service;

  @Autowired private DistributorTypeController controller;

  @BeforeEach
  void setUp() {
    mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
  }

  @Test
  void testFetchAll() throws Exception {
    when(service.fetchAll())
        .thenReturn(
            List.of(
                CommonLookUp.builder().id(UUID.randomUUID()).code("KFON").name("KFON").build(),
                CommonLookUp.builder()
                    .id(UUID.randomUUID())
                    .code("KFON-AGNP")
                    .name("KFON-AGNP")
                    .build(),
                CommonLookUp.builder()
                    .id(UUID.randomUUID())
                    .code("KFON-NOTREGISTERED")
                    .name("KFON-NOTREGISTERED")
                    .build()));

    mockMvc
        .perform(get("/api/distributor-type/fetch-all"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.message").value("Fetched"))
        .andExpect(jsonPath("$.data.length()").value(3))
        .andExpect(jsonPath("$.data[0].code").value("KFON"))
        .andExpect(jsonPath("$.data[2].code").value("KFON-NOTREGISTERED"));
  }

  @Test
  void testFetchById() throws Exception {
    UUID id = UUID.randomUUID();
    when(service.fetchById(id))
        .thenReturn(CommonLookUp.builder().id(id).code("KFON-AGNP").name("KFON-AGNP").build());

    mockMvc
        .perform(get("/api/distributor-type/{id}", id))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.data.id").value(id.toString()))
        .andExpect(jsonPath("$.data.code").value("KFON-AGNP"));
  }
}
