package in.gov.kfon.dmdm.controller;

import in.gov.kfon.dmdm.contract.AgnpEnterpriseRevenueRegister;
import in.gov.kfon.dmdm.contract.Response;
import in.gov.kfon.dmdm.service.AgnpEnterpriseRevenueReportService;
import java.time.LocalDate;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Raw rows behind the finance "AGNP Enterprise Revenue Detailed" report. Called by
 * bss-billing-finance-services, which resolves the period filters and rounds / labels the rows.
 */
@RestController
@RequestMapping("/api/report/agnp-enterprise-revenue")
@RequiredArgsConstructor
public class AgnpEnterpriseRevenueReportController {

  static final int MAX_PAGE_SIZE = 500;

  private final AgnpEnterpriseRevenueReportService service;

  @GetMapping
  public ResponseEntity<Response<Page<AgnpEnterpriseRevenueRegister.Row>>> fetchRegister(
      @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
      @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
      @RequestParam(required = false) String invoiceMonth,
      @RequestParam(required = false) Long partnerId,
      @RequestParam(required = false) String search,
      @RequestParam(defaultValue = "0") int page,
      @RequestParam(defaultValue = "10") int size) {

    Page<AgnpEnterpriseRevenueRegister.Row> data =
        service.fetchRegister(
            from,
            to,
            invoiceMonth,
            partnerId,
            search,
            PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), MAX_PAGE_SIZE)));

    return ResponseEntity.ok(
        Response.ok(data, "AGNP enterprise revenue rows fetched successfully"));
  }

  /** Sums over the whole filtered window, independent of paging. */
  @GetMapping("/summary")
  public ResponseEntity<Response<AgnpEnterpriseRevenueRegister.Totals>> fetchTotals(
      @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
      @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
      @RequestParam(required = false) String invoiceMonth,
      @RequestParam(required = false) Long partnerId,
      @RequestParam(required = false) String search) {

    return ResponseEntity.ok(
        Response.ok(
            service.fetchTotals(from, to, invoiceMonth, partnerId, search),
            "AGNP enterprise revenue summary fetched successfully"));
  }
}
