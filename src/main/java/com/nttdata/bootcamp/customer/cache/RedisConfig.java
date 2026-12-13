package com.nttdata.bootcamp.customer.cache;

import com.nttdata.bootcamp.customer.dto.CustomerResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.ReactiveRedisConnectionFactory;
import org.springframework.data.redis.core.ReactiveRedisTemplate;
import org.springframework.data.redis.serializer.Jackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext;
import org.springframework.data.redis.serializer.StringRedisSerializer;

/** Plantilla reactiva de Redis que guarda clientes como JSON. */
@Configuration
public class RedisConfig {

  /** Usa el ObjectMapper de Spring (soporta fechas de Java 8+). */
  @Bean
  public ReactiveRedisTemplate<String, CustomerResponse> customerRedisTemplate(
      ReactiveRedisConnectionFactory factory, ObjectMapper objectMapper) {
    Jackson2JsonRedisSerializer<CustomerResponse> valueSerializer =
        new Jackson2JsonRedisSerializer<>(objectMapper, CustomerResponse.class);
    RedisSerializationContext<String, CustomerResponse> context =
        RedisSerializationContext.<String, CustomerResponse>newSerializationContext(
                new StringRedisSerializer())
            .value(valueSerializer)
            .build();
    return new ReactiveRedisTemplate<>(factory, context);
  }
}
