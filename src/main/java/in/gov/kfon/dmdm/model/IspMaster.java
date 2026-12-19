package in.gov.kfon.dmdm.model;

import jakarta.persistence.*;
import java.util.UUID;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "isp_master")
public class IspMaster extends Auditor {

  @Id
  @GeneratedValue(strategy = GenerationType.UUID)
  @Column(name = "id", nullable = false)
  private UUID id;

  @Column(name = "code", nullable = false, unique = true)
  private String code;

  @Column(name = "name", nullable = false)
  private String name;

  @Column(name = "brand_name")
  private String brandName;

  @Column(name = "ownership_type")
  private String ownershipType;

  @Column(name = "service_type")
  private String serviceType;

  @Column(name = "headquarters_city")
  private String headquartersCity;

  @Column(name = "headquarters_state")
  private String headquartersState;

  @Column(name = "website")
  private String website;

  @Column(name = "display_order")
  private Integer displayOrder;

  @Column(name = "is_active")
  private Boolean isActive;
}
