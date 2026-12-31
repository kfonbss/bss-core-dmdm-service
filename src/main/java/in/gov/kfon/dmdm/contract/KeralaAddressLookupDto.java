package in.gov.kfon.dmdm.contract;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.util.List;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class KeralaAddressLookupDto {
  /**
   * UUID of the linked master row (district, sub_district, village, village_types, block_details or
   * pincode_details). Null when the entry has no match in the master. Wards have no master table and
   * use kerala_address_master.ward_id.
   */
  private UUID id;

  /** UUID of the district the entry belongs to. Null for local body types not listed by district. */
  private UUID districtId;

  /** LGD state code ("32" for Kerala). Returned only for districts and post offices. */
  @JsonInclude(JsonInclude.Include.NON_NULL)
  private String stateCode;

  /** UUID of the taluk. Returned only for the villages inside a post office. */
  @JsonInclude(JsonInclude.Include.NON_NULL)
  private UUID talukId;

  /** District name. Returned only for post offices. */
  @JsonInclude(JsonInclude.Include.NON_NULL)
  private String districtName;

  /**
   * Taluks and villages known for the pin code of a post office. Returned only for post
   * offices. The source data does not cover every village, so these are suggestions.
   */
  @JsonInclude(JsonInclude.Include.NON_NULL)
  private List<KeralaAddressLookupDto> taluks;

  @JsonInclude(JsonInclude.Include.NON_NULL)
  private List<KeralaAddressLookupDto> villages;

  /**
   * Local body types linked to the pin code in the post office's district, each with its
   * localBodies. Returned only by the pin code lookup. The source data has one pin code per village,
   * so these are suggestions: the list can be empty or miss the right local body.
   */
  @JsonInclude(JsonInclude.Include.NON_NULL)
  private List<KeralaAddressLookupDto> localBodyTypes;

  /** Local bodies of the type. Returned only for the entries of localBodyTypes. */
  @JsonInclude(JsonInclude.Include.NON_NULL)
  private List<KeralaAddressLookupDto> localBodies;

  /** Primary code for this entry (district_code, local_body_code, taluk_code, etc.). */
  private String code;

  /** Display name. */
  private String name;

  /**
   * Secondary code: LGD code for local bodies, ward number for wards.
   * Null for entries that have no secondary code.
   */
  private String subCode;

  /** Pin code — populated only for post office entries. */
  private String pinCode;
}
