package com.example.gestionbanco.domain.ports.in.transfer;

import com.example.gestionbanco.domain.models.transfer.Transfer;

/**
 * Caso de uso: rechazar una transferencia en AWAITING_APPROVAL.
 * Solo Supervisor de Empresa. Registra en Bitácora.
 */
public interface RejectTransferUseCase {

    Transfer rejectTransfer(Long idTransfer, Long approverUserId, String reason);
}
