package in.gov.kfon.dmdm.repository;

import in.gov.kfon.dmdm.model.IspMaster;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface IspMasterRepository extends JpaRepository<IspMaster, UUID> {

  List<IspMaster> findByIsActiveTrueOrderByDisplayOrderAsc();
}
