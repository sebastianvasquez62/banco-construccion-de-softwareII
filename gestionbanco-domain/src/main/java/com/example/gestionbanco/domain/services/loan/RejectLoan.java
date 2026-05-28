package com.example.gestionbanco.domain.services.loan;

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
import com.example.gestionbanco.domain.ports.in.loan.RejectLoanUseCase;
import com.example.gestionbanco.domain.ports.out.LoanPort;
import com.example.gestionbanco.domain.ports.out.UserPort;

import lombok.RequiredArgsConstructor;

/**
 * Servicio para rechazar un préstamo.
 *
 * Reglas:
 *  - RN-PR02: solo se puede pasar de UNDER_STUDY -> REJECTED.
 *  - RN-PR03: solo el Analista Interno rechaza.
 *
 * Registra en Bitácora: LOAN_REJECTION con motivo.
 */
@Service
@RequiredArgsConstructor
public class RejectLoan implements RejectLoanUseCase {

    private final LoanPort loanPort;
    private final UserPort userPort;
    private final RegisterAuditUseCase registerAudit;

    @Override
    public Loan rejectLoan(Long idLoan, Long analystUserId, String reason) {

        if (idLoan == null) {
            throw new BusinessException("El id del préstamo es obligatorio");
        }
        if (analystUserId == null) {
            throw new BusinessException("El id del analista es obligatorio");
        }
        if (reason == null || reason.trim().isEmpty()) {
            throw new BusinessException("El motivo de rechazo es obligatorio");
        }

        // RN-PR03
        User analyst = userPort.findById(analystUserId)
                .orElseThrow(() ->
                    new BusinessException("No existe el usuario analista " + analystUserId));
        if (analyst.getSystemRole() != SystemRole.INTERNAL_BANK_ANALYST) {
            throw new BusinessException(
                "Solo un Analista Interno puede rechazar préstamos");
        }

        Loan loan = loanPort.findById(idLoan)
                .orElseThrow(() ->
                    new BusinessException("No existe el préstamo " + idLoan));

        // RN-PR02
        if (loan.getLoanStatus() != LoanStatus.UNDER_STUDY) {
            throw new BusinessException(
                "Solo se pueden rechazar préstamos en estado UNDER_STUDY (actual: "
                        + loan.getLoanStatus() + ")");
        }

        LoanStatus previousStatus = loan.getLoanStatus();
        loan.setLoanStatus(LoanStatus.REJECTED);
        loan.setApprovalDate(LocalDate.now());
        loan.setAnalystUserId(analyst.getIdUser());

        Loan updated = loanPort.update(loan);

        // Bitácora.
        Map<String, Object> detail = new HashMap<>();
        detail.put("reason", reason.trim());
        detail.put("previousStatus", previousStatus.name());
        detail.put("newStatus", updated.getLoanStatus().name());
        detail.put("analystUserId", analyst.getIdUser());
        registerAudit.register(
                OperationType.LOAN_REJECTION,
                analyst.getIdUser(),
                analyst.getSystemRole(),
                String.valueOf(updated.getIdLoan()),
                detail);

        return updated;
    }
}
