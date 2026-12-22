package in.gov.kfon.dmdm.controller;

import in.gov.kfon.dmdm.contract.CommonLookUp;
import in.gov.kfon.dmdm.contract.PinCodeDistrictResponse;
import in.gov.kfon.dmdm.contract.PincodePostOfficesResponse;
import in.gov.kfon.dmdm.contract.Response;
import in.gov.kfon.dmdm.service.PincodeService;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/pincode")
@RequiredArgsConstructor
public class PincodeController {

  private final PincodeService service;

  @GetMapping("/fetch-all")
  public ResponseEntity<Response<List<CommonLookUp>>> fetchAllPincodes(
      @RequestHeader("X-Tenant-ID") String tenantId) {
    var data = service.fetchAllPincodes(tenantId);
    return ResponseEntity.status(HttpStatus.OK).body(Response.ok(data, "Fetched all pincodes"));
  }

  @GetMapping("/{id}")
  public ResponseEntity<Response<CommonLookUp>> fetchPincodeById(@PathVariable UUID id) {
    var data = service.fetchPincodeById(id);
    return ResponseEntity.status(HttpStatus.OK).body(Response.ok(data, "Fetched pincode"));
  }

  @GetMapping("/details/fetch-all")
  public ResponseEntity<Response<List<CommonLookUp>>> fetchAllDetails(
      @RequestHeader("X-Tenant-ID") String tenantId) {
    var data = service.fetchAllPincodeDetails(tenantId);
    return ResponseEntity.status(HttpStatus.OK)
        .body(Response.ok(data, "Fetched all pincode details"));
  }

  @GetMapping("/detail/{id}")
  public ResponseEntity<Response<CommonLookUp>> fetchDetailsById(@PathVariable UUID id) {
    var data = service.fetchPincodeDetailsById(id);
    return ResponseEntity.status(HttpStatus.OK).body(Response.ok(data, "Fetched pincode detail"));
  }

  @GetMapping("/post-office/{pincode}")
  public ResponseEntity<Response<List<CommonLookUp>>> fetchPostOfficeByPincode(
      @PathVariable String pincode) {

    var data = service.fetchPostOfficeByPincode(pincode);
    return ResponseEntity.status(HttpStatus.OK)
        .body(Response.ok(data, "Fetched post office by pincode"));
  }

  /** Post offices of several pincodes grouped per pincode, e.g. {@code ?pincodes=695001,686102}. */
  @GetMapping({"/post-office-details", "/post-office-details/"})
  public ResponseEntity<Response<List<PincodePostOfficesResponse>>>
      fetchPostOfficeDetailsByPincodes(@RequestParam List<Integer> pincodes) {
    var data = service.fetchPostOfficeDetailsByPincodes(pincodes);
    return ResponseEntity.status(HttpStatus.OK)
        .body(Response.ok(data, "Fetched post offices by pincodes"));
  }

  @GetMapping("/post-office-details/{pincode}")
  public ResponseEntity<Response<List<CommonLookUp>>> fetchPostOfficeDetailsByPincode(
      @PathVariable Integer pincode,
      @RequestHeader(value = "X-Tenant-ID", required = false) String tenantId) {

    var data =
        tenantId == null || tenantId.isBlank()
            ? service.fetchPostOfficeDetailsByPincode(pincode)
            : service.fetchPostOfficeDetailsByPincode(pincode, tenantId);
    return ResponseEntity.status(HttpStatus.OK)
        .body(Response.ok(data, "Fetched post offices by pincode"));
  }

  /**
   * Post offices of any pincode for an address — same response as {@code
   * /post-office-details/{pincode}} but without the tenant circle check, so a pincode outside the
   * circle (e.g. a permanent address) is returned too. X-Tenant-ID still selects the tenant
   * database.
   */
  @GetMapping("/post-office-details/address/{pincode}")
  public ResponseEntity<Response<List<CommonLookUp>>> fetchAddressPostOfficeDetails(
      @PathVariable Integer pincode) {
    var data = service.fetchPostOfficeDetailsByPincode(pincode);
    return ResponseEntity.status(HttpStatus.OK)
        .body(Response.ok(data, "Fetched post offices by pincode"));
  }

  @GetMapping("/{pinCode}/district")
  public ResponseEntity<Response<PinCodeDistrictResponse>> getDistrictDetails(
      @PathVariable Integer pinCode) {
    var data = service.getDistrictDetails(pinCode);
    return ResponseEntity.status(HttpStatus.OK).body(Response.ok(data, "District Fetched."));
  }

  @PostMapping("/details/district-ids")
  public ResponseEntity<Response<List<CommonLookUp>>> fetchPincodeDetailsByDistrictIds(
      @RequestBody List<UUID> districtIds) {
    var data = service.fetchPincodeDetailsByDistrictIds(districtIds);
    return ResponseEntity.status(HttpStatus.OK)
        .body(Response.ok(data, "Fetched pincode details by district IDs"));
  }

  @GetMapping("/details/pincode/{pincode}")
  public ResponseEntity<Response<CommonLookUp>> fetchPincodeDetailByPincode(
      @PathVariable Integer pincode) {
    var data = service.fetchPincodeDetailByPincode(pincode);
    return ResponseEntity.status(HttpStatus.OK).body(Response.ok(data, "Fetched pincode details"));
  }
}
