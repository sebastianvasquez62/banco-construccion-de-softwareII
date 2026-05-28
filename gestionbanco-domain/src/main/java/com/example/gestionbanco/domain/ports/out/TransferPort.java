package com.example.gestionbanco.domain.ports.out;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import com.example.gestionbanco.domain.models.enums.TransferStatus;
import com.example.gestionbanco.domain.models.transfer.Transfer;

/**
 * Puerto de salida para persistencia de Transfer (Transferencia).
 */
public interface TransferPort {

    Transfer save(Transfer transfer);

    Transfer update(Transfer transfer);

    Optional<Transfer> findById(Long idTransfer);

    List<Transfer> findByOriginAccount(String originAccount);

    List<Transfer> findByDestinationAccount(String destinationAccount);

    List<Transfer> findByTransferStatus(TransferStatus status);

    /**
     * Para la regla RN-TR04 (vencimiento): devuelve transferencias en estado
     * AWAITING_APPROVAL cuya creationDate sea anterior al cutoff dado.
     */
    List<Transfer> findAwaitingApprovalCreatedBefore(LocalDateTime cutoff);

    List<Transfer> findAll();

    void deleteById(Long idTransfer);
}
