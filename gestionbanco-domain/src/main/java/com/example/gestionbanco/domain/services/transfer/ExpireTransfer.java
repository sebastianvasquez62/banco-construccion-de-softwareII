package com.example.gestionbanco.domain.services.transfer;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.gestionbanco.domain.models.enums.OperationType;
import com.example.gestionbanco.domain.models.enums.SystemRole;
import com.example.gestionbanco.domain.models.enums.TransferStatus;
import com.example.gestionbanco.domain.models.transfer.Transfer;
import com.example.gestionbanco.domain.models.user.User;
import com.example.gestionbanco.domain.ports.in.audit.RegisterAuditUseCase;
import com.example.gestionbanco.domain.ports.in.transfer.ExpireTransferUseCase;
import com.example.gestionbanco.domain.ports.out.TransferPort;
import com.example.gestionbanco.domain.ports.out.UserPort;

import lombok.RequiredArgsConstructor;

/**
 * Servicio para vencer transferencias en AWAITING_APPROVAL.
 *
 * Regla RN-TR04: Toda transferencia que lleve más de 60 minutos en estado
 * AWAITING_APPROVAL pasa automáticamente a EXPIRED, sin movimiento de fondos,
 * y debe registrarse en Bitácora con motivo "vencida por falta de aprobación
 * en el tiempo establecido".
 *
 * Este servicio NO debe ser llamado directamente por un endpoint expuesto a
 * los clientes; debe ser invocado por un Scheduler de Spring
 * (anotación @Scheduled en la capa de application) cada N minutos.
 *
 * Devuelve la cantidad de transferencias vencidas.
 */
@Service
@RequiredArgsConstructor
public class ExpireTransfer implements ExpireTransferUseCase {

    private static final int EXPIRATION_MINUTES = 60;
    private static final String EXPIRATION_REASON =
            "Vencida por falta de aprobación en el tiempo establecido";

    private final TransferPort transferPort;
    private final UserPort userPort;
    private final RegisterAuditUseCase registerAudit;

    @Override
    @Transactional
    public int expirePendingTransfers() {

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime cutoff = now.minusMinutes(EXPIRATION_MINUTES);

        List<Transfer> candidates = transferPort.findAwaitingApprovalCreatedBefore(cutoff);
        int count = 0;

        for (Transfer transfer : candidates) {
            transfer.setTransferStatus(TransferStatus.EXPIRED);
            transfer.setApprovalDate(now);
            transferPort.update(transfer);

            // El "actor" de un vencimiento es el sistema; usamos el creador
            // para el campo userId/userRole de bitácora, pero indicamos en
            // detail_data que la acción fue automática.
            User creator = userPort.findById(transfer.getCreatorUserId()).orElse(null);
            Long userId = creator != null ? creator.getIdUser() : transfer.getCreatorUserId();
            SystemRole role = creator != null ? creator.getSystemRole() : SystemRole.BUSINESS_EMPLOYEE;

            Map<String, Object> detail = new HashMap<>();
            detail.put("reason", EXPIRATION_REASON);
            detail.put("expirationDateTime", now.toString());
            detail.put("creatorUserId", transfer.getCreatorUserId());
            detail.put("amount", transfer.getAmount());
            detail.put("previousStatus", TransferStatus.AWAITING_APPROVAL.name());
            detail.put("newStatus", TransferStatus.EXPIRED.name());
            detail.put("automatic", true);
            registerAudit.register(
                    OperationType.TRANSFER_EXPIRATION,
                    userId,
                    role,
                    String.valueOf(transfer.getIdTransfer()),
                    detail);

            count++;
        }

        return count;
    }
}
