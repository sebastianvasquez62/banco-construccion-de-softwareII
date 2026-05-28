package com.example.gestionbanco.domain.models.transfer;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.example.gestionbanco.domain.models.enums.TransferStatus;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Transferencia entre cuentas.
 *
 * Reglas de negocio:
 *  - RN-TR01: Monto > 0.
 *  - RN-TR02: No se permiten desde cuenta BLOCKED o CANCELLED.
 *  - RN-TR03: No se ejecuta sin saldo suficiente en la cuenta origen.
 *  - RN-TR04: Si supera el umbral de empresa (HIGH_AMOUNT_THRESHOLD) queda en
 *             AWAITING_APPROVAL. Tras 60 minutos sin aprobación pasa a EXPIRED.
 *  - RN-TR05: Toda transferencia ejecutada se registra en la Bitácora NoSQL.
 */
@Entity
@Table(name = "transfers")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Transfer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_transfer")
    private Long idTransfer;

    @Column(name = "origin_account", nullable = false, length = 20)
    private String originAccount;

    @Column(name = "destination_account", nullable = false, length = 20)
    private String destinationAccount;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal amount;

    @Column(name = "creation_date", nullable = false)
    private LocalDateTime creationDate;

    /**
     * Fecha y hora de la decisión (aprobación/rechazo). Nulo si no aplica.
     */
    @Column(name = "approval_date")
    private LocalDateTime approvalDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "transfer_status", nullable = false, length = 30)
    private TransferStatus transferStatus;

    /**
     * ID del User que generó la transferencia.
     */
    @Column(name = "creator_user_id", nullable = false)
    private Long creatorUserId;

    /**
     * ID del User que aprobó (Supervisor de Empresa). Nulo si no aplica.
     */
    @Column(name = "approver_user_id")
    private Long approverUserId;
}
