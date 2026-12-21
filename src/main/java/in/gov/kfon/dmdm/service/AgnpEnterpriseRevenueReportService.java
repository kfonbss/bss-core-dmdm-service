package in.gov.kfon.dmdm.service;

import in.gov.kfon.dmdm.contract.AgnpEnterpriseRevenueRegister;
import java.time.LocalDate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/** AGNP Enterprise Revenue Detailed — raw rows and sums for bss-billing-finance-services. */
public interface AgnpEnterpriseRevenueReportService {

  Page<AgnpEnterpriseRevenueRegister.Row> fetchRegister(
      LocalDate from,
      LocalDate to,
      String invoiceMonth,
      Long partnerId,
      String search,
      Pageable pageable);

  AgnpEnterpriseRevenueRegister.Totals fetchTotals(
      LocalDate from, LocalDate to, String invoiceMonth, Long partnerId, String search);
}
