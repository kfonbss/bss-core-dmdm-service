package in.gov.kfon.dmdm.contract;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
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
@JsonPropertyOrder({
  "id",
  "districtId",
  "stateCode",
  "talukId",
  "districtName",
  "code",
  "name",
  "subCode",
  "pinCode",
  "taluks",
  "villages",
  "localBodyTypes",
  "localBodies"
})
public class KeralaAddressLookupDto {
  private UUID id;

  private UUID districtId;

  @JsonInclude(JsonInclude.Include.NON_NULL)
  private String stateCode;

  @JsonInclude(JsonInclude.Include.NON_NULL)
  private UUID talukId;

  @JsonInclude(JsonInclude.Include.NON_NULL)
  private String districtName;

  @JsonInclude(JsonInclude.Include.NON_NULL)
  private List<KeralaAddressLookupDto> taluks;

  @JsonInclude(JsonInclude.Include.NON_NULL)
  private List<KeralaAddressLookupDto> villages;

  @JsonInclude(JsonInclude.Include.NON_NULL)
  private List<KeralaAddressLookupDto> localBodyTypes;

  @JsonInclude(JsonInclude.Include.NON_NULL)
  private List<KeralaAddressLookupDto> localBodies;

  private String code;

  private String name;

  private String subCode;

  private String pinCode;
}
