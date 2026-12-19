package in.gov.kfon.dmdm.service;

import in.gov.kfon.dmdm.contract.IspMasterResponse;
import java.util.List;
import java.util.UUID;

public interface IspMasterService {

  List<IspMasterResponse> fetchAll();

  IspMasterResponse fetchById(UUID id);
}
