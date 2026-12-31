package in.gov.kfon.dmdm.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "kerala_address_master")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class KeralaAddressMaster {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "record_type")
  private String recordType;

  @Column(name = "country")
  private String country;

  @Column(name = "state_code")
  private String stateCode;

  @Column(name = "state")
  private String state;

  @Column(name = "district_code")
  private String districtCode;

  @Column(name = "district")
  private String district;

  @Column(name = "local_body_type_code")
  private String localBodyTypeCode;

  @Column(name = "local_body_type")
  private String localBodyType;

  @Column(name = "local_body_code")
  private String localBodyCode;

  @Column(name = "local_body")
  private String localBody;

  @Column(name = "local_body_lgd_code")
  private String localBodyLgdCode;

  @Column(name = "lgd_match_status")
  private String lgdMatchStatus;

  @Column(name = "taluk_code")
  private String talukCode;

  @Column(name = "taluk")
  private String taluk;

  @Column(name = "village_code")
  private String villageCode;

  @Column(name = "village")
  private String village;

  @Column(name = "ward_code")
  private String wardCode;

  @Column(name = "ward_number")
  private String wardNumber;

  @Column(name = "ward")
  private String ward;

  @Column(name = "post_office_id")
  private String postOfficeId;

  @Column(name = "post_office")
  private String postOffice;

  @Column(name = "pin_code")
  private String pinCode;

  @Column(name = "source")
  private String source;

  /** district.district_id. */
  @Column(name = "district_id")
  private UUID districtId;

  /** village_types.village_id. */
  @Column(name = "local_body_type_id")
  private UUID localBodyTypeId;

  /** sub_district.sub_district_id (taluk). */
  @Column(name = "sub_district_id")
  private UUID subDistrictId;

  /** village.village_id. */
  @Column(name = "village_id")
  private UUID villageId;

  /** pincode_details.id (post office). */
  @Column(name = "pincode_details_id")
  private UUID pincodeDetailsId;

  /** block_details.details_id (local body). */
  @Column(name = "block_details_id")
  private UUID blockDetailsId;

  /** UUID of the ward itself; wards have no other master table. */
  @Column(name = "ward_id")
  private UUID wardId;
}
