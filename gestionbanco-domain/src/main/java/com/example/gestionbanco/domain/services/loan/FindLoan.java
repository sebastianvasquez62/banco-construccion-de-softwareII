package com.example.gestionbanco.domain.services.loan;

import java.util.List;

import org.springframework.stereotype.Service;

import com.example.gestionbanco.domain.exceptions.BusinessException;
import com.example.gestionbanco.domain.models.enums.LoanStatus;
import com.example.gestionbanco.domain.models.loan.Loan;
import com.example.gestionbanco.domain.ports.in.loan.FindLoanUseCase;
import com.example.gestionbanco.domain.ports.out.LoanPort;

import lombok.RequiredArgsConstructor;

/**
 * Servicio de consulta de préstamos.
 */
@Service
@RequiredArgsConstructor
public class FindLoan implements FindLoanUseCase {

    private final LoanPort loanPort;

    @Override
    public Loan findById(Long idLoan) {
        if (idLoan == null) {
            throw new BusinessException("El id del préstamo es obligatorio");
        }
        return loanPort.findById(idLoan)
                .orElseThrow(() ->
                    new BusinessException("No existe el préstamo " + idLoan));
    }

    @Override
    public List<Loan> findByApplicantClientId(String applicantClientId) {
        if (applicantClientId == null || applicantClientId.trim().isEmpty()) {
            throw new BusinessException("El id del cliente es obligatorio");
        }
        return loanPort.findByApplicantClientId(applicantClientId.trim());
    }

    @Override
    public List<Loan> findByLoanStatus(LoanStatus status) {
        if (status == null) {
            throw new BusinessException("El estado del préstamo es obligatorio");
        }
        return loanPort.findByLoanStatus(status);
    }

    @Override
    public List<Loan> findAll() {
        return loanPort.findAll();
    }
}
