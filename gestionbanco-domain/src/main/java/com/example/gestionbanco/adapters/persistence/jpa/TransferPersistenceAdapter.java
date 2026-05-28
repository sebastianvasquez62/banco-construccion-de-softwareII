package com.example.gestionbanco.adapters.persistence.jpa;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Component;

import com.example.gestionbanco.domain.models.transfer.Transfer;
import com.example.gestionbanco.domain.models.enums.TransferStatus;
import com.example.gestionbanco.domain.ports.out.TransferPort;

@Component
public class TransferPersistenceAdapter implements TransferPort {

    private final TransferJpaRepository repo;

    public TransferPersistenceAdapter(TransferJpaRepository repo) {
        this.repo = repo;
    }

    @Override
    public Transfer save(Transfer transfer) {
        return repo.save(transfer);
    }

    @Override
    public Transfer update(Transfer transfer) {
        return repo.save(transfer);
    }

    @Override
    public Optional<Transfer> findById(Long idTransfer) {
        return repo.findById(idTransfer);
    }

    @Override
    public List<Transfer> findByOriginAccount(String originAccount) {
        return repo.findByOriginAccount(originAccount);
    }

    @Override
    public List<Transfer> findByDestinationAccount(String destinationAccount) {
        return repo.findByDestinationAccount(destinationAccount);
    }

    @Override
    public List<Transfer> findByTransferStatus(TransferStatus status) {
        return repo.findByTransferStatus(status);
    }

    @Override
    public List<Transfer> findAwaitingApprovalCreatedBefore(java.time.LocalDateTime cutoff) {
        // For simplicity return all awaiting approval and let caller filter by date
        return repo.findByTransferStatus(TransferStatus.AWAITING_APPROVAL);
    }

    @Override
    public List<Transfer> findAll() {
        return repo.findAll();
    }

    @Override
    public void deleteById(Long idTransfer) {
        repo.deleteById(idTransfer);
    }
}
