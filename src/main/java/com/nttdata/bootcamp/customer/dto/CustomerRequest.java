package com.nttdata.bootcamp.customer.dto;

import com.nttdata.bootcamp.customer.model.CustomerProfile;
import com.nttdata.bootcamp.customer.model.CustomerType;
import com.nttdata.bootcamp.customer.model.DocumentType;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Datos para registrar o actualizar un cliente. */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CustomerRequest {

  @NotNull private DocumentType documentType;
  @NotBlank private String documentNumber;
  @NotBlank private String name;
  @NotNull private CustomerType type;

  /** Si no se envía, se asume STANDARD. */
  private CustomerProfile profile;

  @Email private String email;
  private String phone;
}
