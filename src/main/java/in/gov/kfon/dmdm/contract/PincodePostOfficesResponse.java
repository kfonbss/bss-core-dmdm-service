package in.gov.kfon.dmdm.contract;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Post offices of one pincode, for the multi-pincode post office lookup. */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PincodePostOfficesResponse {
  private String pincode;
  private List<CommonLookUp> postOffices;
}
