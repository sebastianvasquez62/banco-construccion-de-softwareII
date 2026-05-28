package com.example.gestionbanco.domain.ports.in.transfer;

import com.example.gestionbanco.domain.models.transfer.Transfer;

/**
 * Caso de uso: aprobar una transferencia en AWAITING_APPROVAL y ejecutarla.
 * Solo Supervisor de Empresa. Registra en Bitácora.
 */
public interface ApproveTransferUseCase {

    Transfer approveTransfer(Long idTransfer, Long approverUserId);
}
