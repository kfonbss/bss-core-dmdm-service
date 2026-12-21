package in.gov.kfon.dmdm.repository;

import in.gov.kfon.dmdm.contract.AgnpEnterpriseRevenueRegister;
import in.gov.kfon.dmdm.model.PartnerDetail;
import java.time.LocalDate;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

/**
 * AGNP Enterprise Revenue Detailed — the AGNP counterpart of {@link
 * LnpEnterpriseRevenueReportRepository}. Legacy has no single AGNP cumulative CSV, so the row set
 * is built from the legacy AGNP pieces:
 *
 * <ul>
 *   <li>Lines: {@code cor_revenueshare_monthwise} joined to the corporate AGNP invoice {@code
 *       cor_fin_agpinvoicing} on month / work order / AGNP id (as {@code
 *       Cefincntl::corpagnpcreditnotesumviewgst_ajax}); line details (customer, PO, location,
 *       package, service) joined as the LNP report does.
 *   <li>Credit notes: {@code cor_creditnote_monthwise} type 1 with a revenue, one row each, amounts
 *       negated; the AGNP credit-note number / date from {@code invoice_creditnote} subtype 9 on
 *       the line's LNP invoice (legacy joined that on to {@code cor_fin_agpcreditnote}, which is
 *       not migrated to this database, so the note itself is read). Legacy has no AGNP
 *       overlapped-revenue credit note (subtype 8 is LNP only), so there is no row type 3.
 *   <li>Tax, as {@code Corporategenerateinvoice} for AGNP invoices: active {@code taxdetail} row;
 *       PAN TDS at {@code agp_pan} (any PAN) or {@code agp_nopan} (no PAN); CGST, SGST and their
 *       TDS only when the AGNP invoice has a GST tax-payer type; IGST 0; all on the AGNP share.
 *       Invoice value = AGNP share + GST; net payable = invoice value − (PAN TDS + CGST TDS +
 *       SGST TDS).
 * </ul>
 *
 * <p>Filters, all optional: document date range (AGNP invoice date, else the invoice month's last
 * day), legacy invoice month ({@code yyyy-MM}), AGNP partner id, and a free-text search.
 */
public interface AgnpEnterpriseRevenueReportRepository extends Repository<PartnerDetail, UUID> {

  String DOCUMENT_DATE =
      "COALESCE(cfa.invoicedate, CASE WHEN TRIM(cfa.invoicemonth) ~ '^[0-9]{4}-[0-9]{2}$'"
          + " THEN CAST(to_date(TRIM(cfa.invoicemonth) || '-01', 'YYYY-MM-DD')"
          + " + INTERVAL '1 month' - INTERVAL '1 day' AS date) END)";

  /** The active {@code taxdetail} row; with none every rate reads 0. */
  String TAX_CTE =
      """
      tax AS (
        SELECT COALESCE(t.agp_pan, 0) AS pan_rate, COALESCE(t.agp_nopan, 0) AS nopan,
               COALESCE(t.cgst, 0) AS cgst, COALESCE(t.sgst, 0) AS sgst,
               COALESCE(t.cgsttds, 0) AS cgsttds, COALESCE(t.sgsttds, 0) AS sgsttds
          FROM (SELECT 1) one
          LEFT JOIN LATERAL (
                SELECT td.* FROM taxdetail td
                 WHERE td.status = 'Active'
                 ORDER BY td.created_date DESC NULLS LAST
                 LIMIT 1) t ON TRUE
      )""";

  /** One row per monthwise revenue-share line on a corporate AGNP invoice. */
  String BASE_CTE =
      """
      base AS (
        SELECT cm.slno                         AS cm_slno,
               cm.anpid                        AS lnp_id,
               pd.partnercompanyname           AS lnp_name,
               cfa.agpid                       AS agnp_id,
               pd2.partnercompanyname          AS agnp_name,
               cfa.invoiceno                   AS invoice_no,
               cfa.workorderid                 AS workorder_id,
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
               cfa.gstin                       AS gstin,
               cfa.pan                         AS pan,
               COALESCE(CAST(cfa.taxpayertype AS integer), 0) <> 0 AS gst_applicable,
               """
          + DOCUMENT_DATE
          + """
                                               AS invoice_date,
               TRIM(cfa.invoicemonth)          AS invoice_month,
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
               cm.agpid                        AS cm_agpid
          FROM cor_revenueshare_monthwise cm
          JOIN ce_disbursement_history cdh       ON cdh.id = cm.mdisbid
          JOIN ce_location_renewal_history clh   ON clh.subfinanceid = cdh.subfinanceid
                                                AND clh.locid = cm.locid
          JOIN ce_inovoice_master cim            ON cim.slno = clh.mg_invoiceid
          JOIN cor_fin_agpinvoicing cfa          ON cfa.invoicemonth = cm.monthpart
                                                AND cfa.workorderid = cm.wid
                                                AND cfa.agpid = cm.agpid
          JOIN ce_subscriberdetails csd          ON csd.id = cm.subid
          LEFT JOIN LATERAL (
                SELECT p.partnercompanyname FROM partnerdetail p
                 WHERE p.partnerid = cm.anpid
                 ORDER BY p.is_active DESC NULLS LAST, p.modified_date DESC NULLS LAST
                 LIMIT 1) pd ON TRUE
          JOIN LATERAL (
                SELECT p.partnercompanyname FROM partnerdetail p
                 WHERE p.partnerid = cfa.agpid
                 ORDER BY p.is_active DESC NULLS LAST, p.modified_date DESC NULLS LAST
                 LIMIT 1) pd2 ON TRUE
          JOIN ce_locations cl                   ON cl.slno = csd.locid
          JOIN ce_connection_breakup cbr         ON cbr.id = cl.breakupid
          JOIN ce_package cp                     ON cp.packageid = cm.packageid
          JOIN ce_workorder cw                   ON cw.wo_no = cfa.workorderid
          JOIN ce_purchase_order cpo             ON cpo.slno = cw.po_id
          JOIN ce_customers cc                   ON cc.id = cpo.customerid
          JOIN ce_service_list csl               ON csl.serviceid = cp.serviceid
          LEFT JOIN ce_sub_service_list cssl     ON cssl.ce_service_id = cp.sub_serviceid
         WHERE (CAST(:fromDate AS date) IS NULL OR\s"""
          + DOCUMENT_DATE
          + """
       >= CAST(:fromDate AS date))
           AND (CAST(:toDate AS date) IS NULL OR\s"""
          + DOCUMENT_DATE
          + """
       <= CAST(:toDate AS date))
           AND (CAST(:invoiceMonth AS text) IS NULL
                OR TRIM(cfa.invoicemonth) = CAST(:invoiceMonth AS text))
           AND (CAST(:partnerId AS bigint) IS NULL OR cfa.agpid = CAST(:partnerId AS bigint))
      )""";

  /**
   * Invoice row, then one row per revenue-disbursement credit note of the line ({@code
   * cor_creditnote_monthwise} type 1 with a revenue); credit-note amounts negated.
   */
  String EXPANDED_CTE =
      """
      expanded AS (
        SELECT b.*, d.row_type, d.cn_seq, d.document_type, d.remarks, d.row_renewal_fee,
               d.row_discount, d.row_revenue, d.row_dot, d.row_isp, d.row_agp, d.row_anp,
               d.row_cust_cn_number, d.row_cust_cn_date, d.row_cust_cn_value,
               d.row_agnp_cn_number, d.row_agnp_cn_date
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
                      CAST(NULL AS text) AS row_agnp_cn_number,
                      CAST(NULL AS date) AS row_agnp_cn_date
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
                      CAST(agn.notenumber AS text), CAST(agn.create_date AS date)
                 FROM cor_creditnote_monthwise ccm
                 LEFT JOIN invoice_creditnote_details cr1 ON cr1.slno = ccm.crid
                 LEFT JOIN LATERAL (
                       SELECT c.baseamount FROM invoice_creditnote c
                        WHERE c.notenumber = ccm.kfoncn AND c.subtype = 2
                        ORDER BY c.slno LIMIT 1) c1 ON TRUE
                 LEFT JOIN LATERAL (
                       SELECT crd.notenumber, crd.create_date
                         FROM invoice_creditnote crd
                        WHERE crd.service_invoice = ccm.lnpinvoice AND crd.subtype = 9
                        ORDER BY crd.slno LIMIT 1) agn ON TRUE
                WHERE ccm.mdisbid = b.mdisbid
                  AND ccm.type = 1
                  AND ccm.revenue IS NOT NULL
          ) d
      )""";

  /** The AGNP taxdetail arithmetic, per row, on the (signed) AGNP share. */
  String CALC_CTE =
      """
      calc AS (
        SELECT e.*,
               e.row_revenue - e.row_dot AS row_agr,
               CASE WHEN e.gst_applicable THEN e.row_agp * x.sgst / 100 ELSE 0 END AS row_sgst,
               CASE WHEN e.gst_applicable THEN e.row_agp * x.cgst / 100 ELSE 0 END AS row_cgst,
               CAST(0 AS numeric) AS row_igst,
               e.row_agp * (CASE WHEN e.pan IS NULL OR e.pan = '' THEN x.nopan
                                 ELSE x.pan_rate END) / 100 AS row_pan_tds,
               CASE WHEN e.gst_applicable THEN e.row_agp * x.sgsttds / 100 ELSE 0 END
                   AS row_sgst_tds,
               CASE WHEN e.gst_applicable THEN e.row_agp * x.cgsttds / 100 ELSE 0 END
                   AS row_cgst_tds
          FROM expanded e
          CROSS JOIN tax x
      ),
      rws AS (
        SELECT c.*,
               c.row_sgst + c.row_cgst + c.row_igst AS row_total_gst,
               c.row_agp + c.row_sgst + c.row_cgst + c.row_igst AS row_invoice_value,
               c.row_agp + c.row_sgst + c.row_cgst + c.row_igst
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
              OR f.row_agnp_cn_number      ILIKE CAST(:search AS text)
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
             f.row_agnp_cn_number                 AS "agnpCnNo",
             f.row_agnp_cn_date                   AS "agnpCnDate",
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

  /** AGNP id, then the source line and its invoice → credit-note sequence. */
  String ORDER_BY = " ORDER BY f.agnp_id, f.cm_slno, f.row_type, f.cn_seq";

  @Query(
      value = WITH + SELECT_COLUMNS + SEARCH + ORDER_BY,
      countQuery = WITH + "SELECT COUNT(*) FROM rws f" + SEARCH,
      nativeQuery = true)
  Page<AgnpEnterpriseRevenueRegister.Row> findRegister(
      @Param("fromDate") LocalDate fromDate,
      @Param("toDate") LocalDate toDate,
      @Param("invoiceMonth") String invoiceMonth,
      @Param("partnerId") Long partnerId,
      @Param("search") String search,
      Pageable pageable);

  @Query(value = WITH + TOTAL_COLUMNS + SEARCH, nativeQuery = true)
  AgnpEnterpriseRevenueRegister.Totals findTotals(
      @Param("fromDate") LocalDate fromDate,
      @Param("toDate") LocalDate toDate,
      @Param("invoiceMonth") String invoiceMonth,
      @Param("partnerId") Long partnerId,
      @Param("search") String search);
}
