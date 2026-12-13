package com.nttdata.bootcamp.customer.cache;

import com.nttdata.bootcamp.customer.dto.CustomerResponse;
import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Maybe;
import java.time.Duration;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.ReactiveRedisTemplate;
import org.springframework.stereotype.Component;

/**
 * Caché Redis de clientes (patrón cache-aside).
 *
 * <p>Si Redis no está disponible, se registra un aviso y se continúa con MongoDB: la caché
 * acelera, pero nunca debe tumbar el servicio.
 */
@Slf4j
@Component
public class CustomerCache {

  private static final String PREFIX = "customer:";

  private final ReactiveRedisTemplate<String, CustomerResponse> template;
  private final Duration ttl;

  /** Crea la caché con el tiempo de vida externalizado en el config-server. */
  public CustomerCache(
      ReactiveRedisTemplate<String, CustomerResponse> template,
      @Value("${customer.cache.ttl}") Duration ttl) {
    this.template = template;
    this.ttl = ttl;
  }

  /** Busca un cliente en caché; vacío si no está o si Redis falla. */
  public Maybe<CustomerResponse> get(String id) {
    return Maybe.fromPublisher(template.opsForValue().get(PREFIX + id))
        .doOnSuccess(c -> log.debug("Cliente {} obtenido de caché", id))
        .onErrorResumeNext(
            ex -> {
              log.warn("Redis no disponible al leer {}: {}", id, ex.getMessage());
              return Maybe.empty();
            });
  }

  /** Guarda (o refresca) un cliente en caché. */
  public Completable put(CustomerResponse customer) {
    return Completable.fromPublisher(
            template.opsForValue().set(PREFIX + customer.getId(), customer, ttl))
        .doOnError(ex -> log.warn("Redis no disponible al escribir: {}", ex.getMessage()))
        .onErrorComplete();
  }

  /** Elimina un cliente de la caché. */
  public Completable evict(String id) {
    return Completable.fromPublisher(template.delete(PREFIX + id))
        .doOnError(ex -> log.warn("Redis no disponible al borrar: {}", ex.getMessage()))
        .onErrorComplete();
  }
}
