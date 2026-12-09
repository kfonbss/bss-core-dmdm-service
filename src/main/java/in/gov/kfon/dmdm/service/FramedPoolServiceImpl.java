package in.gov.kfon.dmdm.service;

import in.gov.kfon.dmdm.contract.FramedPoolResponse;
import in.gov.kfon.dmdm.repository.FramedPoolListRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class FramedPoolServiceImpl implements FramedPoolService {

  private static final int ACTIVE = 1;

  private final FramedPoolListRepository repository;

  @Override
  @Transactional(readOnly = true)
  public List<FramedPoolResponse> activePools() {
    return repository.findByIsActiveOrderByFramedPoolAsc(ACTIVE).stream()
        .map(p -> new FramedPoolResponse(p.getFramedPoolListId(), p.getFramedPool()))
        .toList();
  }
}
