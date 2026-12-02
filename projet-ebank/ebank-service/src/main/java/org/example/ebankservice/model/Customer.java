package org.example.ebankservice.model;

import jakarta.persistence.Transient;
import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder

public class Customer {
    private Long id ;
    private String name ;
    private String email ;
    private Long customerId ;
    @Transient
    private Customer customer ;
}
