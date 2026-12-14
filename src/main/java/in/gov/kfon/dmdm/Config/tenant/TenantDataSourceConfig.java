package in.gov.kfon.dmdm.Config.tenant;

import com.zaxxer.hikari.HikariDataSource;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.jdbc.DataSourceProperties;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.util.StringUtils;

/**
 * Builds the default database from {@code spring.datasource} (as Spring Boot would) and puts it
 * behind a {@link TenantRoutingDataSource} together with any {@code app.tenant-datasources}.
 */
@Slf4j
@Configuration
@EnableConfigurationProperties(TenantDataSourceProperties.class)
public class TenantDataSourceConfig {

  @Bean
  @ConfigurationProperties("spring.datasource.hikari")
  public HikariDataSource defaultDataSource(DataSourceProperties properties) {
    return properties.initializeDataSourceBuilder().type(HikariDataSource.class).build();
  }

  @Bean
  @Primary
  public TenantRoutingDataSource dataSource(
      HikariDataSource defaultDataSource,
      DataSourceProperties properties,
      TenantDataSourceProperties tenantProperties) {
    Map<String, HikariDataSource> tenantDataSources = new HashMap<>();
    tenantProperties
        .getTenantDatasources()
        .forEach(
            (tenant, db) -> {
              if (db == null || !StringUtils.hasText(db.getUrl())) return;
              String key = tenant.trim().toUpperCase(Locale.ROOT);
              HikariDataSource ds = new HikariDataSource();
              ds.setDriverClassName(properties.determineDriverClassName());
              ds.setJdbcUrl(db.getUrl());
              ds.setUsername(db.getUsername());
              ds.setPassword(db.getPassword());
              ds.setMaximumPoolSize(defaultDataSource.getMaximumPoolSize());
              ds.setMinimumIdle(defaultDataSource.getMinimumIdle());
              ds.setIdleTimeout(defaultDataSource.getIdleTimeout());
              ds.setPoolName("HikariPool-" + key);
              tenantDataSources.put(key, ds);
              log.info("Tenant {} uses its own database", key);
            });

    TenantRoutingDataSource routing = new TenantRoutingDataSource(tenantDataSources);
    routing.setTargetDataSources(new HashMap<Object, Object>(tenantDataSources));
    routing.setDefaultTargetDataSource(defaultDataSource);
    routing.afterPropertiesSet();
    return routing;
  }
}
