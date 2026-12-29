package com.rainbowdev.expert.walletservice.service;

import com.rainbowdev.expert.walletservice.model.Transaction;
import com.rainbowdev.expert.walletservice.model.Wallet;
import com.rainbowdev.expert.walletservice.repository.TransactionRepository;
import com.rainbowdev.expert.walletservice.repository.WalletRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class WalletService {

    private static final BigDecimal START_BALANCE = new BigDecimal("1000.00");
    private static final BigDecimal MAX_AMOUNT = new BigDecimal("1000000");

    private final WalletRepository walletRepository;
    private final TransactionRepository transactionRepository;

    public List<Wallet> getWallets(String username) {
        return walletRepository.findByOwnerName(username);
    }

    public Wallet createDemoWallet(String username) {
        Wallet wallet = new Wallet();
        wallet.setOwnerName(username);
        wallet.setBalance(START_BALANCE);
        wallet.setCurrency("EUR");
        return walletRepository.save(wallet);
    }

    // Balance and log entry are saved together or not at all.
    @Transactional
    public Wallet deposit(Long id, String username, BigDecimal amount) {
        checkAmount(amount);
        Wallet wallet = findOwnWallet(id, username);
        wallet.setBalance(wallet.getBalance().add(amount));
        transactionRepository.save(new Transaction(id, "DEPOSIT", amount));
        return walletRepository.save(wallet);
    }

    @Transactional
    public Wallet withdraw(Long id, String username, BigDecimal amount) {
        checkAmount(amount);
        Wallet wallet = findOwnWallet(id, username);
        if (wallet.getBalance().compareTo(amount) < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Insufficient funds");
        }
        wallet.setBalance(wallet.getBalance().subtract(amount));
        transactionRepository.save(new Transaction(id, "WITHDRAW", amount));
        return walletRepository.save(wallet);
    }

    public List<Transaction> getHistory(Long id, String username) {
        findOwnWallet(id, username);
        return transactionRepository.findByWalletIdOrderByTimestampDesc(id);
    }

    // Someone else's wallet looks the same as a missing one: 404.
    private Wallet findOwnWallet(Long id, String username) {
        return walletRepository.findByIdAndOwnerName(id, username)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Wallet not found"));
    }

    private void checkAmount(BigDecimal amount) {
        if (amount.signum() <= 0 || amount.compareTo(MAX_AMOUNT) > 0 || amount.stripTrailingZeros().scale() > 2) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Amount must be positive, at most 1,000,000 and have at most 2 decimals");
        }
    }
}
