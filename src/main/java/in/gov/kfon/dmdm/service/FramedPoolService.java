package in.gov.kfon.dmdm.service;

import in.gov.kfon.dmdm.contract.FramedPoolResponse;
import java.util.List;

public interface FramedPoolService {

  List<FramedPoolResponse> activePools();
}
