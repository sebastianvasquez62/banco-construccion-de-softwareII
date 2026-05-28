package com.example.gestionbanco.domain.services.transfer;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.example.gestionbanco.domain.exceptions.BusinessException;
import com.example.gestionbanco.domain.models.account.BankAccount;
import com.example.gestionbanco.domain.models.enums.OperationType;
import com.example.gestionbanco.domain.models.enums.SystemRole;
import com.example.gestionbanco.domain.models.enums.TransferStatus;
import com.example.gestionbanco.domain.models.transfer.Transfer;
import com.example.gestionbanco.domain.models.user.User;
import com.example.gestionbanco.domain.ports.in.audit.RegisterAuditUseCase;
import com.example.gestionbanco.domain.ports.in.transfer.RejectTransferUseCase;
import com.example.gestionbanco.domain.ports.out.BankAccountPort;
import com.example.gestionbanco.domain.ports.out.TransferPort;
import com.example.gestionbanco.domain.ports.out.UserPort;

import lombok.RequiredArgsConstructor;

/**
 * Servicio para rechazar una transferencia AWAITING_APPROVAL.
 *
 * Reglas:
 *  - Solo BUSINESS_SUPERVISOR puede rechazar.
 *  - El supervisor debe pertenecer a la misma empresa de la cuenta origen.
 *  - La transferencia debe estar en AWAITING_APPROVAL.
 *  - NO se mueven fondos.
 *
 * Bitácora: TRANSFER_REJECTION con motivo.
 */
@Service
@RequiredArgsConstructor
public class RejectTransfer implements RejectTransferUseCase {

    private final TransferPort transferPort;
    private final BankAccountPort bankAccountPort;
    private final UserPort userPort;
    private final RegisterAuditUseCase registerAudit;

    @Override
    public Transfer rejectTransfer(Long idTransfer, Long approverUserId, String reason) {

        if (idTransfer == null) {
            throw new BusinessException("El id de la transferencia es obligatorio");
        }
        if (approverUserId == null) {
            throw new BusinessException("El id del aprobador es obligatorio");
        }
        if (reason == null || reason.trim().isEmpty()) {
            throw new BusinessException("El motivo de rechazo es obligatorio");
        }

        User approver = userPort.findById(approverUserId)
                .orElseThrow(() ->
                    new BusinessException("No existe el usuario aprobador " + approverUserId));
        if (approver.getSystemRole() != SystemRole.BUSINESS_SUPERVISOR) {
            throw new BusinessException(
                "Solo un Supervisor de Empresa puede rechazar transferencias");
        }

        Transfer transfer = transferPort.findById(idTransfer)
                .orElseThrow(() ->
                    new BusinessException("No existe la transferencia " + idTransfer));

        if (transfer.getTransferStatus() != TransferStatus.AWAITING_APPROVAL) {
            throw new BusinessException(
                "La transferencia no está en AWAITING_APPROVAL (actual: "
                        + transfer.getTransferStatus() + ")");
        }

        BankAccount origin = bankAccountPort.findByAccountNumber(transfer.getOriginAccount())
                .orElseThrow(() ->
                    new BusinessException(
                        "La cuenta origen ya no existe: " + transfer.getOriginAccount()));
        if (approver.getRelatedEntityId() == null
                || !approver.getRelatedEntityId().equals(origin.getHolderId())) {
            throw new BusinessException(
                "El supervisor no pertenece a la empresa de la cuenta origen");
        }

        TransferStatus previousStatus = transfer.getTransferStatus();
        transfer.setApproverUserId(approver.getIdUser());
        transfer.setApprovalDate(LocalDateTime.now());
        transfer.setTransferStatus(TransferStatus.REJECTED);

        Transfer updated = transferPort.update(transfer);

        Map<String, Object> detail = new HashMap<>();
        detail.put("reason", reason.trim());
        detail.put("previousStatus", previousStatus.name());
        detail.put("newStatus", updated.getTransferStatus().name());
        detail.put("approverUserId", approver.getIdUser());
        registerAudit.register(
                OperationType.TRANSFER_REJECTION,
                approver.getIdUser(),
                approver.getSystemRole(),
                String.valueOf(updated.getIdTransfer()),
                detail);

        return updated;
    }
}
