package com.nttdata.bootcamp.customer.cache;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.nttdata.bootcamp.customer.dto.CustomerResponse;
import java.time.Duration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.redis.core.ReactiveRedisTemplate;
import org.springframework.data.redis.core.ReactiveValueOperations;
import reactor.core.publisher.Mono;

class CustomerCacheTest {

  private ReactiveRedisTemplate<String, CustomerResponse> template;
  private ReactiveValueOperations<String, CustomerResponse> ops;
  private CustomerCache cache;
  private final CustomerResponse ana = CustomerResponse.builder().id("c1").name("Ana").build();

  @BeforeEach
  @SuppressWarnings("unchecked")
  void setUp() {
    template = mock(ReactiveRedisTemplate.class);
    ops = mock(ReactiveValueOperations.class);
    when(template.opsForValue()).thenReturn(ops);
    cache = new CustomerCache(template, Duration.ofMinutes(10));
  }

  @Test
  void getReturnsCachedCustomer() {
    when(ops.get("customer:c1")).thenReturn(Mono.just(ana));
    cache.get("c1").test().assertValue(c -> "c1".equals(c.getId()));
  }

  @Test
  void getIsEmptyWhenRedisFails() {
    when(ops.get(anyString())).thenReturn(Mono.error(new IllegalStateException("redis down")));
    cache.get("c1").test().assertNoErrors().assertNoValues().assertComplete();
  }

  @Test
  void putAndEvictNeverFail() {
    when(ops.set(eq("customer:c1"), any(CustomerResponse.class), any(Duration.class)))
        .thenReturn(Mono.error(new IllegalStateException("redis down")));
    when(template.delete("customer:c1")).thenReturn(Mono.just(1L));

    cache.put(ana).test().assertComplete();
    cache.evict("c1").test().assertComplete();
  }
}
