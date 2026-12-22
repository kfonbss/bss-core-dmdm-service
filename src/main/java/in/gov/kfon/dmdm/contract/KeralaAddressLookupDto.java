package in.gov.kfon.dmdm.contract;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class KeralaAddressLookupDto {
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
