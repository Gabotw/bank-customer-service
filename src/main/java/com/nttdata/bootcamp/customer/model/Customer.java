package com.nttdata.bootcamp.customer.model;

import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

/** Cliente del banco (colección customers). */
@Document("customers")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Customer {

  @Id private String id;
  private DocumentType documentType;

  @Indexed(unique = true)
  private String documentNumber;

  private String name;
  private CustomerType type;
  private CustomerProfile profile;
  private String email;
  private String phone;
  private LocalDateTime createdAt;
}
