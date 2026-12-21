package in.gov.kfon.dmdm.service;

import in.gov.kfon.dmdm.contract.AgnpEnterpriseRevenueRegister;
import in.gov.kfon.dmdm.repository.AgnpEnterpriseRevenueReportRepository;
import java.time.LocalDate;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AgnpEnterpriseRevenueReportServiceImpl implements AgnpEnterpriseRevenueReportService {

  private final AgnpEnterpriseRevenueReportRepository repository;

  @Override
  @Transactional(readOnly = true)
  public Page<AgnpEnterpriseRevenueRegister.Row> fetchRegister(
      LocalDate from,
      LocalDate to,
      String invoiceMonth,
      Long partnerId,
      String search,
      Pageable pageable) {
    return repository.findRegister(
        from, to, blankToNull(invoiceMonth), partnerId, searchFilter(search), pageable);
  }

  @Override
  @Transactional(readOnly = true)
  public AgnpEnterpriseRevenueRegister.Totals fetchTotals(
      LocalDate from, LocalDate to, String invoiceMonth, Long partnerId, String search) {
    return repository.findTotals(
        from, to, blankToNull(invoiceMonth), partnerId, searchFilter(search));
  }

  private static String searchFilter(String search) {
    return search != null && !search.isBlank() ? "%" + search.trim() + "%" : null;
  }

  private static String blankToNull(String value) {
    return value != null && !value.isBlank() ? value.trim() : null;
  }
}
