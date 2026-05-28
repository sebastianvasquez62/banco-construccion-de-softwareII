package com.example.gestionbanco.domain.models.account;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.example.gestionbanco.domain.models.enums.AccountStatus;
import com.example.gestionbanco.domain.models.enums.AccountType;
import com.example.gestionbanco.domain.models.enums.Currency;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Cuenta Bancaria.
 *
 * Reglas de negocio relacionadas (validadas en los servicios):
 *  - RN-CT01: Numero_Cuenta debe ser único.
 *  - RN-CT02: Saldo no puede ser negativo (salvo sobregiro autorizado).
 *  - RN-CT03: No se permiten operaciones en cuentas BLOCKED o CANCELLED.
 *  - RN-CT04: No se puede abrir una cuenta a un cliente INACTIVE o BLOCKED.
 */
@Entity
@Table(name = "bank_accounts")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class BankAccount {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_account")
    private Long idAccount;

    @Column(name = "account_number", nullable = false, unique = true, length = 20)
    private String accountNumber;

    @Enumerated(EnumType.STRING)
    @Column(name = "account_type", nullable = false, length = 50)
    private AccountType accountType;

    /**
     * Referencia al identificationNumber del Customer titular.
     */
    @Column(name = "holder_id", nullable = false, length = 20)
    private String holderId;

    @Column(name = "current_balance", nullable = false, precision = 19, scale = 2)
    private BigDecimal currentBalance;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 5)
    private Currency currency;

    @Enumerated(EnumType.STRING)
    @Column(name = "account_status", nullable = false, length = 15)
    private AccountStatus accountStatus;

    @Column(name = "opening_date", nullable = false)
    private LocalDate openingDate;
}
