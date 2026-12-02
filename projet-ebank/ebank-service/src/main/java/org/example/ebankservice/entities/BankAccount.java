package org.example.ebankservice.entities;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.*;


import java.util.Date;
@Entity
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class BankAccount {

    @Id

    private String id ;
    private Date createdAt;
    private String type;
    private long customerId ;
    private double balance ;
}
