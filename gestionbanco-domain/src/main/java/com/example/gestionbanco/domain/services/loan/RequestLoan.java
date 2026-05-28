package com.example.gestionbanco.domain.services.loan;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.example.gestionbanco.domain.exceptions.BusinessException;
import com.example.gestionbanco.domain.models.enums.CustomerStatus;
import com.example.gestionbanco.domain.models.enums.LoanStatus;
import com.example.gestionbanco.domain.models.enums.LoanType;
import com.example.gestionbanco.domain.models.enums.OperationType;
import com.example.gestionbanco.domain.models.enums.SystemRole;
import com.example.gestionbanco.domain.models.loan.Loan;
import com.example.gestionbanco.domain.models.person.Customer;
import com.example.gestionbanco.domain.models.user.User;
import com.example.gestionbanco.domain.ports.in.audit.RegisterAuditUseCase;
import com.example.gestionbanco.domain.ports.in.loan.RequestLoanUseCase;
import com.example.gestionbanco.domain.ports.out.CustomerPort;
import com.example.gestionbanco.domain.ports.out.LoanPort;
import com.example.gestionbanco.domain.ports.out.UserPort;

import lombok.RequiredArgsConstructor;

/**
 * Servicio para solicitar un préstamo.
 *
 * Reglas:
 *  - RN-PR01: cliente debe existir y estar ACTIVE.
 *  - RN-PR02: estado inicial = UNDER_STUDY.
 *  - RN-PR05a: Monto_Solicitado > 0.
 *  - RN-PR05b: Tasa_Interes > 0.
 *  - RN-PR05c: Plazo_Meses > 0 y <= 360 (30 años).
 *  - RN-PR07: el solicitante debe ser uno de estos roles:
 *             INDIVIDUAL_CUSTOMER, BUSINESS_CUSTOMER o COMMERCIAL_EMPLOYEE.
 *
 * Registra en Bitácora: LOAN_REQUEST.
 */
@Service
@RequiredArgsConstructor
public class RequestLoan implements RequestLoanUseCase {

    private final LoanPort loanPort;
    private final CustomerPort customerPort;
    private final UserPort userPort;
    private final RegisterAuditUseCase registerAudit;

    @Override
    public Loan requestLoan(String applicantClientId,
                             LoanType loanType,
                             BigDecimal requestedAmount,
                             BigDecimal interestRate,
                             Integer termMonths,
                             Long requesterUserId) {

        if (applicantClientId == null || applicantClientId.trim().isEmpty()) {
            throw new BusinessException("El cliente solicitante es obligatorio");
        }
        if (loanType == null) {
            throw new BusinessException("El tipo de préstamo es obligatorio");
        }
        if (requestedAmount == null || requestedAmount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("El monto solicitado debe ser mayor a cero");
        }
        if (interestRate == null || interestRate.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("La tasa de interés debe ser mayor a cero");
        }
        if (termMonths == null || termMonths <= 0 || termMonths > 360) {
            throw new BusinessException("El plazo debe estar entre 1 y 360 meses");
        }
        if (requesterUserId == null) {
            throw new BusinessException("El id del usuario solicitante es obligatorio");
        }

        // RN-PR01: el cliente debe existir y estar ACTIVE.
        Customer client = customerPort.findByIdentificationNumber(applicantClientId.trim());
        if (client == null) {
            throw new BusinessException(
                "No existe un cliente con la identificación " + applicantClientId);
        }
        if (client.getCustomerStatus() != CustomerStatus.ACTIVE) {
            throw new BusinessException(
                "El cliente no está ACTIVE (estado actual: " + client.getCustomerStatus() + ")");
        }

        // RN-PR07: validar rol del solicitante.
        User requester = userPort.findById(requesterUserId)
                .orElseThrow(() ->
                    new BusinessException("No existe el usuario " + requesterUserId));
        SystemRole role = requester.getSystemRole();
        if (role != SystemRole.INDIVIDUAL_CUSTOMER
                && role != SystemRole.BUSINESS_CUSTOMER
                && role != SystemRole.COMMERCIAL_EMPLOYEE) {
            throw new BusinessException(
                "El rol " + role + " no está autorizado a solicitar préstamos");
        }

        // Si el solicitante es cliente, debe estar solicitando para sí mismo.
        if ((role == SystemRole.INDIVIDUAL_CUSTOMER || role == SystemRole.BUSINESS_CUSTOMER)
                && !client.getIdentificationNumber().equals(requester.getRelatedEntityId())) {
            throw new BusinessException(
                "Un cliente solo puede solicitar préstamos para sí mismo");
        }

        Loan loan = new Loan();
        loan.setLoanType(loanType);
        loan.setApplicantClientId(client.getIdentificationNumber());
        loan.setRequestedAmount(requestedAmount);
        loan.setInterestRate(interestRate);
        loan.setTermMonths(termMonths);
        loan.setLoanStatus(LoanStatus.UNDER_STUDY);

        Loan saved = loanPort.save(loan);

        // Bitácora.
        Map<String, Object> detail = new HashMap<>();
        detail.put("loanType", loanType.name());
        detail.put("requestedAmount", requestedAmount);
        detail.put("interestRate", interestRate);
        detail.put("termMonths", termMonths);
        detail.put("applicantClientId", client.getIdentificationNumber());
        registerAudit.register(
                OperationType.LOAN_REQUEST,
                requester.getIdUser(),
                requester.getSystemRole(),
                String.valueOf(saved.getIdLoan()),
                detail);

        return saved;
    }
}
