package in.gov.kfon.dmdm.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import java.util.UUID;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "framed_pool_list")
public class FramedPoolList {

  @Id
  @Column(name = "framed_pool_list_id", nullable = false, updatable = false)
  private UUID framedPoolListId;

  @Column(name = "id", insertable = false, updatable = false)
  private Integer id;

  @Column(name = "framed_pool")
  private String framedPool;

  @Column(name = "is_active")
  private Integer isActive;

  @Column(name = "create_date", insertable = false, updatable = false)
  private LocalDateTime createDate;

  @Column(name = "update_date", insertable = false, updatable = false)
  private LocalDateTime updateDate;
}
