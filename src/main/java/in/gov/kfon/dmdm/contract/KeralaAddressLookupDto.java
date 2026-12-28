package in.gov.kfon.dmdm.contract;

import com.fasterxml.jackson.annotation.JsonInclude;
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

  /** LGD state code ("32" for Kerala). Returned only for districts, left out of other responses. */
  @JsonInclude(JsonInclude.Include.NON_NULL)
  private String stateCode;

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
