package com.example.gestionbanco.domain.services.transfer;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;

import com.example.gestionbanco.domain.models.account.BankAccount;
import com.example.gestionbanco.domain.models.enums.AccountStatus;
import com.example.gestionbanco.domain.models.enums.AccountType;
import com.example.gestionbanco.domain.models.enums.SystemRole;
import com.example.gestionbanco.domain.models.enums.TransferStatus;
import com.example.gestionbanco.domain.models.transfer.Transfer;
import com.example.gestionbanco.domain.models.user.User;
import com.example.gestionbanco.domain.ports.out.BankAccountPort;
import com.example.gestionbanco.domain.ports.out.TransferPort;
import com.example.gestionbanco.domain.ports.out.UserPort;
import com.example.gestionbanco.domain.ports.in.audit.RegisterAuditUseCase;

public class CreateTransferTest {

    @Test
    void createTransfer_executesImmediately_whenBelowThreshold() throws Exception {
        TransferPort transferPort = mock(TransferPort.class);
        BankAccountPort bankAccountPort = mock(BankAccountPort.class);
        UserPort userPort = mock(UserPort.class);
        RegisterAuditUseCase audit = mock(RegisterAuditUseCase.class);

        CreateTransfer svc = new CreateTransfer(transferPort, bankAccountPort, userPort, audit);

        // Set highAmountThreshold via reflection to avoid null
        Field f = CreateTransfer.class.getDeclaredField("highAmountThreshold");
        f.setAccessible(true);
        f.set(svc, new BigDecimal("10000000"));

        User creator = new User();
        creator.setIdUser(5L);
        creator.setSystemRole(SystemRole.BUSINESS_EMPLOYEE);

        BankAccount origin = new BankAccount();
        origin.setAccountNumber("ACC1");
        origin.setAccountType(AccountType.BUSINESS);
        origin.setAccountStatus(AccountStatus.ACTIVE);
        origin.setCurrentBalance(new BigDecimal("5000"));

        BankAccount destination = new BankAccount();
        destination.setAccountNumber("ACC2");
        destination.setAccountType(AccountType.CHECKING);
        destination.setAccountStatus(AccountStatus.ACTIVE);
        destination.setCurrentBalance(new BigDecimal("1000"));

        when(userPort.findById(creator.getIdUser())).thenReturn(java.util.Optional.of(creator));
        when(bankAccountPort.findByAccountNumber("ACC1")).thenReturn(java.util.Optional.of(origin));
        when(bankAccountPort.findByAccountNumber("ACC2")).thenReturn(java.util.Optional.of(destination));
        when(transferPort.save(any(Transfer.class))).thenAnswer(inv -> {
            Transfer t = inv.getArgument(0);
            t.setIdTransfer(77L);
            return t;
        });
        when(transferPort.update(any(Transfer.class))).thenAnswer(inv -> inv.getArgument(0));

        Transfer result = svc.createTransfer("ACC1", "ACC2", new BigDecimal("1000"), creator.getIdUser());

        assertNotNull(result);
        assertEquals(TransferStatus.EXECUTED, result.getTransferStatus());
        verify(bankAccountPort, times(1)).update(origin);
        verify(bankAccountPort, times(1)).update(destination);
        verify(audit, atLeastOnce()).register(any(), any(), any(), any(), any());
    }
}
