package in.gov.kfon.dmdm.Config.tenant;

import java.util.HashMap;
import java.util.Map;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Optional per-tenant databases ({@code app.tenant-datasources.<TENANT>.url/username/password}).
 *
 * <p>A tenant listed here with a non-blank url gets its own database; every other tenant, and any
 * request without a tenant, keeps using {@code spring.datasource}. With nothing configured the
 * service behaves exactly as with a single database.
 */
@Getter
@Setter
@ConfigurationProperties(prefix = "app")
public class TenantDataSourceProperties {

  private Map<String, Db> tenantDatasources = new HashMap<>();

  @Getter
  @Setter
  public static class Db {
    private String url;
    private String username;
    private String password;
  }
}
