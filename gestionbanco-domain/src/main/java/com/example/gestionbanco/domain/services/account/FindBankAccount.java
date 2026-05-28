package com.example.gestionbanco.domain.services.account;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.stereotype.Service;

import com.example.gestionbanco.domain.exceptions.BusinessException;
import com.example.gestionbanco.domain.models.account.BankAccount;
import com.example.gestionbanco.domain.ports.in.account.FindBankAccountUseCase;
import com.example.gestionbanco.domain.ports.out.BankAccountPort;

import lombok.RequiredArgsConstructor;

/**
 * Servicio de consulta de cuentas bancarias.
 */
@Service
@RequiredArgsConstructor
public class FindBankAccount implements FindBankAccountUseCase {

    private final BankAccountPort bankAccountPort;

    @Override
    public BankAccount findByAccountNumber(String accountNumber) {
        if (accountNumber == null || accountNumber.trim().isEmpty()) {
            throw new BusinessException("El número de cuenta es obligatorio");
        }
        return bankAccountPort.findByAccountNumber(accountNumber.trim())
                .orElseThrow(() ->
                    new BusinessException("No existe la cuenta " + accountNumber));
    }

    @Override
    public BigDecimal getBalance(String accountNumber) {
        return findByAccountNumber(accountNumber).getCurrentBalance();
    }

    @Override
    public List<BankAccount> findByHolderId(String holderId) {
        if (holderId == null || holderId.trim().isEmpty()) {
            throw new BusinessException("El identificador del titular es obligatorio");
        }
        return bankAccountPort.findByHolderId(holderId.trim());
    }

    @Override
    public List<BankAccount> findAll() {
        return bankAccountPort.findAll();
    }
}
