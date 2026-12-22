package in.gov.kfon.dmdm.controller;

import in.gov.kfon.dmdm.contract.KeralaAddressLookupDto;
import in.gov.kfon.dmdm.contract.Response;
import in.gov.kfon.dmdm.service.KeralaAddressService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/kerala-address")
@RequiredArgsConstructor
public class KeralaAddressController {

  private final KeralaAddressService service;

  /** All districts in Kerala. */
  @GetMapping("/districts")
  public ResponseEntity<Response<List<KeralaAddressLookupDto>>> fetchDistricts() {
    return ResponseEntity.ok(Response.ok(service.fetchDistricts(), "Fetched"));
  }

  /** All local body types (Grama Panchayat, Block Panchayat, Municipality, etc.). */
  @GetMapping("/local-body-types")
  public ResponseEntity<Response<List<KeralaAddressLookupDto>>> fetchLocalBodyTypes() {
    return ResponseEntity.ok(Response.ok(service.fetchLocalBodyTypes(), "Fetched"));
  }

  /**
   * Local bodies filtered by district.
   * Optionally filter by local body type code.
   *
   * <p>Example: /api/kerala-address/local-bodies?districtCode=554&localBodyTypeCode=3
   */
  @GetMapping("/local-bodies")
  public ResponseEntity<Response<List<KeralaAddressLookupDto>>> fetchLocalBodies(
      @RequestParam String districtCode,
      @RequestParam(required = false) String localBodyTypeCode) {
    return ResponseEntity.ok(
        Response.ok(service.fetchLocalBodies(districtCode, localBodyTypeCode), "Fetched"));
  }

  /**
   * Taluks for a district.
   *
   * <p>Example: /api/kerala-address/taluks?districtCode=554
   */
  @GetMapping("/taluks")
  public ResponseEntity<Response<List<KeralaAddressLookupDto>>> fetchTaluks(
      @RequestParam String districtCode) {
    return ResponseEntity.ok(Response.ok(service.fetchTaluks(districtCode), "Fetched"));
  }

  /**
   * Villages for a district, optionally filtered by taluk.
   *
   * <p>Example: /api/kerala-address/villages?districtCode=554&talukCode=5674
   */
  @GetMapping("/villages")
  public ResponseEntity<Response<List<KeralaAddressLookupDto>>> fetchVillages(
      @RequestParam String districtCode,
      @RequestParam(required = false) String talukCode) {
    return ResponseEntity.ok(
        Response.ok(service.fetchVillages(districtCode, talukCode), "Fetched"));
  }

  /**
   * Wards for a local body, ordered by ward number.
   *
   * <p>Example: /api/kerala-address/wards?localBodyCode=B04035
   */
  @GetMapping("/wards")
  public ResponseEntity<Response<List<KeralaAddressLookupDto>>> fetchWards(
      @RequestParam String localBodyCode) {
    return ResponseEntity.ok(Response.ok(service.fetchWards(localBodyCode), "Fetched"));
  }

  /**
   * Post offices for a district.
   *
   * <p>Example: /api/kerala-address/post-offices?districtCode=554
   */
  @GetMapping("/post-offices")
  public ResponseEntity<Response<List<KeralaAddressLookupDto>>> fetchPostOffices(
      @RequestParam String districtCode) {
    return ResponseEntity.ok(Response.ok(service.fetchPostOffices(districtCode), "Fetched"));
  }

  /**
   * Distinct pin codes for a district.
   *
   * <p>Example: /api/kerala-address/pin-codes?districtCode=554
   */
  @GetMapping("/pin-codes")
  public ResponseEntity<Response<List<String>>> fetchPinCodes(
      @RequestParam String districtCode) {
    return ResponseEntity.ok(Response.ok(service.fetchPinCodes(districtCode), "Fetched"));
  }

  /**
   * Post offices matching a pin code (cross-district lookup).
   *
   * <p>Example: /api/kerala-address/by-pin?pinCode=686102
   */
  @GetMapping("/by-pin")
  public ResponseEntity<Response<List<KeralaAddressLookupDto>>> fetchByPinCode(
      @RequestParam String pinCode) {
    return ResponseEntity.ok(
        Response.ok(service.fetchPostOfficesByPinCode(pinCode), "Fetched"));
  }
}
