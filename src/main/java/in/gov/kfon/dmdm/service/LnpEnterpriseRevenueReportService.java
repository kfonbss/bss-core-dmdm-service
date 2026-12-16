package in.gov.kfon.dmdm.service;

import in.gov.kfon.dmdm.contract.LnpEnterpriseRevenueRegister;
import java.time.LocalDate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/** BR-23 LNP Enterprise Revenue Detailed — raw rows and sums for bss-billing-finance-services. */
public interface LnpEnterpriseRevenueReportService {

  Page<LnpEnterpriseRevenueRegister.Row> fetchRegister(
      LocalDate from,
      LocalDate to,
      String invoiceMonth,
      Long partnerId,
      String search,
      Pageable pageable);

  LnpEnterpriseRevenueRegister.Totals fetchTotals(
      LocalDate from, LocalDate to, String invoiceMonth, Long partnerId, String search);
}
