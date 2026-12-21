package in.gov.kfon.dmdm.repository;

import in.gov.kfon.dmdm.contract.LnpEnterpriseRevenueRegister;
import in.gov.kfon.dmdm.model.PartnerDetail;
import java.time.LocalDate;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

/**
 * BR-23 LNP Enterprise Revenue Detailed. Port of the legacy cumulative report SQL in {@code
 * Fincntl::corplnpcncumsummaryreport} (invoice + credit notes) — same tables, same join keys, same
 * {@code taxdetail} rules — with the PHP's per-row loop moved into SQL so paging, search and the
 * summary all read one row set.
 *
 * <p>Row expansion, as the PHP: every source row gives an {@code Invoice} row; a {@code Credit Note
 * / Revenue Disbursement Reversal} row when {@code cor_creditnote_monthwise.revenue} is set; a
 * {@code Credit Note / Overlapped Revenue Reversal} row when the overlapped LNP credit note ({@code
 * cor_fin_lcocreditnote} through {@code invoice_creditnote_details} subtype 8) has a {@code
 * nettotal}. Credit-note amounts are negated, as in the legacy CSV.
 *
 * <p>Tax, as {@code Corpdisbmodel::taxdetail} + the PHP loop: active {@code taxdetail} row; PAN TDS
 * at {@code lco_pan_ind} (PAN 4th char P/H), {@code lco_pan_oth} (other PAN) or {@code lco_nopan}
 * (no PAN); CGST, SGST and their TDS only when the invoice has a GST tax-payer type; IGST 0; invoice
 * value = LNP share + GST; net payable = invoice value − (PAN TDS + CGST TDS + SGST TDS).
 *
 * <p>Deliberate differences from the PHP, each a legacy defect:
 *
 * <ul>
 *   <li>SGST/CGST (and their TDS) are returned under their own names; the PHP wrote CGST under the
 *       "SGST_UGST" header and SGST under "CGST".
 *   <li>Overlapped row: DOT is {@code cor_fin_lcocreditnote.dot} and AGR is revenue − DOT; the PHP
 *       read an undefined {@code ocr_dotshare} (DOT 0) and printed the other credit note's AGR.
 *   <li>{@code partnerdetail} (LNP and AGNP) through {@code LATERAL ... LIMIT 1}, and the LNP / customer
 *       / overlapped credit-note lookups likewise: {@code partnerid} and note numbers are not unique,
 *       and plain joins repeated rows.
 *   <li>Each credit note adds only its own row; the PHP LEFT-joined them onto the invoice row,
 *       repeating (and double-totalling) the invoice when a line had two credit notes.
 *   <li>No row is dropped for an ANP login filter on {@code cm.is_active}: that column does not
 *       exist on {@code cor_revenueshare_monthwise}; this report is the finance (all-partner) view.
 * </ul>
 *
 * <p>Filters, all optional: document date range (stored invoice date, else the invoice month's
 * last day — as the corporate invoice register), legacy invoice month ({@code yyyy-MM}), LNP
 * partner id, and a free-text search over every text column.
 */
public interface LnpEnterpriseRevenueReportRepository extends Repository<PartnerDetail, UUID> {

  String DOCUMENT_DATE =
      "COALESCE(cfl.invoicedate, CASE WHEN TRIM(cfl.invoicemonth) ~ '^[0-9]{4}-[0-9]{2}$'"
          + " THEN CAST(to_date(TRIM(cfl.invoicemonth) || '-01', 'YYYY-MM-DD')"
          + " + INTERVAL '1 month' - INTERVAL '1 day' AS date) END)";

  /**
   * The active {@code taxdetail} row (legacy {@code where status = 'Active'}). Always exactly one
   * row: with no active rates every rate reads 0, as the PHP's null row did.
   */
  String TAX_CTE =
      """
      tax AS (
        SELECT COALESCE(t.lco_pan_ind, 0) AS pan_ind, COALESCE(t.lco_pan_oth, 0) AS pan_oth,
               COALESCE(t.lco_nopan, 0) AS nopan, COALESCE(t.cgst, 0) AS cgst,
               COALESCE(t.sgst, 0) AS sgst, COALESCE(t.cgsttds, 0) AS cgsttds,
               COALESCE(t.sgsttds, 0) AS sgsttds
          FROM (SELECT 1) one
          LEFT JOIN LATERAL (
                SELECT td.* FROM taxdetail td
                 WHERE td.status = 'Active'
                 ORDER BY td.created_date DESC NULLS LAST
                 LIMIT 1) t ON TRUE
      )""";

  /** The legacy FROM / JOIN / WHERE, one row per monthwise revenue-share line. */
  String BASE_CTE =
      """
      base AS (
        SELECT cm.slno                         AS cm_slno,
               cfl.partnerid                   AS lnp_id,
               pd.partnercompanyname           AS lnp_name,
               cm.agpid                        AS agnp_id,
               pd2.partnercompanyname          AS agnp_name,
               cfl.invoiceno                   AS invoice_no,
               cfl.workorderid                 AS workorder_id,
               cpo.po_no_cus                   AS po_no_cus,
               cpo.po_no                       AS po_no,
               cpo.po_start_date               AS po_start_date,
               cp.speed_inmbps                 AS speed_inmbps,
               cim.invoiceno                   AS customer_invoice_no,
               cc.company_name                 AS customer_name,
               csd.username                    AS username,
               cl.loc_code                     AS loc_code,
               cl.loc_name                     AS loc_name,
               csd.commission_date             AS commission_date,
               CAST(cm.ssdate AS date)         AS ssdate,
               CAST(cm.sedate AS date)         AS sedate,
               cp.packagename                  AS packagename,
               CAST(cp.renewalfee AS numeric)  AS renewalfee,
               CAST(cbr.discount AS numeric)   AS discount,
               cfl.gstin                       AS gstin,
               cfl.pan                         AS pan,
               COALESCE(CAST(cfl.taxpayertype AS integer), 0) <> 0 AS gst_applicable,
               """
          + DOCUMENT_DATE
          + """
                                               AS invoice_date,
               TRIM(cfl.invoicemonth)          AS invoice_month,
               cm.anp_percent, cm.agp_percent, cm.msp_percent, cm.isp_percent,
               csl.servicename                 AS service_name,
               cssl.servicename                AS sub_service_name,
               cl.d_status_date                AS disconnection_date,
               COALESCE(cm.revenue, 0)         AS revenue,
               COALESCE(cm.dot_share, 0)       AS dot_share,
               COALESCE(cm.isp_share, 0)       AS isp_share,
               COALESCE(cm.agp_share, 0)       AS agp_share,
               COALESCE(cm.anp_share, 0)       AS anp_share,
               cm.mdisbid                      AS mdisbid,
               cm.wid                          AS cm_wid,
               cm.anpid                        AS cm_anpid,
               lcr.nettotal                    AS ocr_revenue,
               COALESCE(lcr.dot, 0)            AS ocr_dot,
               COALESCE(lcr.ispshare, 0)       AS ocr_isp,
               COALESCE(lcr.agnpshare, 0)      AS ocr_agp,
               COALESCE(lcr.anpshare, 0)       AS ocr_anp,
               lcr.invoiceno                   AS ocn_number,
               lcr.invoicedate                 AS ocn_date
          FROM cor_revenueshare_monthwise cm
          JOIN ce_disbursement_history cdh       ON cdh.id = cm.mdisbid
          JOIN ce_location_renewal_history clh   ON clh.subfinanceid = cdh.subfinanceid
                                                AND clh.locid = cm.locid
          JOIN ce_inovoice_master cim            ON cim.slno = clh.mg_invoiceid
          JOIN cor_fin_lcoinvoicing cfl          ON cfl.invoicemonth = cm.monthpart
                                                AND cfl.workorderid = cm.wid
                                                AND cfl.partnerid = cm.anpid
          JOIN ce_subscriberdetails csd          ON csd.id = cm.subid
          JOIN LATERAL (
                SELECT p.partnercompanyname FROM partnerdetail p
                 WHERE p.partnerid = cfl.partnerid
                 ORDER BY p.is_active DESC NULLS LAST, p.modified_date DESC NULLS LAST
                 LIMIT 1) pd ON TRUE
          JOIN LATERAL (
                SELECT p.partnercompanyname FROM partnerdetail p
                 WHERE p.partnerid = cm.agpid
                 ORDER BY p.is_active DESC NULLS LAST, p.modified_date DESC NULLS LAST
                 LIMIT 1) pd2 ON TRUE
          JOIN ce_locations cl                   ON cl.slno = csd.locid
          JOIN ce_connection_breakup cbr         ON cbr.id = cl.breakupid
          JOIN ce_package cp                     ON cp.packageid = cm.packageid
          JOIN ce_workorder cw                   ON cw.wo_no = cfl.workorderid
          JOIN ce_purchase_order cpo             ON cpo.slno = cw.po_id
          JOIN ce_customers cc                   ON cc.id = cpo.customerid
          JOIN ce_service_list csl               ON csl.serviceid = cp.serviceid
          LEFT JOIN ce_sub_service_list cssl     ON cssl.ce_service_id = cp.sub_serviceid
          LEFT JOIN LATERAL (
                SELECT d.notenumber FROM invoice_creditnote_details d
                 WHERE d.subtype = 8
                   AND d.subscriberid = cm.locid
                   AND d.servicestartdate = CAST(cm.ssdate AS date)
                   AND d.serviceenddate = CAST(cm.sedate AS date)
                 ORDER BY d.slno LIMIT 1) ocn ON TRUE
          LEFT JOIN LATERAL (
                SELECT l.nettotal, l.dot, l.ispshare, l.agnpshare, l.anpshare,
                       l.invoiceno, l.invoicedate
                  FROM cor_fin_lcocreditnote l
                 WHERE l.invoiceno = ocn.notenumber
                 ORDER BY l.slno LIMIT 1) lcr ON TRUE
         WHERE (CAST(:fromDate AS date) IS NULL OR\s"""
          + DOCUMENT_DATE
          + """
       >= CAST(:fromDate AS date))
           AND (CAST(:toDate AS date) IS NULL OR\s"""
          + DOCUMENT_DATE
          + """
       <= CAST(:toDate AS date))
           AND (CAST(:invoiceMonth AS text) IS NULL
                OR TRIM(cfl.invoicemonth) = CAST(:invoiceMonth AS text))
           AND (CAST(:partnerId AS bigint) IS NULL OR cfl.partnerid = CAST(:partnerId AS bigint))
      )""";

  /**
   * Invoice row, then one row per revenue-disbursement credit note of the line ({@code
   * cor_creditnote_monthwise} type 1 with a revenue), then the overlapped-revenue credit note;
   * credit-note amounts negated. The PHP LEFT-joined the credit notes onto the invoice row, so a
   * line with two credit notes printed (and totalled) its invoice twice; here each credit note adds
   * only its own row.
   */
  String EXPANDED_CTE =
      """
      expanded AS (
        SELECT b.*, d.row_type, d.cn_seq, d.document_type, d.remarks, d.row_renewal_fee,
               d.row_discount, d.row_revenue, d.row_dot, d.row_isp, d.row_agp, d.row_anp,
               d.row_cust_cn_number, d.row_cust_cn_date, d.row_cust_cn_value,
               d.row_lnp_cn_number, d.row_lnp_cn_date
          FROM base b
         CROSS JOIN LATERAL (
               SELECT 1 AS row_type, CAST(0 AS bigint) AS cn_seq,
                      CAST('Invoice' AS text) AS document_type, CAST('' AS text) AS remarks,
                      b.renewalfee AS row_renewal_fee, b.discount AS row_discount,
                      CAST(b.revenue AS numeric) AS row_revenue,
                      CAST(b.dot_share AS numeric) AS row_dot,
                      CAST(b.isp_share AS numeric) AS row_isp,
                      CAST(b.agp_share AS numeric) AS row_agp,
                      CAST(b.anp_share AS numeric) AS row_anp,
                      CAST(NULL AS text) AS row_cust_cn_number,
                      CAST(NULL AS date) AS row_cust_cn_date,
                      CAST(NULL AS numeric) AS row_cust_cn_value,
                      CAST(NULL AS text) AS row_lnp_cn_number,
                      CAST(NULL AS date) AS row_lnp_cn_date
               UNION ALL
               SELECT 2, CAST(ccm.slno AS bigint),
                      CAST('Credit Note' AS text),
                      CAST('Revenue Disbursement Reversal' AS text),
                      CAST(cr1.credit_amount AS numeric), CAST(0 AS numeric),
                      -CAST(ccm.revenue AS numeric),
                      -CAST(COALESCE(ccm.dot_share, 0) AS numeric),
                      -CAST(COALESCE(ccm.isp_share, 0) AS numeric),
                      -CAST(COALESCE(ccm.agp_share, 0) AS numeric),
                      -CAST(COALESCE(ccm.anp_share, 0) AS numeric),
                      CAST(cr1.notenumber AS text), CAST(cr1.create_date AS date),
                      CAST(c1.baseamount AS numeric),
                      CAST(lco.invoiceno AS text), lco.invoicedate
                 FROM cor_creditnote_monthwise ccm
                 LEFT JOIN invoice_creditnote_details cr1 ON cr1.slno = ccm.crid
                 LEFT JOIN LATERAL (
                       SELECT c.baseamount FROM invoice_creditnote c
                        WHERE c.notenumber = ccm.kfoncn AND c.subtype = 2
                        ORDER BY c.slno LIMIT 1) c1 ON TRUE
                 LEFT JOIN LATERAL (
                       SELECT l.invoiceno, l.invoicedate
                         FROM invoice_creditnote crd
                         JOIN cor_fin_lcocreditnote l ON l.invoiceno = crd.notenumber
                                                     AND l.workorderid = b.cm_wid
                                                     AND l.partnerid = b.cm_anpid
                        WHERE crd.service_invoice = ccm.lnpinvoice AND crd.subtype = 7
                        ORDER BY l.slno LIMIT 1) lco ON TRUE
                WHERE ccm.mdisbid = b.mdisbid
                  AND ccm.type = 1
                  AND ccm.revenue IS NOT NULL
               UNION ALL
               SELECT 3, CAST(0 AS bigint),
                      CAST('Credit Note' AS text),
                      CAST('Overlapped Revenue Reversal' AS text),
                      b.renewalfee, CAST(0 AS numeric),
                      -CAST(b.ocr_revenue AS numeric),
                      -CAST(b.ocr_dot AS numeric),
                      -CAST(b.ocr_isp AS numeric),
                      -CAST(b.ocr_agp AS numeric),
                      -CAST(b.ocr_anp AS numeric),
                      CAST(NULL AS text), CAST(NULL AS date), CAST(b.ocr_anp AS numeric),
                      CAST(b.ocn_number AS text), b.ocn_date
                WHERE b.ocr_revenue IS NOT NULL
          ) d
      )""";

  /** The legacy taxdetail arithmetic, per row, on the (signed) LNP share. */
  String CALC_CTE =
      """
      calc AS (
        SELECT e.*,
               e.row_revenue - e.row_dot AS row_agr,
               CASE WHEN e.gst_applicable THEN e.row_anp * x.sgst / 100 ELSE 0 END AS row_sgst,
               CASE WHEN e.gst_applicable THEN e.row_anp * x.cgst / 100 ELSE 0 END AS row_cgst,
               CAST(0 AS numeric) AS row_igst,
               e.row_anp * (CASE
                   WHEN e.pan IS NULL OR e.pan = '' THEN x.nopan
                   WHEN SUBSTRING(e.pan FROM 4 FOR 1) IN ('P', 'H') THEN x.pan_ind
                   ELSE x.pan_oth END) / 100 AS row_pan_tds,
               CASE WHEN e.gst_applicable THEN e.row_anp * x.sgsttds / 100 ELSE 0 END
                   AS row_sgst_tds,
               CASE WHEN e.gst_applicable THEN e.row_anp * x.cgsttds / 100 ELSE 0 END
                   AS row_cgst_tds
          FROM expanded e
          CROSS JOIN tax x
      ),
      rws AS (
        SELECT c.*,
               c.row_sgst + c.row_cgst + c.row_igst AS row_total_gst,
               c.row_anp + c.row_sgst + c.row_cgst + c.row_igst AS row_invoice_value,
               c.row_anp + c.row_sgst + c.row_cgst + c.row_igst
                   - c.row_pan_tds - c.row_sgst_tds - c.row_cgst_tds AS row_net_payable
          FROM calc c
      )""";

  String WITH = "WITH " + TAX_CTE + ", " + BASE_CTE + ", " + EXPANDED_CTE + ", " + CALC_CTE;

  /** Free text over every text / id column of the sheet, case-insensitive. */
  String SEARCH =
      """
       WHERE (CAST(:search AS text) IS NULL OR (
                 CAST(f.cm_slno AS text)   ILIKE CAST(:search AS text)
              OR CAST(f.lnp_id AS text)    ILIKE CAST(:search AS text)
              OR f.lnp_name                ILIKE CAST(:search AS text)
              OR CAST(f.agnp_id AS text)   ILIKE CAST(:search AS text)
              OR f.agnp_name               ILIKE CAST(:search AS text)
              OR f.invoice_no              ILIKE CAST(:search AS text)
              OR f.workorder_id            ILIKE CAST(:search AS text)
              OR f.po_no_cus               ILIKE CAST(:search AS text)
              OR f.po_no                   ILIKE CAST(:search AS text)
              OR f.customer_invoice_no     ILIKE CAST(:search AS text)
              OR f.customer_name           ILIKE CAST(:search AS text)
              OR f.username                ILIKE CAST(:search AS text)
              OR f.loc_code                ILIKE CAST(:search AS text)
              OR f.loc_name                ILIKE CAST(:search AS text)
              OR f.packagename             ILIKE CAST(:search AS text)
              OR f.gstin                   ILIKE CAST(:search AS text)
              OR f.pan                     ILIKE CAST(:search AS text)
              OR f.service_name            ILIKE CAST(:search AS text)
              OR f.sub_service_name        ILIKE CAST(:search AS text)
              OR f.row_cust_cn_number      ILIKE CAST(:search AS text)
              OR f.row_lnp_cn_number       ILIKE CAST(:search AS text)
              OR f.document_type           ILIKE CAST(:search AS text)
              OR f.remarks                 ILIKE CAST(:search AS text)))
      """;

  String SELECT_COLUMNS =
      """
      SELECT CAST(f.cm_slno AS bigint)            AS "slno",
             f.row_type                           AS "rowType",
             CAST(f.lnp_id AS bigint)             AS "lnpId",
             f.lnp_name                           AS "lnpName",
             CAST(f.agnp_id AS bigint)            AS "agnpId",
             f.agnp_name                          AS "agnpName",
             f.invoice_no                         AS "invoiceNo",
             f.workorder_id                       AS "workorderId",
             f.po_no_cus                          AS "poNumberCustomer",
             f.po_no                              AS "poNumberBss",
             f.po_start_date                      AS "poStartDate",
             CAST(f.speed_inmbps AS integer)      AS "packageBandwidth",
             f.customer_invoice_no                AS "customerInvoiceNo",
             f.customer_name                      AS "customerName",
             f.username                           AS "username",
             f.loc_code                           AS "locCode",
             f.loc_name                           AS "locationName",
             f.commission_date                    AS "activationDate",
             f.ssdate                             AS "serviceStartDate",
             f.sedate                             AS "serviceEndDate",
             f.packagename                        AS "packageName",
             f.row_renewal_fee                    AS "renewalFee",
             f.row_discount                       AS "discountPercent",
             f.row_revenue                        AS "revenueFromSubscriber",
             f.row_dot                            AS "dot",
             f.row_agr                            AS "agr",
             f.row_isp                            AS "isp",
             f.row_agp                            AS "agpRevenueShare",
             f.row_anp                            AS "lnpRevenueShare",
             f.row_sgst                           AS "sgst",
             f.row_cgst                           AS "cgst",
             f.row_igst                           AS "igst",
             f.row_total_gst                      AS "totalGst",
             f.row_invoice_value                  AS "totalInvoiceValue",
             f.row_pan_tds                        AS "tds",
             f.row_sgst_tds                       AS "sgstTds",
             f.row_cgst_tds                       AS "cgstTds",
             f.row_net_payable                    AS "netPayable",
             f.gstin                              AS "gstin",
             f.pan                                AS "pan",
             f.invoice_date                       AS "invoiceDate",
             f.invoice_month                      AS "invoiceMonth",
             CAST(f.anp_percent AS numeric)       AS "lnpSharePercent",
             CAST(f.agp_percent AS numeric)       AS "agpSharePercent",
             CAST(f.msp_percent AS numeric)       AS "mspSharePercent",
             CAST(f.isp_percent AS numeric)       AS "ispSharePercent",
             f.service_name                       AS "serviceName",
             f.sub_service_name                   AS "subServiceName",
             f.disconnection_date                 AS "disconnectionDate",
             f.row_cust_cn_number                 AS "customerCnNumber",
             f.row_cust_cn_date                   AS "customerCnDate",
             f.row_cust_cn_value                  AS "customerCnTaxableValue",
             f.row_lnp_cn_number                  AS "lnpCnNo",
             f.row_lnp_cn_date                    AS "lnpCnDate",
             f.document_type                      AS "documentType",
             f.remarks                            AS "remarks"
        FROM rws f
      """;

  String TOTAL_COLUMNS =
      """
      SELECT COUNT(*)                                         AS "totalRows",
             COUNT(*) FILTER (WHERE f.row_type = 1)           AS "invoiceRows",
             COUNT(*) FILTER (WHERE f.row_type <> 1)          AS "creditNoteRows",
             COALESCE(SUM(f.row_revenue), 0)                  AS "revenueFromSubscriber",
             COALESCE(SUM(f.row_dot), 0)                      AS "dot",
             COALESCE(SUM(f.row_agr), 0)                      AS "agr",
             COALESCE(SUM(f.row_isp), 0)                      AS "isp",
             COALESCE(SUM(f.row_agp), 0)                      AS "agpRevenueShare",
             COALESCE(SUM(f.row_anp), 0)                      AS "lnpRevenueShare",
             COALESCE(SUM(f.row_sgst), 0)                     AS "sgst",
             COALESCE(SUM(f.row_cgst), 0)                     AS "cgst",
             COALESCE(SUM(f.row_igst), 0)                     AS "igst",
             COALESCE(SUM(f.row_total_gst), 0)                AS "totalGst",
             COALESCE(SUM(f.row_invoice_value), 0)            AS "totalInvoiceValue",
             COALESCE(SUM(f.row_pan_tds), 0)                  AS "tds",
             COALESCE(SUM(f.row_sgst_tds), 0)                 AS "sgstTds",
             COALESCE(SUM(f.row_cgst_tds), 0)                 AS "cgstTds",
             COALESCE(SUM(f.row_net_payable), 0)              AS "netPayable"
        FROM rws f
      """;

  /** Legacy order (LNP id), then the source line and its invoice → credit-note sequence. */
  String ORDER_BY = " ORDER BY f.lnp_id, f.cm_slno, f.row_type, f.cn_seq";

  @Query(
      value = WITH + SELECT_COLUMNS + SEARCH + ORDER_BY,
      countQuery = WITH + "SELECT COUNT(*) FROM rws f" + SEARCH,
      nativeQuery = true)
  Page<LnpEnterpriseRevenueRegister.Row> findRegister(
      @Param("fromDate") LocalDate fromDate,
      @Param("toDate") LocalDate toDate,
      @Param("invoiceMonth") String invoiceMonth,
      @Param("partnerId") Long partnerId,
      @Param("search") String search,
      Pageable pageable);

  @Query(value = WITH + TOTAL_COLUMNS + SEARCH, nativeQuery = true)
  LnpEnterpriseRevenueRegister.Totals findTotals(
      @Param("fromDate") LocalDate fromDate,
      @Param("toDate") LocalDate toDate,
      @Param("invoiceMonth") String invoiceMonth,
      @Param("partnerId") Long partnerId,
      @Param("search") String search);
}
