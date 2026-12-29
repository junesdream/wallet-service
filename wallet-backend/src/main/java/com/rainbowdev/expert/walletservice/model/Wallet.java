package com.rainbowdev.expert.walletservice.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Entity
@Data
@NoArgsConstructor
public class Wallet {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Username of the owner. Only this user may see or change the wallet.
    @Column(nullable = false)
    private String ownerName;

    @Column(nullable = false)
    private BigDecimal balance;

    private String currency;

    // Optimistic locking: two parallel withdrawals cannot both succeed on the same balance.
    @Version
    @JsonIgnore
    private Long version;
}
