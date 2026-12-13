package com.nttdata.bootcamp.customer.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

import com.nttdata.bootcamp.customer.dto.CustomerRequest;
import com.nttdata.bootcamp.customer.dto.CustomerResponse;
import com.nttdata.bootcamp.customer.exception.BusinessRuleException;
import com.nttdata.bootcamp.customer.exception.ResourceNotFoundException;
import com.nttdata.bootcamp.customer.model.CustomerType;
import com.nttdata.bootcamp.customer.model.DocumentType;
import com.nttdata.bootcamp.customer.service.CustomerService;
import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.Single;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.WebFluxTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.reactive.server.WebTestClient;

@WebFluxTest(CustomerController.class)
class CustomerControllerTest {

  @Autowired private WebTestClient web;
  @MockBean private CustomerService service;

  private final CustomerResponse ana =
      CustomerResponse.builder().id("c1").name("Ana Peru").type(CustomerType.PERSONAL).build();

  private CustomerRequest validRequest() {
    return CustomerRequest.builder()
        .documentType(DocumentType.DNI)
        .documentNumber("12345678")
        .name("Ana Peru")
        .type(CustomerType.PERSONAL)
        .build();
  }

  @Test
  void listReturns200() {
    when(service.findAll()).thenReturn(Flowable.just(ana));

    web.get().uri("/api/v1/customers").exchange()
        .expectStatus().isOk()
        .expectBody().jsonPath("$[0].id").isEqualTo("c1");
  }

  @Test
  void findByIdReturns404WhenMissing() {
    when(service.findById("x")).thenReturn(Single.error(new ResourceNotFoundException("no")));

    web.get().uri("/api/v1/customers/x").exchange()
        .expectStatus().isNotFound()
        .expectBody().jsonPath("$.code").isEqualTo("NOT_FOUND");
  }

  @Test
  void findByDocumentReturns200() {
    when(service.findByDocumentNumber("12345678")).thenReturn(Single.just(ana));

    web.get().uri("/api/v1/customers/document/12345678").exchange().expectStatus().isOk();
  }

  @Test
  void createReturns201() {
    when(service.create(any(CustomerRequest.class))).thenReturn(Single.just(ana));

    web.post().uri("/api/v1/customers").bodyValue(validRequest()).exchange()
        .expectStatus().isCreated()
        .expectBody().jsonPath("$.name").isEqualTo("Ana Peru");
  }

  @Test
  void createReturns400WhenBodyIsInvalid() {
    web.post().uri("/api/v1/customers").bodyValue(new CustomerRequest()).exchange()
        .expectStatus().isBadRequest()
        .expectBody().jsonPath("$.code").isEqualTo("VALIDATION_ERROR");
  }

  @Test
  void createReturns422OnBusinessRule() {
    when(service.create(any(CustomerRequest.class)))
        .thenReturn(Single.error(new BusinessRuleException("duplicado")));

    web.post().uri("/api/v1/customers").bodyValue(validRequest()).exchange()
        .expectStatus().isEqualTo(422);
  }

  @Test
  void updateReturns200() {
    when(service.update(eq("c1"), any(CustomerRequest.class))).thenReturn(Single.just(ana));

    web.put().uri("/api/v1/customers/c1").bodyValue(validRequest()).exchange()
        .expectStatus().isOk();
  }

  @Test
  void deleteReturns204() {
    when(service.delete("c1")).thenReturn(Completable.complete());

    web.delete().uri("/api/v1/customers/c1").exchange().expectStatus().isNoContent();
  }

  @Test
  void unexpectedErrorReturns500() {
    when(service.findAll()).thenReturn(Flowable.error(new IllegalStateException("boom")));

    web.get().uri("/api/v1/customers").exchange().expectStatus().is5xxServerError();
  }
}
