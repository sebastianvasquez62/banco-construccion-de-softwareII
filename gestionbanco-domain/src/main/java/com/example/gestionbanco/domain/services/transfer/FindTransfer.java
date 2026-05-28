package com.example.gestionbanco.domain.services.transfer;

import java.util.List;

import org.springframework.stereotype.Service;

import com.example.gestionbanco.domain.exceptions.BusinessException;
import com.example.gestionbanco.domain.models.enums.TransferStatus;
import com.example.gestionbanco.domain.models.transfer.Transfer;
import com.example.gestionbanco.domain.ports.in.transfer.FindTransferUseCase;
import com.example.gestionbanco.domain.ports.out.TransferPort;

import lombok.RequiredArgsConstructor;

/**
 * Servicio de consulta de transferencias.
 */
@Service
@RequiredArgsConstructor
public class FindTransfer implements FindTransferUseCase {

    private final TransferPort transferPort;

    @Override
    public Transfer findById(Long idTransfer) {
        if (idTransfer == null) {
            throw new BusinessException("El id de la transferencia es obligatorio");
        }
        return transferPort.findById(idTransfer)
                .orElseThrow(() ->
                    new BusinessException("No existe la transferencia " + idTransfer));
    }

    @Override
    public List<Transfer> findByOriginAccount(String originAccount) {
        if (originAccount == null || originAccount.trim().isEmpty()) {
            throw new BusinessException("La cuenta origen es obligatoria");
        }
        return transferPort.findByOriginAccount(originAccount.trim());
    }

    @Override
    public List<Transfer> findByTransferStatus(TransferStatus status) {
        if (status == null) {
            throw new BusinessException("El estado es obligatorio");
        }
        return transferPort.findByTransferStatus(status);
    }

    @Override
    public List<Transfer> findAll() {
        return transferPort.findAll();
    }
}
