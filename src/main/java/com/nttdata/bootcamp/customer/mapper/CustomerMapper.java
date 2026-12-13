package com.nttdata.bootcamp.customer.mapper;

import com.nttdata.bootcamp.customer.dto.CustomerRequest;
import com.nttdata.bootcamp.customer.dto.CustomerResponse;
import com.nttdata.bootcamp.customer.model.Customer;
import com.nttdata.bootcamp.customer.model.CustomerProfile;
import java.time.LocalDateTime;
import java.util.Optional;

/** Convierte entre la entidad Customer y sus DTO. */
public final class CustomerMapper {

  private CustomerMapper() {}

  /** Crea una entidad nueva a partir del request. */
  public static Customer toEntity(CustomerRequest request) {
    return Customer.builder()
        .documentType(request.getDocumentType())
        .documentNumber(request.getDocumentNumber())
        .name(request.getName())
        .type(request.getType())
        .profile(profileOrDefault(request))
        .email(request.getEmail())
        .phone(request.getPhone())
        .createdAt(LocalDateTime.now())
        .build();
  }

  /** Copia los datos del request sobre una entidad existente. */
  public static Customer merge(Customer current, CustomerRequest request) {
    current.setDocumentType(request.getDocumentType());
    current.setDocumentNumber(request.getDocumentNumber());
    current.setName(request.getName());
    current.setType(request.getType());
    current.setProfile(profileOrDefault(request));
    current.setEmail(request.getEmail());
    current.setPhone(request.getPhone());
    return current;
  }

  /** Convierte la entidad en la respuesta de la API. */
  public static CustomerResponse toResponse(Customer customer) {
    return CustomerResponse.builder()
        .id(customer.getId())
        .documentType(customer.getDocumentType())
        .documentNumber(customer.getDocumentNumber())
        .name(customer.getName())
        .type(customer.getType())
        .profile(customer.getProfile())
        .email(customer.getEmail())
        .phone(customer.getPhone())
        .createdAt(customer.getCreatedAt())
        .build();
  }

  private static CustomerProfile profileOrDefault(CustomerRequest request) {
    return Optional.ofNullable(request.getProfile()).orElse(CustomerProfile.STANDARD);
  }
}
