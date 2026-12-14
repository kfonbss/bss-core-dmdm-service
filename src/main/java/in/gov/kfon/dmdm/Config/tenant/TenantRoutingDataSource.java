package in.gov.kfon.dmdm.Config.tenant;

import com.zaxxer.hikari.HikariDataSource;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import org.springframework.beans.factory.DisposableBean;
import org.springframework.jdbc.datasource.lookup.AbstractRoutingDataSource;

/**
 * Sends a request to its tenant's own database when one is configured, otherwise to the default
 * ({@code spring.datasource}) database. The tenant comes from {@link TenantContext}.
 */
public class TenantRoutingDataSource extends AbstractRoutingDataSource implements DisposableBean {

  private final Map<String, HikariDataSource> tenantDataSources;

  public TenantRoutingDataSource(Map<String, HikariDataSource> tenantDataSources) {
    this.tenantDataSources = Map.copyOf(tenantDataSources);
  }

  /** Upper-cased tenant ids that have their own database. */
  public Set<String> routedTenants() {
    return tenantDataSources.keySet();
  }

  /**
   * @return the current request's tenant id when it has its own database, else {@code null}
   *     (default database)
   */
  public String currentRouteKey() {
    String tenantId = TenantContext.getTenantId();
    if (tenantId == null || tenantId.isBlank()) return null;
    String key = tenantId.trim().toUpperCase(Locale.ROOT);
    return tenantDataSources.containsKey(key) ? key : null;
  }

  @Override
  protected Object determineCurrentLookupKey() {
    return currentRouteKey();
  }

  @Override
  public void destroy() {
    tenantDataSources.values().forEach(HikariDataSource::close);
  }
}
