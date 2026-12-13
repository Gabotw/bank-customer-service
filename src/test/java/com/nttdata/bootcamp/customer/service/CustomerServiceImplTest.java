package com.nttdata.bootcamp.customer.service;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.nttdata.bootcamp.customer.cache.CustomerCache;
import com.nttdata.bootcamp.customer.dto.CustomerRequest;
import com.nttdata.bootcamp.customer.dto.CustomerResponse;
import com.nttdata.bootcamp.customer.exception.BusinessRuleException;
import com.nttdata.bootcamp.customer.exception.ResourceNotFoundException;
import com.nttdata.bootcamp.customer.model.Customer;
import com.nttdata.bootcamp.customer.model.CustomerProfile;
import com.nttdata.bootcamp.customer.model.CustomerType;
import com.nttdata.bootcamp.customer.model.DocumentType;
import com.nttdata.bootcamp.customer.repository.CustomerRepository;
import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.Maybe;
import io.reactivex.rxjava3.core.Single;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CustomerServiceImplTest {

  @Mock private CustomerRepository repository;
  @Mock private CustomerCache cache;
  @InjectMocks private CustomerServiceImpl service;

  @BeforeEach
  void setUpCache() {
    lenient().when(cache.get(org.mockito.ArgumentMatchers.anyString())).thenReturn(Maybe.empty());
    lenient().when(cache.put(any(CustomerResponse.class))).thenReturn(Completable.complete());
    lenient().when(cache.evict(org.mockito.ArgumentMatchers.anyString()))
        .thenReturn(Completable.complete());
  }

  @Test
  void findByIdReturnsCachedCustomerWithoutQueryingMongo() {
    when(cache.get("c1"))
        .thenReturn(Maybe.just(CustomerResponse.builder().id("c1").name("Ana").build()));

    service.findById("c1").test().assertValue(c -> "Ana".equals(c.getName()));
    verify(repository, never()).findById(org.mockito.ArgumentMatchers.anyString());
  }

  @Test
  void findByIdLoadsFromMongoAndStoresInCache() {
    when(repository.findById("c1")).thenReturn(Maybe.just(existing()));

    service.findById("c1").test().assertValue(c -> "c1".equals(c.getId()));
    verify(cache).put(any(CustomerResponse.class));
  }

  private CustomerRequest personal(CustomerProfile profile) {
    return CustomerRequest.builder()
        .documentType(DocumentType.DNI)
        .documentNumber("12345678")
        .name("Ana Peru")
        .type(CustomerType.PERSONAL)
        .profile(profile)
        .email("ana@mail.com")
        .build();
  }

  private Customer existing() {
    return Customer.builder()
        .id("c1")
        .documentType(DocumentType.DNI)
        .documentNumber("12345678")
        .name("Ana Peru")
        .type(CustomerType.PERSONAL)
        .profile(CustomerProfile.STANDARD)
        .build();
  }

  private void saveReturnsArgument() {
    when(repository.save(any(Customer.class)))
        .thenAnswer(inv -> Single.just(inv.getArgument(0, Customer.class)));
  }

  @Test
  void createPersonalCustomerWithDefaultProfile() {
    when(repository.existsByDocumentNumber("12345678")).thenReturn(Single.just(false));
    saveReturnsArgument();

    service.create(personal(null))
        .test()
        .assertValue(c -> c.getProfile() == CustomerProfile.STANDARD && c.getCreatedAt() != null)
        .assertComplete();
  }

  @Test
  void createFailsWhenDocumentAlreadyExists() {
    when(repository.existsByDocumentNumber("12345678")).thenReturn(Single.just(true));

    service.create(personal(CustomerProfile.VIP)).test().assertError(BusinessRuleException.class);
    verify(repository, never()).save(any(Customer.class));
  }

  @Test
  void createFailsWhenProfileDoesNotMatchType() {
    service.create(personal(CustomerProfile.PYME)).test().assertError(BusinessRuleException.class);
  }

  @Test
  void createFailsWhenBusinessCustomerHasNoRuc() {
    CustomerRequest request = personal(CustomerProfile.STANDARD);
    request.setType(CustomerType.BUSINESS);

    service.create(request).test().assertError(BusinessRuleException.class);
  }

  @Test
  void createFailsWhenPersonalCustomerUsesRuc() {
    CustomerRequest request = personal(CustomerProfile.STANDARD);
    request.setDocumentType(DocumentType.RUC);

    service.create(request).test().assertError(BusinessRuleException.class);
  }

  @Test
  void findAllReturnsEveryCustomer() {
    when(repository.findAll()).thenReturn(Flowable.just(existing(), existing()));

    service.findAll().test().assertValueCount(2).assertComplete();
  }

  @Test
  void findByIdFailsWhenNotFound() {
    when(repository.findById("x")).thenReturn(Maybe.empty());

    service.findById("x").test().assertError(ResourceNotFoundException.class);
  }

  @Test
  void findByDocumentNumberReturnsCustomer() {
    when(repository.findByDocumentNumber("12345678")).thenReturn(Maybe.just(existing()));

    service.findByDocumentNumber("12345678").test().assertValue(c -> "c1".equals(c.getId()));
  }

  @Test
  void findByDocumentNumberFailsWhenNotFound() {
    when(repository.findByDocumentNumber("000")).thenReturn(Maybe.empty());

    service.findByDocumentNumber("000").test().assertError(ResourceNotFoundException.class);
  }

  @Test
  void updateKeepsSameDocument() {
    when(repository.findById("c1")).thenReturn(Maybe.just(existing()));
    saveReturnsArgument();

    service.update("c1", personal(CustomerProfile.VIP))
        .test()
        .assertValue(c -> c.getProfile() == CustomerProfile.VIP);
  }

  @Test
  void updateFailsWhenNewDocumentBelongsToAnotherCustomer() {
    when(repository.findById("c1")).thenReturn(Maybe.just(existing()));
    when(repository.existsByDocumentNumber("99999999")).thenReturn(Single.just(true));
    CustomerRequest request = personal(CustomerProfile.STANDARD);
    request.setDocumentNumber("99999999");

    service.update("c1", request).test().assertError(BusinessRuleException.class);
  }

  @Test
  void updateAcceptsNewFreeDocument() {
    when(repository.findById("c1")).thenReturn(Maybe.just(existing()));
    when(repository.existsByDocumentNumber("99999999")).thenReturn(Single.just(false));
    saveReturnsArgument();
    CustomerRequest request = personal(CustomerProfile.STANDARD);
    request.setDocumentNumber("99999999");

    service.update("c1", request).test().assertValue(c -> "99999999".equals(c.getDocumentNumber()));
  }

  @Test
  void deleteRemovesExistingCustomer() {
    Customer customer = existing();
    when(repository.findById("c1")).thenReturn(Maybe.just(customer));
    when(repository.delete(customer)).thenReturn(Completable.complete());

    service.delete("c1").test().assertComplete();
  }

  @Test
  void deleteFailsWhenNotFound() {
    when(repository.findById("x")).thenReturn(Maybe.empty());

    service.delete("x").test().assertError(ResourceNotFoundException.class);
  }
}
