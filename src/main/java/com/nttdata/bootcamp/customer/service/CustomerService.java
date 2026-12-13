package com.nttdata.bootcamp.customer.service;

import com.nttdata.bootcamp.customer.dto.CustomerRequest;
import com.nttdata.bootcamp.customer.dto.CustomerResponse;
import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.Single;

/** Operaciones de negocio sobre clientes. */
public interface CustomerService {

  /** Lista todos los clientes. */
  Flowable<CustomerResponse> findAll();

  /** Obtiene un cliente por id; falla con 404 si no existe. */
  Single<CustomerResponse> findById(String id);

  /** Obtiene un cliente por número de documento; falla con 404 si no existe. */
  Single<CustomerResponse> findByDocumentNumber(String documentNumber);

  /** Registra un cliente nuevo validando las reglas de negocio. */
  Single<CustomerResponse> create(CustomerRequest request);

  /** Actualiza un cliente existente. */
  Single<CustomerResponse> update(String id, CustomerRequest request);

  /** Elimina un cliente. */
  Completable delete(String id);
}
