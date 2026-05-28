package com.example.gestionbanco.domain.services.loan;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.example.gestionbanco.domain.exceptions.BusinessException;
import com.example.gestionbanco.domain.models.enums.LoanStatus;
import com.example.gestionbanco.domain.models.enums.OperationType;
import com.example.gestionbanco.domain.models.enums.SystemRole;
import com.example.gestionbanco.domain.models.loan.Loan;
import com.example.gestionbanco.domain.models.user.User;
import com.example.gestionbanco.domain.ports.in.audit.RegisterAuditUseCase;
import com.example.gestionbanco.domain.ports.in.loan.ApproveLoanUseCase;
import com.example.gestionbanco.domain.ports.out.LoanPort;
import com.example.gestionbanco.domain.ports.out.UserPort;

import lombok.RequiredArgsConstructor;

/**
 * Servicio para aprobar un préstamo.
 *
 * Reglas:
 *  - RN-PR02: solo se puede pasar de UNDER_STUDY -> APPROVED.
 *  - RN-PR03: solo el Analista Interno aprueba (INTERNAL_BANK_ANALYST).
 *  - RN-PR05: Monto_Aprobado > 0.
 *  - El Monto_Aprobado no puede ser mayor al Monto_Solicitado.
 *  - Se registra la Fecha_Aprobacion y el analista que aprobó.
 *
 * Registra en Bitácora: LOAN_APPROVAL con estado anterior y nuevo.
 */
@Service
@RequiredArgsConstructor
public class ApproveLoan implements ApproveLoanUseCase {

    private final LoanPort loanPort;
    private final UserPort userPort;
    private final RegisterAuditUseCase registerAudit;

    @Override
    public Loan approveLoan(Long idLoan, BigDecimal approvedAmount, Long analystUserId) {

        if (idLoan == null) {
            throw new BusinessException("El id del préstamo es obligatorio");
        }
        if (approvedAmount == null || approvedAmount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("El monto aprobado debe ser mayor a cero");
        }
        if (analystUserId == null) {
            throw new BusinessException("El id del analista es obligatorio");
        }

        // RN-PR03: solo Analista Interno.
        User analyst = userPort.findById(analystUserId)
                .orElseThrow(() ->
                    new BusinessException("No existe el usuario analista " + analystUserId));
        if (analyst.getSystemRole() != SystemRole.INTERNAL_BANK_ANALYST) {
            throw new BusinessException(
                "Solo un Analista Interno puede aprobar préstamos");
        }

        Loan loan = loanPort.findById(idLoan)
                .orElseThrow(() ->
                    new BusinessException("No existe el préstamo " + idLoan));

        // RN-PR02
        if (loan.getLoanStatus() != LoanStatus.UNDER_STUDY) {
            throw new BusinessException(
                "Solo se pueden aprobar préstamos en estado UNDER_STUDY (actual: "
                        + loan.getLoanStatus() + ")");
        }

        // Monto aprobado no debe superar el solicitado.
        if (approvedAmount.compareTo(loan.getRequestedAmount()) > 0) {
            throw new BusinessException(
                "El monto aprobado no puede ser mayor al solicitado ("
                        + loan.getRequestedAmount() + ")");
        }

        LoanStatus previousStatus = loan.getLoanStatus();

        loan.setApprovedAmount(approvedAmount);
        loan.setLoanStatus(LoanStatus.APPROVED);
        loan.setApprovalDate(LocalDate.now());
        loan.setAnalystUserId(analyst.getIdUser());

        Loan updated = loanPort.update(loan);

        // Bitácora.
        Map<String, Object> detail = new HashMap<>();
        detail.put("approvedAmount", approvedAmount);
        detail.put("interestRate", updated.getInterestRate());
        detail.put("previousStatus", previousStatus.name());
        detail.put("newStatus", updated.getLoanStatus().name());
        detail.put("analystUserId", analyst.getIdUser());
        registerAudit.register(
                OperationType.LOAN_APPROVAL,
                analyst.getIdUser(),
                analyst.getSystemRole(),
                String.valueOf(updated.getIdLoan()),
                detail);

        return updated;
    }
}
