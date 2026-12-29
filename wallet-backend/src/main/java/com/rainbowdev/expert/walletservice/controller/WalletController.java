package com.rainbowdev.expert.walletservice.controller;

import com.rainbowdev.expert.walletservice.model.Transaction;
import com.rainbowdev.expert.walletservice.model.Wallet;
import com.rainbowdev.expert.walletservice.service.WalletService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.security.Principal;
import java.util.List;

// The Principal comes from the JWT, never from the request parameters.
@RestController
@RequestMapping("/api/wallets")
@RequiredArgsConstructor
public class WalletController {

    private final WalletService walletService;

    @GetMapping
    public List<Wallet> getOwn(Principal user) {
        return walletService.getWallets(user.getName());
    }

    @GetMapping("/{id}/history")
    public List<Transaction> getHistory(@PathVariable Long id, Principal user) {
        return walletService.getHistory(id, user.getName());
    }

    @PutMapping("/{id}/deposit")
    public Wallet deposit(@PathVariable Long id, @RequestParam BigDecimal amount, Principal user) {
        return walletService.deposit(id, user.getName(), amount);
    }

    @PutMapping("/{id}/withdraw")
    public Wallet withdraw(@PathVariable Long id, @RequestParam BigDecimal amount, Principal user) {
        return walletService.withdraw(id, user.getName(), amount);
    }
}
