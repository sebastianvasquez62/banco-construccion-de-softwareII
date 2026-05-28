package com.example.gestionbanco.adapters.web;

import java.math.BigDecimal;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.gestionbanco.domain.models.transfer.Transfer;
import com.example.gestionbanco.domain.ports.in.transfer.CreateTransferUseCase;

@RestController
@RequestMapping("/api/transfers")
public class TransferController {

    private final CreateTransferUseCase createTransfer;

    public TransferController(CreateTransferUseCase createTransfer) {
        this.createTransfer = createTransfer;
    }

    @PostMapping
    public ResponseEntity<Transfer> create(@RequestParam String originAccount,
                                           @RequestParam String destinationAccount,
                                           @RequestParam BigDecimal amount,
                                           @RequestParam Long creatorUserId) {
        Transfer saved = createTransfer.createTransfer(originAccount, destinationAccount, amount, creatorUserId);
        return ResponseEntity.ok(saved);
    }
}
