package in.gov.kfon.dmdm.model;

import jakarta.persistence.*;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "pop_master")
@Data
@EqualsAndHashCode(callSuper = false)
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PopMaster extends Auditor {

  @Id
  @Column(name = "id", nullable = false)
  private UUID id;

  @Column(name = "master_id", updatable = false)
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Integer masterId;

  @Column(name = "popname", length = 256)
  private String popname;

  @Column(name = "district", length = 100)
  private String district;

  /** district.district_id of the district named in {@link #district}. */
  @Column(name = "district_id")
  private UUID districtId;

  @Column(name = "poptype", length = 50)
  private String poptype;

  @Column(name = "popid", length = 100)
  private String popid;

  @Column(name = "code", length = 50)
  private String code;

  @Column(name = "name", length = 256)
  private String name;

  @Column(name = "name_in_local", length = 256)
  private String nameInLocal;

  @Column(name = "is_active")
  private Boolean isActive = true;
}
