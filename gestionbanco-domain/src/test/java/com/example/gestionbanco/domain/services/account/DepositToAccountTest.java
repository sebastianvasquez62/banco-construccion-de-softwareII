package com.example.gestionbanco.domain.services.account;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

import com.example.gestionbanco.domain.models.account.BankAccount;
import com.example.gestionbanco.domain.models.enums.AccountStatus;
import com.example.gestionbanco.domain.models.user.User;
import com.example.gestionbanco.domain.ports.out.BankAccountPort;
import com.example.gestionbanco.domain.ports.out.UserPort;
import com.example.gestionbanco.domain.ports.in.audit.RegisterAuditUseCase;

public class DepositToAccountTest {

    @Test
    void deposit_success() {
        BankAccountPort bankAccountPort = mock(BankAccountPort.class);
        UserPort userPort = mock(UserPort.class);
        RegisterAuditUseCase audit = mock(RegisterAuditUseCase.class);

        DepositToAccount svc = new DepositToAccount(bankAccountPort, userPort, audit);

        BankAccount account = new BankAccount();
        account.setAccountNumber("ACC123");
        account.setAccountStatus(AccountStatus.ACTIVE);
        account.setCurrentBalance(new BigDecimal("1000"));

        User operator = new User();
        operator.setIdUser(2L);

        when(bankAccountPort.findByAccountNumber("ACC123")).thenReturn(java.util.Optional.of(account));
        when(userPort.findById(2L)).thenReturn(java.util.Optional.of(operator));
        when(bankAccountPort.update(any(BankAccount.class))).thenAnswer(inv -> inv.getArgument(0));

        BankAccount updated = svc.deposit("ACC123", new BigDecimal("500"), 2L);

        assertNotNull(updated);
        assertEquals(new BigDecimal("1500.00"), updated.getCurrentBalance().setScale(2));
        verify(audit, times(1)).register(any(), any(), any(), any(), any());
    }
}
