package com.example.gestionbanco.domain.models.loan;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.example.gestionbanco.domain.models.enums.LoanStatus;
import com.example.gestionbanco.domain.models.enums.LoanType;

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
 * Préstamo / Crédito.
 *
 * Reglas de negocio relacionadas:
 *  - RN-PR01: Todo préstamo debe estar asociado a un cliente válido y ACTIVE.
 *  - RN-PR02: Transición de estado:
 *             UNDER_STUDY -> APPROVED|REJECTED -> DISBURSED.
 *  - RN-PR03: Solo el Analista Interno aprueba/rechaza.
 *  - RN-PR04: Para DISBURSED se requiere Cuenta_Destino_Desembolso ACTIVE del cliente.
 *  - RN-PR05: Monto_Aprobado > 0 en APPROVED o DISBURSED.
 *  - RN-PR06: Al desembolsar, aumentar saldo de cuenta destino y registrar Bitácora.
 */
@Entity
@Table(name = "loans")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Loan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_loan")
    private Long idLoan;

    @Enumerated(EnumType.STRING)
    @Column(name = "loan_type", nullable = false, length = 50)
    private LoanType loanType;

    /**
     * Referencia al identificationNumber del cliente solicitante.
     */
    @Column(name = "applicant_client_id", nullable = false, length = 20)
    private String applicantClientId;

    @Column(name = "requested_amount", nullable = false, precision = 19, scale = 2)
    private BigDecimal requestedAmount;

    @Column(name = "approved_amount", precision = 19, scale = 2)
    private BigDecimal approvedAmount;

    @Column(name = "interest_rate", nullable = false, precision = 5, scale = 2)
    private BigDecimal interestRate;

    @Column(name = "term_months", nullable = false)
    private Integer termMonths;

    @Enumerated(EnumType.STRING)
    @Column(name = "loan_status", nullable = false, length = 20)
    private LoanStatus loanStatus;

    @Column(name = "approval_date")
    private LocalDate approvalDate;

    @Column(name = "disbursement_date")
    private LocalDate disbursementDate;

    /**
     * Número de la cuenta donde se abona el monto aprobado.
     * Solo es obligatorio cuando el estado pasa a DISBURSED.
     */
    @Column(name = "disbursement_account", length = 20)
    private String disbursementAccount;

    /**
     * ID del Analista Interno que aprobó/rechazó. Nulo si no se ha decidido.
     */
    @Column(name = "analyst_user_id")
    private Long analystUserId;
}
