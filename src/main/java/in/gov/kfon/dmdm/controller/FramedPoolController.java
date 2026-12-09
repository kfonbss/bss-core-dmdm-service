package in.gov.kfon.dmdm.controller;

import in.gov.kfon.dmdm.contract.FramedPoolResponse;
import in.gov.kfon.dmdm.contract.Response;
import in.gov.kfon.dmdm.service.FramedPoolService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/framed-pools")
@RequiredArgsConstructor
public class FramedPoolController {

  private final FramedPoolService service;

  @GetMapping
  public ResponseEntity<Response<List<FramedPoolResponse>>> activePools() {
    return ResponseEntity.ok(Response.ok(service.activePools(), "Framed pools fetched"));
  }
}
