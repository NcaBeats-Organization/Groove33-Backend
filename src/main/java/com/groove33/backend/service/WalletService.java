package com.groove33.backend.service;

import com.groove33.backend.dto.response.WalletResponse;
import com.groove33.backend.dto.response.WalletTransactionResponse;
import com.groove33.backend.entity.Order;
import com.groove33.backend.entity.Payment;
import com.groove33.backend.entity.User;
import com.groove33.backend.entity.Wallet;
import com.groove33.backend.entity.WalletTransaction;
import com.groove33.backend.entity.WalletTransactionType;
import com.groove33.backend.exception.ApiException;
import com.groove33.backend.mapper.WalletMapper;
import com.groove33.backend.repository.UserRepository;
import com.groove33.backend.repository.WalletRepository;
import com.groove33.backend.repository.WalletTransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;

@Service
@RequiredArgsConstructor
public class WalletService {

    private final WalletRepository walletRepository;
    private final WalletTransactionRepository transactionRepository;
    private final UserRepository userRepository;
    private final WalletMapper walletMapper;

    @Transactional(readOnly = true)
    public WalletResponse get(Long userId) {
        Wallet wallet = walletRepository.findById(userId).orElse(null);
        if (wallet == null) {
            return new WalletResponse(BigDecimal.ZERO, java.util.List.of());
        }
        var transactions = transactionRepository
                .findByWalletUserIdOrderByCreatedAtDesc(userId, PageRequest.of(0, 30))
                .stream().map(walletMapper::toResponse).toList();
        return new WalletResponse(wallet.getBalance(), transactions);
    }

    @Transactional
    public WalletTransactionResponse adjust(Long userId, BigDecimal amount, String description, User admin) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) == 0) {
            throw ApiException.badRequest("invalid_amount", "Monto inválido.");
        }
        Wallet wallet = walletRepository.findForUpdate(userId)
                .orElseThrow(() -> ApiException.notFound("Wallet no encontrada."));
        BigDecimal next = wallet.getBalance().add(amount);
        if (next.compareTo(BigDecimal.ZERO) < 0) {
            throw ApiException.badRequest("insufficient_balance", "El saldo no puede quedar negativo.");
        }
        wallet.setBalance(next);
        wallet.setUpdatedAt(Instant.now());
        walletRepository.save(wallet);
        WalletTransaction transaction = transactionRepository.save(WalletTransaction.builder()
                .wallet(wallet)
                .type(WalletTransactionType.ADJUSTMENT)
                .amount(amount)
                .balanceAfter(next)
                .description(description == null ? "Ajuste administrativo" : description)
                .createdBy(admin)
                .build());
        return walletMapper.toResponse(transaction);
    }

    @Transactional
    public BigDecimal debit(Long userId, BigDecimal amount, Order order, Payment payment, String description) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) return BigDecimal.ZERO;
        Wallet wallet = walletRepository.findForUpdate(userId)
                .orElseThrow(() -> ApiException.badRequest("wallet_missing", "El usuario no tiene wallet."));
        if (wallet.getBalance().compareTo(amount) < 0) {
            throw ApiException.badRequest("insufficient_balance", "Saldo insuficiente.");
        }
        BigDecimal next = wallet.getBalance().subtract(amount);
        wallet.setBalance(next);
        wallet.setUpdatedAt(Instant.now());
        walletRepository.save(wallet);
        transactionRepository.save(WalletTransaction.builder()
                .wallet(wallet)
                .type(WalletTransactionType.PURCHASE)
                .amount(amount.negate())
                .balanceAfter(next)
                .order(order)
                .payment(payment)
                .description(description)
                .build());
        return next;
    }

    @Transactional
    public void refund(Long userId, BigDecimal amount, Order order, Payment payment, String description) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) return;
        Wallet wallet = walletRepository.findForUpdate(userId)
                .orElseThrow(() -> ApiException.badRequest("wallet_missing", "El usuario no tiene wallet."));
        BigDecimal next = wallet.getBalance().add(amount);
        wallet.setBalance(next);
        wallet.setUpdatedAt(Instant.now());
        walletRepository.save(wallet);
        transactionRepository.save(WalletTransaction.builder()
                .wallet(wallet)
                .type(WalletTransactionType.REFUND)
                .amount(amount)
                .balanceAfter(next)
                .order(order)
                .payment(payment)
                .description(description)
                .build());
    }

    @Transactional
    public void creditTopup(Long userId, BigDecimal amount, String description) {
        Wallet wallet = walletRepository.findForUpdate(userId)
                .orElseThrow(() -> ApiException.badRequest("wallet_missing", "El usuario no tiene wallet."));
        BigDecimal next = wallet.getBalance().add(amount);
        wallet.setBalance(next);
        wallet.setUpdatedAt(Instant.now());
        walletRepository.save(wallet);
        transactionRepository.save(WalletTransaction.builder()
                .wallet(wallet)
                .type(WalletTransactionType.TOPUP)
                .amount(amount)
                .balanceAfter(next)
                .description(description)
                .build());
    }

    @Transactional(readOnly = true)
    public BigDecimal balance(Long userId) {
        return walletRepository.findById(userId).map(Wallet::getBalance).orElse(BigDecimal.ZERO);
    }

    @Transactional(readOnly = true)
    public User findUser(Long userId) {
        return userRepository.findById(userId).orElseThrow(() -> ApiException.notFound("Usuario no encontrado."));
    }
}
