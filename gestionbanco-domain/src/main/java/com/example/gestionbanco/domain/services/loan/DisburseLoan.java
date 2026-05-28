package com.example.gestionbanco.domain.services.loan;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.gestionbanco.domain.exceptions.BusinessException;
import com.example.gestionbanco.domain.models.account.BankAccount;
import com.example.gestionbanco.domain.models.enums.AccountStatus;
import com.example.gestionbanco.domain.models.enums.LoanStatus;
import com.example.gestionbanco.domain.models.enums.OperationType;
import com.example.gestionbanco.domain.models.enums.SystemRole;
import com.example.gestionbanco.domain.models.loan.Loan;
import com.example.gestionbanco.domain.models.user.User;
import com.example.gestionbanco.domain.ports.in.audit.RegisterAuditUseCase;
import com.example.gestionbanco.domain.ports.in.loan.DisburseLoanUseCase;
import com.example.gestionbanco.domain.ports.out.BankAccountPort;
import com.example.gestionbanco.domain.ports.out.LoanPort;
import com.example.gestionbanco.domain.ports.out.UserPort;

import lombok.RequiredArgsConstructor;

/**
 * Servicio para desembolsar un préstamo APPROVED.
 *
 * Reglas:
 *  - RN-PR02: solo desde APPROVED se puede pasar a DISBURSED.
 *  - RN-PR03: solo Analista Interno desembolsa.
 *  - RN-PR04: la cuenta destino debe existir, estar ACTIVE y pertenecer
 *             al cliente solicitante del préstamo.
 *  - RN-PR05: Monto_Aprobado > 0 (ya validado al aprobar; se vuelve a comprobar).
 *  - RN-PR06: aumentar saldo de la cuenta destino por el Monto_Aprobado y
 *             registrar todo en la Bitácora.
 *
 * Operación transaccional: si falla la actualización de saldo o la bitácora,
 * el préstamo no debe quedar marcado como DISBURSED.
 */
@Service
@RequiredArgsConstructor
public class DisburseLoan implements DisburseLoanUseCase {

    private final LoanPort loanPort;
    private final BankAccountPort bankAccountPort;
    private final UserPort userPort;
    private final RegisterAuditUseCase registerAudit;

    @Override
    @Transactional
    public Loan disburseLoan(Long idLoan, String disbursementAccount, Long analystUserId) {

        if (idLoan == null) {
            throw new BusinessException("El id del préstamo es obligatorio");
        }
        if (disbursementAccount == null || disbursementAccount.trim().isEmpty()) {
            throw new BusinessException("La cuenta de desembolso es obligatoria");
        }
        if (analystUserId == null) {
            throw new BusinessException("El id del analista es obligatorio");
        }

        // RN-PR03
        User analyst = userPort.findById(analystUserId)
                .orElseThrow(() ->
                    new BusinessException("No existe el usuario analista " + analystUserId));
        if (analyst.getSystemRole() != SystemRole.INTERNAL_BANK_ANALYST) {
            throw new BusinessException(
                "Solo un Analista Interno puede desembolsar préstamos");
        }

        Loan loan = loanPort.findById(idLoan)
                .orElseThrow(() ->
                    new BusinessException("No existe el préstamo " + idLoan));

        // RN-PR02
        if (loan.getLoanStatus() != LoanStatus.APPROVED) {
            throw new BusinessException(
                "Solo se pueden desembolsar préstamos en estado APPROVED (actual: "
                        + loan.getLoanStatus() + ")");
        }

        // RN-PR05
        BigDecimal approvedAmount = loan.getApprovedAmount();
        if (approvedAmount == null || approvedAmount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("El monto aprobado debe ser mayor a cero");
        }

        // RN-PR04: cuenta destino debe existir, estar ACTIVE y pertenecer al cliente.
        BankAccount destination = bankAccountPort.findByAccountNumber(disbursementAccount.trim())
                .orElseThrow(() ->
                    new BusinessException(
                        "No existe la cuenta destino " + disbursementAccount));

        if (destination.getAccountStatus() != AccountStatus.ACTIVE) {
            throw new BusinessException(
                "La cuenta destino no está ACTIVE (estado: "
                        + destination.getAccountStatus() + ")");
        }

        if (!destination.getHolderId().equals(loan.getApplicantClientId())) {
            throw new BusinessException(
                "La cuenta destino no pertenece al cliente solicitante del préstamo");
        }

        // RN-PR06: aumentar saldo y guardar.
        BigDecimal balanceBefore = destination.getCurrentBalance();
        BigDecimal balanceAfter = balanceBefore.add(approvedAmount);
        destination.setCurrentBalance(balanceAfter);
        bankAccountPort.update(destination);

        LoanStatus previousStatus = loan.getLoanStatus();
        loan.setLoanStatus(LoanStatus.DISBURSED);
        loan.setDisbursementDate(LocalDate.now());
        loan.setDisbursementAccount(destination.getAccountNumber());

        Loan updated = loanPort.update(loan);

        // Bitácora: desembolso (operación crítica).
        Map<String, Object> detail = new HashMap<>();
        detail.put("approvedAmount", approvedAmount);
        detail.put("disbursementAccount", destination.getAccountNumber());
        detail.put("balanceBefore", balanceBefore);
        detail.put("balanceAfter", balanceAfter);
        detail.put("previousStatus", previousStatus.name());
        detail.put("newStatus", updated.getLoanStatus().name());
        registerAudit.register(
                OperationType.LOAN_DISBURSEMENT,
                analyst.getIdUser(),
                analyst.getSystemRole(),
                String.valueOf(updated.getIdLoan()),
                detail);

        return updated;
    }
}
