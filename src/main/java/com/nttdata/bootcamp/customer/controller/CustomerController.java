package com.nttdata.bootcamp.customer.controller;

import com.nttdata.bootcamp.customer.dto.CustomerRequest;
import com.nttdata.bootcamp.customer.dto.CustomerResponse;
import com.nttdata.bootcamp.customer.service.CustomerService;
import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.Single;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** Endpoints REST reactivos (RxJava) de clientes. */
@RestController
@RequestMapping("/api/v1/customers")
@RequiredArgsConstructor
public class CustomerController {

  private final CustomerService service;

  /** Lista todos los clientes. */
  @GetMapping
  public Flowable<CustomerResponse> findAll() {
    return service.findAll();
  }

  /** Obtiene un cliente por id. */
  @GetMapping("/{id}")
  public Single<CustomerResponse> findById(@PathVariable String id) {
    return service.findById(id);
  }

  /** Obtiene un cliente por número de documento. */
  @GetMapping("/document/{documentNumber}")
  public Single<CustomerResponse> findByDocument(@PathVariable String documentNumber) {
    return service.findByDocumentNumber(documentNumber);
  }

  /** Registra un cliente. */
  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  public Single<CustomerResponse> create(@Valid @RequestBody CustomerRequest request) {
    return service.create(request);
  }

  /** Actualiza un cliente. */
  @PutMapping("/{id}")
  public Single<CustomerResponse> update(
      @PathVariable String id, @Valid @RequestBody CustomerRequest request) {
    return service.update(id, request);
  }

  /** Elimina un cliente. */
  @DeleteMapping("/{id}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public Completable delete(@PathVariable String id) {
    return service.delete(id);
  }
}
