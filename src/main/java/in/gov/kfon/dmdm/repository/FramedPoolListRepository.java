package in.gov.kfon.dmdm.repository;

import in.gov.kfon.dmdm.model.FramedPoolList;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FramedPoolListRepository extends JpaRepository<FramedPoolList, UUID> {

  List<FramedPoolList> findByIsActiveOrderByFramedPoolAsc(Integer isActive);
}
