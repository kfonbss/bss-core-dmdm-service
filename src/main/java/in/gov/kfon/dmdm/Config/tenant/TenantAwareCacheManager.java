package in.gov.kfon.dmdm.Config.tenant;

import java.util.Collection;
import java.util.concurrent.Callable;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;

/**
 * Keeps cached data of a tenant that has its own database apart from the default database's.
 *
 * <p>Keys of requests routed to a tenant database get a {@code "<TENANT>|"} prefix; all other keys
 * are unchanged, so the default database's cache entries stay exactly as before.
 */
public class TenantAwareCacheManager implements CacheManager {

  private final CacheManager delegate;
  private final TenantRoutingDataSource routing;
  private final ConcurrentMap<String, Cache> caches = new ConcurrentHashMap<>();

  public TenantAwareCacheManager(CacheManager delegate, TenantRoutingDataSource routing) {
    this.delegate = delegate;
    this.routing = routing;
  }

  @Override
  public Cache getCache(String name) {
    Cache cache = delegate.getCache(name);
    if (cache == null) return null;
    return caches.computeIfAbsent(name, n -> new TenantAwareCache(cache, routing));
  }

  @Override
  public Collection<String> getCacheNames() {
    return delegate.getCacheNames();
  }

  static final class TenantAwareCache implements Cache {

    private final Cache delegate;
    private final TenantRoutingDataSource routing;

    TenantAwareCache(Cache delegate, TenantRoutingDataSource routing) {
      this.delegate = delegate;
      this.routing = routing;
    }

    private Object key(Object key) {
      String tenant = routing.currentRouteKey();
      return tenant == null ? key : tenant + "|" + key;
    }

    @Override
    public String getName() {
      return delegate.getName();
    }

    @Override
    public Object getNativeCache() {
      return delegate.getNativeCache();
    }

    @Override
    public ValueWrapper get(Object key) {
      return delegate.get(key(key));
    }

    @Override
    public <T> T get(Object key, Class<T> type) {
      return delegate.get(key(key), type);
    }

    @Override
    public <T> T get(Object key, Callable<T> valueLoader) {
      return delegate.get(key(key), valueLoader);
    }

    @Override
    public void put(Object key, Object value) {
      delegate.put(key(key), value);
    }

    @Override
    public ValueWrapper putIfAbsent(Object key, Object value) {
      return delegate.putIfAbsent(key(key), value);
    }

    @Override
    public void evict(Object key) {
      delegate.evict(key(key));
    }

    @Override
    public boolean evictIfPresent(Object key) {
      return delegate.evictIfPresent(key(key));
    }

    /** Clears the whole cache, for every tenant. */
    @Override
    public void clear() {
      delegate.clear();
    }

    @Override
    public boolean invalidate() {
      return delegate.invalidate();
    }
  }
}
