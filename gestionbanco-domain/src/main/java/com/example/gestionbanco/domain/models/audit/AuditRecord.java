package com.example.gestionbanco.domain.models.audit;

import java.time.LocalDateTime;
import java.util.Map;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import com.example.gestionbanco.domain.models.enums.OperationType;
import com.example.gestionbanco.domain.models.enums.SystemRole;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Registro de la Bitácora de Operaciones.
 *
 * Almacenamiento: MongoDB (NoSQL, documental) - colección "audit_records".
 *
 * Propósito: histórico inmutable para auditoría y trazabilidad.
 * NO se utiliza para calcular saldos (eso lo gestiona MySQL).
 *
 * El campo detailData es flexible (Map) porque cada tipo de operación tiene
 * campos relevantes distintos:
 *  - TRANSFER_EXECUTION: monto, saldo_antes_origen, saldo_despues_origen,
 *                         saldo_antes_destino, saldo_despues_destino.
 *  - LOAN_APPROVAL    : monto_aprobado, tasa_interes, estado_anterior, nuevo_estado.
 *  - TRANSFER_EXPIRATION: motivo, fecha_hora_vencimiento, id_usuario_creador.
 */
@Document(collection = "audit_records")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AuditRecord {

    @Id
    private String idAuditRecord;

    @Field("operation_type")
    private OperationType operationType;

    @Field("operation_date_time")
    private LocalDateTime operationDateTime;

    /**
     * ID del User que ejecutó la acción. Obligatorio.
     */
    @Field("user_id")
    private Long userId;

    @Field("user_role")
    private SystemRole userRole;

    /**
     * Referencia al producto principal afectado (numero de cuenta, id de préstamo,
     * id de transferencia, etc.) expresado como String para flexibilidad.
     */
    @Field("affected_product_id")
    private String affectedProductId;

    /**
     * Datos específicos de la operación. Estructura libre.
     */
    @Field("detail_data")
    private Map<String, Object> detailData;
}
