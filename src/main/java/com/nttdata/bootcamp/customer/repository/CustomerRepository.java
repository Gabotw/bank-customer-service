package com.nttdata.bootcamp.customer.repository;

import com.nttdata.bootcamp.customer.model.Customer;
import io.reactivex.rxjava3.core.Maybe;
import io.reactivex.rxjava3.core.Single;
import org.springframework.data.repository.reactive.RxJava3CrudRepository;
import org.springframework.stereotype.Repository;

/** Repositorio reactivo (RxJava 3) de clientes. Sin @Query: solo métodos derivados. */
@Repository
public interface CustomerRepository extends RxJava3CrudRepository<Customer, String> {

  /** Busca un cliente por su número de documento. */
  Maybe<Customer> findByDocumentNumber(String documentNumber);

  /** Indica si ya existe un cliente con ese número de documento. */
  Single<Boolean> existsByDocumentNumber(String documentNumber);
}
