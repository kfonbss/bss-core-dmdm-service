package in.gov.kfon.dmdm.Config.tenant;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Stores the request's {@code X-Tenant-ID} in {@link TenantContext} before any database work. Never
 * rejects a request: a missing or unknown tenant simply uses the default database.
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class TenantResolutionFilter extends OncePerRequestFilter {

  public static final String TENANT_HEADER = "X-Tenant-ID";

  @Override
  protected void doFilterInternal(
      HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
      throws ServletException, IOException {
    try {
      TenantContext.setTenantId(request.getHeader(TENANT_HEADER));
      filterChain.doFilter(request, response);
    } finally {
      TenantContext.clear();
    }
  }
}
