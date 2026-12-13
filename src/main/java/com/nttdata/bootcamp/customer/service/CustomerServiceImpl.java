package com.nttdata.bootcamp.customer.service;

import com.nttdata.bootcamp.customer.cache.CustomerCache;
import com.nttdata.bootcamp.customer.dto.CustomerRequest;
import com.nttdata.bootcamp.customer.dto.CustomerResponse;
import com.nttdata.bootcamp.customer.exception.BusinessRuleException;
import com.nttdata.bootcamp.customer.exception.ResourceNotFoundException;
import com.nttdata.bootcamp.customer.mapper.CustomerMapper;
import com.nttdata.bootcamp.customer.model.Customer;
import com.nttdata.bootcamp.customer.repository.CustomerRepository;
import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.Single;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/** Implementación reactiva (RxJava 3) de la gestión de clientes. */
@Slf4j
@Service
@RequiredArgsConstructor
public class CustomerServiceImpl implements CustomerService {

  private final CustomerRepository repository;
  private final CustomerCache cache;

  @Override
  public Flowable<CustomerResponse> findAll() {
    return repository.findAll().map(CustomerMapper::toResponse);
  }

  /** Cache-aside: primero Redis; si no está, MongoDB y se guarda en caché. */
  @Override
  public Single<CustomerResponse> findById(String id) {
    return cache
        .get(id)
        .switchIfEmpty(
            Single.defer(
                () ->
                    findEntity(id)
                        .map(CustomerMapper::toResponse)
                        .flatMap(response -> cache.put(response).andThen(Single.just(response)))));
  }

  @Override
  public Single<CustomerResponse> findByDocumentNumber(String documentNumber) {
    return repository
        .findByDocumentNumber(documentNumber)
        .switchIfEmpty(
            Single.error(
                new ResourceNotFoundException("No existe cliente con documento " + documentNumber)))
        .map(CustomerMapper::toResponse);
  }

  @Override
  public Single<CustomerResponse> create(CustomerRequest request) {
    return Completable.fromAction(() -> CustomerRules.validate(request))
        .andThen(Single.defer(() -> repository.existsByDocumentNumber(request.getDocumentNumber())))
        .flatMap(
            exists ->
                exists
                    ? Single.<Customer>error(
                        new BusinessRuleException(
                            "Ya existe un cliente con documento " + request.getDocumentNumber()))
                    : repository.save(CustomerMapper.toEntity(request)))
        .doOnSuccess(c -> log.info("Cliente creado id={} type={}", c.getId(), c.getType()))
        .map(CustomerMapper::toResponse);
  }

  @Override
  public Single<CustomerResponse> update(String id, CustomerRequest request) {
    return Completable.fromAction(() -> CustomerRules.validate(request))
        .andThen(Single.defer(() -> findEntity(id)))
        .flatMap(current -> ensureDocumentAvailable(current, request))
        .map(current -> CustomerMapper.merge(current, request))
        .flatMap(repository::save)
        .doOnSuccess(c -> log.info("Cliente actualizado id={}", c.getId()))
        .map(CustomerMapper::toResponse)
        .flatMap(response -> cache.put(response).andThen(Single.just(response)));
  }

  @Override
  public Completable delete(String id) {
    return findEntity(id)
        .flatMapCompletable(repository::delete)
        .andThen(Completable.defer(() -> cache.evict(id)))
        .doOnComplete(() -> log.info("Cliente eliminado id={}", id));
  }

  private Single<Customer> findEntity(String id) {
    return repository
        .findById(id)
        .switchIfEmpty(Single.error(new ResourceNotFoundException("No existe cliente " + id)));
  }

  /** Si el documento cambió, verifica que no lo use otro cliente. */
  private Single<Customer> ensureDocumentAvailable(Customer current, CustomerRequest request) {
    if (current.getDocumentNumber().equals(request.getDocumentNumber())) {
      return Single.just(current);
    }
    return repository
        .existsByDocumentNumber(request.getDocumentNumber())
        .flatMap(
            exists ->
                exists
                    ? Single.error(
                        new BusinessRuleException(
                            "Ya existe un cliente con documento " + request.getDocumentNumber()))
                    : Single.just(current));
  }
}
