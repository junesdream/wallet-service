package com.rainbowdev.expert.walletservice.repository;

import com.rainbowdev.expert.walletservice.model.Wallet;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface WalletRepository extends JpaRepository<Wallet, Long> {
    List<Wallet> findByOwnerName(String ownerName);
    Optional<Wallet> findByIdAndOwnerName(Long id, String ownerName);
}
