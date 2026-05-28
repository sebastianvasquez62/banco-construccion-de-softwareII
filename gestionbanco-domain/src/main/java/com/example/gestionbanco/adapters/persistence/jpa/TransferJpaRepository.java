package com.example.gestionbanco.adapters.persistence.jpa;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.gestionbanco.domain.models.transfer.Transfer;
import com.example.gestionbanco.domain.models.enums.TransferStatus;

public interface TransferJpaRepository extends JpaRepository<Transfer, Long> {
    List<Transfer> findByOriginAccount(String originAccount);
    List<Transfer> findByDestinationAccount(String destinationAccount);
    List<Transfer> findByTransferStatus(TransferStatus status);
}
