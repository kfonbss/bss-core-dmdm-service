package in.gov.kfon.dmdm.contract;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * AGNP Enterprise Revenue Detailed — the AGNP counterpart of the LNP report ({@link
 * LnpEnterpriseRevenueRegister}): one row per monthwise revenue-share line billed on a corporate
 * AGNP invoice ({@code cor_fin_agpinvoicing}) as an {@code Invoice}, plus a {@code Credit Note} row
 * per revenue-disbursement reversal. Tax (GST, TDS, net payable) is on the AGNP share. Credit-note
 * amounts are negative, so a column's sum is the net (invoice − credit notes). Amounts are
 * unrounded; the finance service rounds.
 */
public final class AgnpEnterpriseRevenueRegister {

  private AgnpEnterpriseRevenueRegister() {}

  public interface Row {

    /** {@code cor_revenueshare_monthwise.slno} — the legacy "Slno" column. */
    Long getSlno();

    /** 1 Invoice, 2 Revenue Disbursement Reversal. */
    Integer getRowType();

    Long getLnpId();

    String getLnpName();

    Long getAgnpId();

    String getAgnpName();

    String getInvoiceNo();

    String getWorkorderId();

    String getPoNumberCustomer();

    String getPoNumberBss();

    LocalDate getPoStartDate();

    Integer getPackageBandwidth();

    String getCustomerInvoiceNo();

    String getCustomerName();

    String getUsername();

    String getLocCode();

    String getLocationName();

    LocalDate getActivationDate();

    LocalDate getServiceStartDate();

    LocalDate getServiceEndDate();

    String getPackageName();

    BigDecimal getRenewalFee();

    BigDecimal getDiscountPercent();

    BigDecimal getRevenueFromSubscriber();

    BigDecimal getDot();

    BigDecimal getAgr();

    BigDecimal getIsp();

    BigDecimal getAgpRevenueShare();

    BigDecimal getLnpRevenueShare();

    BigDecimal getSgst();

    BigDecimal getCgst();

    BigDecimal getIgst();

    BigDecimal getTotalGst();

    BigDecimal getTotalInvoiceValue();

    BigDecimal getTds();

    BigDecimal getSgstTds();

    BigDecimal getCgstTds();

    BigDecimal getNetPayable();

    String getGstin();

    String getPan();

    /** Stored invoice date, else the invoice month's last day (legacy {@code date("t-m-Y")}). */
    LocalDate getInvoiceDate();

    String getInvoiceMonth();

    BigDecimal getLnpSharePercent();

    BigDecimal getAgpSharePercent();

    BigDecimal getMspSharePercent();

    BigDecimal getIspSharePercent();

    String getServiceName();

    String getSubServiceName();

    /** {@code ce_locations.d_status_date} — the circuit's disconnection date. */
    LocalDate getDisconnectionDate();

    String getCustomerCnNumber();

    LocalDate getCustomerCnDate();

    BigDecimal getCustomerCnTaxableValue();

    String getAgnpCnNo();

    LocalDate getAgnpCnDate();

    String getDocumentType();

    String getRemarks();
  }

  /** Sums over every row of the filtered window (credit notes negative, so these are nets). */
  public interface Totals {

    Long getTotalRows();

    Long getInvoiceRows();

    Long getCreditNoteRows();

    BigDecimal getRevenueFromSubscriber();

    BigDecimal getDot();

    BigDecimal getAgr();

    BigDecimal getIsp();

    BigDecimal getAgpRevenueShare();

    BigDecimal getLnpRevenueShare();

    BigDecimal getSgst();

    BigDecimal getCgst();

    BigDecimal getIgst();

    BigDecimal getTotalGst();

    BigDecimal getTotalInvoiceValue();

    BigDecimal getTds();

    BigDecimal getSgstTds();

    BigDecimal getCgstTds();

    BigDecimal getNetPayable();
  }
}
