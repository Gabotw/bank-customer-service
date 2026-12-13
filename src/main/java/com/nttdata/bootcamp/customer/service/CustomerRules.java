package com.nttdata.bootcamp.customer.service;

import com.nttdata.bootcamp.customer.dto.CustomerRequest;
import com.nttdata.bootcamp.customer.exception.BusinessRuleException;
import com.nttdata.bootcamp.customer.model.CustomerProfile;
import com.nttdata.bootcamp.customer.model.CustomerType;
import com.nttdata.bootcamp.customer.model.DocumentType;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/** Reglas de negocio de clientes: compatibilidad entre tipo, perfil y documento. */
public final class CustomerRules {

  private static final Map<CustomerType, Set<CustomerProfile>> ALLOWED_PROFILES =
      Map.of(
          CustomerType.PERSONAL, Set.of(CustomerProfile.STANDARD, CustomerProfile.VIP),
          CustomerType.BUSINESS, Set.of(CustomerProfile.STANDARD, CustomerProfile.PYME));

  private CustomerRules() {}

  /** Valida el request y lanza BusinessRuleException si alguna regla no se cumple. */
  public static void validate(CustomerRequest request) {
    CustomerProfile profile =
        Optional.ofNullable(request.getProfile()).orElse(CustomerProfile.STANDARD);
    if (!ALLOWED_PROFILES.get(request.getType()).contains(profile)) {
      throw new BusinessRuleException(
          "El perfil " + profile + " no aplica a un cliente " + request.getType());
    }
    boolean isRuc = request.getDocumentType() == DocumentType.RUC;
    if (request.getType() == CustomerType.BUSINESS && !isRuc) {
      throw new BusinessRuleException("Un cliente empresarial debe registrarse con RUC");
    }
    if (request.getType() == CustomerType.PERSONAL && isRuc) {
      throw new BusinessRuleException("Un cliente personal no puede registrarse con RUC");
    }
  }
}
