package com.nttdata.bootcamp.customer.dto;

import com.nttdata.bootcamp.customer.model.CustomerProfile;
import com.nttdata.bootcamp.customer.model.CustomerType;
import com.nttdata.bootcamp.customer.model.DocumentType;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Cliente devuelto por la API. */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CustomerResponse {

  private String id;
  private DocumentType documentType;
  private String documentNumber;
  private String name;
  private CustomerType type;
  private CustomerProfile profile;
  private String email;
  private String phone;
  private LocalDateTime createdAt;
}
