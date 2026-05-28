package com.example.gestionbanco.domain.services.account;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;

import org.junit.jupiter.api.Test;

import com.example.gestionbanco.domain.models.account.BankAccount;
import com.example.gestionbanco.domain.models.enums.AccountType;
import com.example.gestionbanco.domain.models.enums.Currency;
import com.example.gestionbanco.domain.models.enums.CustomerStatus;
import com.example.gestionbanco.domain.models.person.IndividualCustomer;
import com.example.gestionbanco.domain.models.user.User;
import com.example.gestionbanco.domain.ports.out.BankAccountPort;
import com.example.gestionbanco.domain.ports.out.CustomerPort;
import com.example.gestionbanco.domain.ports.out.UserPort;
import com.example.gestionbanco.domain.ports.in.audit.RegisterAuditUseCase;

public class CreateBankAccountTest {

    @Test
    void openAccount_success() {
        BankAccountPort bankAccountPort = mock(BankAccountPort.class);
        CustomerPort customerPort = mock(CustomerPort.class);
        UserPort userPort = mock(UserPort.class);
        RegisterAuditUseCase audit = mock(RegisterAuditUseCase.class);

        CreateBankAccount svc = new CreateBankAccount(bankAccountPort, customerPort, userPort, audit);

        IndividualCustomer holder = new IndividualCustomer();
        holder.setIdentificationNumber("CUST123");
        holder.setCustomerStatus(CustomerStatus.ACTIVE);
        holder.setName("Holder Name");
        holder.setRegistrationDate(LocalDate.now());

        User operator = new User();
        operator.setIdUser(10L);
        operator.setSystemRole(null);

        when(customerPort.findByIdentificationNumber("CUST123")).thenReturn(holder);
        when(userPort.findById(1L)).thenReturn(java.util.Optional.of(operator));
        when(bankAccountPort.findByAccountNumber(anyString())).thenReturn(java.util.Optional.empty());
        when(bankAccountPort.save(any(BankAccount.class))).thenAnswer(inv -> {
            BankAccount a = inv.getArgument(0);
            a.setIdAccount(100L);
            return a;
        });

        BankAccount saved = svc.openAccount("CUST123", AccountType.CHECKING, Currency.COP, 1L);

        assertNotNull(saved);
        assertEquals(100L, saved.getIdAccount());
        verify(audit, times(1)).register(any(), any(), any(), any(), any());
    }
}
