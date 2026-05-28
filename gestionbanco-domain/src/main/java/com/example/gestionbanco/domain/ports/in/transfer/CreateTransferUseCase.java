package com.example.gestionbanco.domain.ports.in.transfer;

import java.math.BigDecimal;
import com.example.gestionbanco.domain.models.transfer.Transfer;

/**
 * Caso de uso: crear una transferencia.
 * Si el monto supera el umbral configurado y el origen es de una empresa,
 * queda en AWAITING_APPROVAL. En caso contrario se ejecuta directamente.
 */
public interface CreateTransferUseCase {

    Transfer createTransfer(String originAccount, String destinationAccount, BigDecimal amount, Long creatorUserId);
}
