package in.gov.kfon.dmdm.repository;

import in.gov.kfon.dmdm.model.DistributorType;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DistributorTypeRepository extends JpaRepository<DistributorType, UUID> {

  List<DistributorType> findByIsActiveTrueOrderByDisplayOrderAsc();
}
