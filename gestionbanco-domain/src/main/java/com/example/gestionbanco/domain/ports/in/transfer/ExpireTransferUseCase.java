package com.example.gestionbanco.domain.ports.in.transfer;


/**
 * Caso de uso: marcar como EXPIRED las transferencias que llevan más de 60 minutos
 * en AWAITING_APPROVAL (RN-TR04). Normalmente lo invoca un Scheduler.
 * Registra en Bitácora.
 */
public interface ExpireTransferUseCase {

    int expirePendingTransfers();
}
