package com.example.gestionbanco.domain.ports.in.transfer;

import java.util.List;
import com.example.gestionbanco.domain.models.enums.TransferStatus;
import com.example.gestionbanco.domain.models.transfer.Transfer;

/**
 * Caso de uso: consultas de transferencias.
 */
public interface FindTransferUseCase {

    Transfer findById(Long idTransfer);

    List<Transfer> findByOriginAccount(String originAccount);

    List<Transfer> findByTransferStatus(TransferStatus status);

    List<Transfer> findAll();
}
