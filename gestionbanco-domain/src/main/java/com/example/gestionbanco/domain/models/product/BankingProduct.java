package com.example.gestionbanco.domain.models.product;

import com.example.gestionbanco.domain.models.enums.ProductCategory;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Producto Bancario General (catálogo de productos/servicios ofrecidos).
 *
 * Es una entidad de catálogo: define qué tipos de productos pueden ser
 * abiertos/contratados. Por ejemplo: AHORROS-COP, CORRIENTE-USD, PRESTAMO-CONSUMO.
 */
@Entity
@Table(name = "banking_products")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class BankingProduct {

    /**
     * Código único del producto/servicio.
     */
    @Id
    @Column(name = "product_code", length = 10)
    private String productCode;

    @Column(name = "product_name", nullable = false, length = 100)
    private String productName;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private ProductCategory category;

    /**
     * Indica si la creación de este producto requiere un flujo de aprobación.
     */
    @Column(name = "requires_approval", nullable = false)
    private boolean requiresApproval;
}
