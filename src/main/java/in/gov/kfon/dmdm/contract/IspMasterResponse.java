package in.gov.kfon.dmdm.contract;

import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class IspMasterResponse {
  private UUID id;
  private String code;
  private String name;
  private String brandName;
  private String ownershipType;
  private String serviceType;
  private String headquartersCity;
  private String headquartersState;
  private String website;
  private Integer displayOrder;
  private Boolean isActive;
}
