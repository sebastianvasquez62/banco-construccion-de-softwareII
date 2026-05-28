# Capa de Dominio - Gestión Banco (DDD)

Este paquete contiene la **capa de dominio** completa para el proyecto del banco, siguiendo la estructura DDD del proyecto `clinic` de tu profesor (https://github.com/andfsanchezag/ConstruccionDeSoftware220261).

## Cómo integrarlo en tu proyecto

1. Borra (o renombra a `.old`) las carpetas actuales que conflictúan en tu proyecto:
   - `src/main/java/com/example/gestionbanco/domain/`
   - `src/main/java/com/example/gestionbanco/ports/`
   - `src/main/java/com/example/gestionbanco/services/`
2. Copia la carpeta `src/main/java/com/example/gestionbanco/domain/` de este ZIP a la misma ruta de tu proyecto.
3. Las clases `adapters/`, `repositories/`, `controllers/`, `config/` las dejaremos para el siguiente paso (cuando armemos el flujo Postman → Controller → ... → MySQL/Mongo).

> **Importante:** quité los servicios viejos (`UserServiceImpl`, `BankAccountServiceImpl`, etc.) y los reemplacé por **un servicio por caso de uso**, que es el estilo del ejemplo `CreateCustomer.java` del profesor. Esto sustituye también a tus archivos antiguos `services/user/`, `services/account/`, etc.

## Estructura final

```
com.example.gestionbanco.domain
├── exceptions/
│   └── BusinessException.java                    # Excepción única para reglas de negocio
├── models/
│   ├── enums/                                    # Catálogos como CustomerStatus, LoanStatus, etc.
│   ├── person/                                   # Customer (abstract), IndividualCustomer, BusinessCustomer
│   ├── user/User.java                            # Usuario del sistema (login + rol)
│   ├── account/BankAccount.java
│   ├── loan/Loan.java
│   ├── transfer/Transfer.java
│   ├── product/BankingProduct.java               # Catálogo de productos bancarios
│   └── audit/AuditRecord.java                    # Documento MongoDB para Bitácora
├── ports/
│   ├── in/                                       # Casos de uso (input ports)
│   │   ├── customer/, user/, account/, loan/, transfer/, audit/
│   └── out/                                      # Puertos de persistencia (output ports)
│       ├── CustomerPort.java
│       ├── UserPort.java
│       ├── BankAccountPort.java
│       ├── LoanPort.java
│       ├── TransferPort.java
│       └── AuditPort.java
└── services/                                     # Un servicio por caso de uso (estilo profesor)
    ├── customer/   → CreateCustomer, FindCustomer, UpdateCustomer
    ├── user/       → CreateUser, AuthenticateUser, ChangePassword, FindUser
    ├── account/    → CreateBankAccount, DepositToAccount, WithdrawFromAccount, FindBankAccount
    ├── loan/       → RequestLoan, ApproveLoan, RejectLoan, DisburseLoan, FindLoan
    ├── transfer/   → CreateTransfer, ApproveTransfer, RejectTransfer, ExpireTransfer, FindTransfer
    └── audit/      → RegisterAuditRecord, FindAuditRecord
```

## Decisión clave: Customer vs User

El documento de requerimientos distingue dos cosas que en tu código actual estaban mezcladas:

- **Customer (Cliente del banco)** vive en `domain/models/person/`. Es la entidad que **posee productos** (cuentas, préstamos). Tiene subclases `IndividualCustomer` (Persona Natural) y `BusinessCustomer` (Empresa).
- **User (Usuario del sistema)** vive en `domain/models/user/`. Es la entidad con **credenciales para loguearse**. Tiene `userName`, `passwordHash`, `systemRole`, `userStatus`.

Un Customer puede no tener User (por ejemplo, un cliente que no usa la app), y un User puede no tener Customer asociado (un Analista Interno o Empleado de Ventanilla). El vínculo es el campo `User.relatedEntityId`, que apunta al `Customer.identificationNumber` cuando aplica.

Esto es **lo mismo que hace el profesor** en su `CreateCustomer.java`: el servicio recibe un `Customer`, no un `User`.

## Reglas de negocio implementadas

Cada servicio tiene en sus comentarios la lista de las RN que aplica. Resumen:

### Cliente (`CreateCustomer`)
- **RN-01**: DNI/Cédula/NIT único globalmente.
- **RN-AD01**: email obligatorio, formato válido (contiene `@` y dominio con punto).
- **RN-AD02**: teléfono obligatorio, 7-15 dígitos numéricos.
- **RN-AD03**: persona natural debe ser mayor de edad (≥ 18 años).
- **RN-AD04**: empresa debe tener representante legal y razón social.

### Usuario (`CreateUser`, `AuthenticateUser`, `ChangePassword`)
- **RN-UR01**: estado inicial `ACTIVE`; solo `ACTIVE` puede autenticarse.
- **RN-UR02**: `identificationNumber` único.
- **RN-UR03**: `userName` único.
- **RN-UR05**: contraseña mínimo 8 caracteres, almacenada con **BCrypt** (`spring-security-crypto`).
- **RN-UR06**: roles de cliente o empresa requieren `relatedEntityId`.

### Cuenta (`CreateBankAccount`, `DepositToAccount`, `WithdrawFromAccount`)
- **RN-CT01**: número de cuenta único (autogenerado).
- **RN-CT02**: saldo no puede quedar negativo (sin sobregiro).
- **RN-CT03**: no operar cuentas `BLOCKED` o `CANCELLED`.
- **RN-CT04**: no abrir cuenta a cliente `INACTIVE` o `BLOCKED`.
- **RN-CT06**: saldo inicial = 0, estado inicial = `ACTIVE`.

### Préstamo (`RequestLoan`, `ApproveLoan`, `RejectLoan`, `DisburseLoan`)
- **RN-PR01**: cliente debe existir y estar `ACTIVE`.
- **RN-PR02**: transición de estados: `UNDER_STUDY` → `APPROVED`|`REJECTED` → `DISBURSED`.
- **RN-PR03**: solo `INTERNAL_BANK_ANALYST` aprueba/rechaza/desembolsa.
- **RN-PR04**: cuenta de desembolso debe estar `ACTIVE` y pertenecer al solicitante.
- **RN-PR05**: monto solicitado/aprobado > 0; aprobado ≤ solicitado.
- **RN-PR06**: al desembolsar, aumenta saldo de cuenta destino y se registra en bitácora.
- **RN-PR07**: solo clientes (para sí mismos) o `COMMERCIAL_EMPLOYEE` pueden solicitar.

### Transferencia (`CreateTransfer`, `ApproveTransfer`, `RejectTransfer`, `ExpireTransfer`)
- **RN-TR01**: monto > 0.
- **RN-TR02**: cuentas origen y destino deben estar `ACTIVE`.
- **RN-TR03**: saldo suficiente en cuenta origen (se valida al crear y al aprobar).
- **RN-TR04**: si el creador es `BUSINESS_EMPLOYEE` y monto ≥ umbral, queda en `AWAITING_APPROVAL`.
- **RN-TR04b**: tras 60 min en `AWAITING_APPROVAL` pasa automáticamente a `EXPIRED` (ver `ExpireTransfer`).
- **RN-TR05**: solo `BUSINESS_SUPERVISOR` aprueba/rechaza, y debe ser de la misma empresa.
- **RN-TR06**: no se permite transferir a la misma cuenta.

## Bitácora (MongoDB)

`RegisterAuditRecord` es inyectado por los siguientes servicios y registra automáticamente:

| Servicio              | Tipo de operación              | Por qué se registra                                          |
|-----------------------|--------------------------------|--------------------------------------------------------------|
| `CreateUser`          | `USER_REGISTRATION`            | Trazabilidad de altas de usuario                             |
| `ChangePassword`      | `USER_UPDATE`                  | Sin guardar contraseñas, solo el evento                      |
| `CreateBankAccount`   | `ACCOUNT_OPENING`              | Apertura de producto (operación crítica)                     |
| `DepositToAccount`    | `ACCOUNT_DEPOSIT`              | Movimiento de saldo                                          |
| `WithdrawFromAccount` | `ACCOUNT_WITHDRAWAL`           | Movimiento de saldo                                          |
| `RequestLoan`         | `LOAN_REQUEST`                 | Inicio del flujo de aprobación                               |
| `ApproveLoan`         | `LOAN_APPROVAL`                | Cambio de estado autorizado por analista                     |
| `RejectLoan`          | `LOAN_REJECTION`               | Cambio de estado autorizado por analista                     |
| `DisburseLoan`        | `LOAN_DISBURSEMENT`            | Movimiento de saldo + cambio de estado                       |
| `CreateTransfer`      | `TRANSFER_CREATION` (+EXECUTION si va directo) | Solicitud de movimiento                          |
| `ApproveTransfer`     | `TRANSFER_APPROVAL` + `TRANSFER_EXECUTION` | Decisión del supervisor + movimiento real        |
| `RejectTransfer`      | `TRANSFER_REJECTION`           | Cambio de estado autorizado por supervisor                   |
| `ExpireTransfer`      | `TRANSFER_EXPIRATION`          | Vencimiento automático (RN-TR04b)                            |

El `detailData` (Map<String, Object>) lleva información específica por operación: saldos antes/después, montos, estados previos, etc., siguiendo el ejemplo del documento.

## Dependencias necesarias

Tu `pom.xml` ya las tiene todas:

- `spring-boot-starter-data-jpa` (MySQL para Customer/User/Account/Loan/Transfer)
- `spring-boot-starter-data-mongodb` (Bitácora)
- `spring-boot-starter-security` (BCrypt)
- `lombok` (anotaciones `@Getter`, `@Setter`, `@RequiredArgsConstructor`, etc.)
- `spring-boot-starter-validation`

## Propiedad de configuración

`CreateTransfer` usa una propiedad configurable para el umbral de monto alto. Agrégala a tu `application.properties` (o usa el valor por defecto 10.000.000):

```properties
bank.transfer.high-amount-threshold=10000000
```

## Siguiente paso

Cuando confirmes que esto compila y te encaja, montamos el flujo completo:

```
Postman
  → Controller (capa application)
  → Request DTO (validation con @Valid)
  → Use Case (port in)            ← lo que ya tenemos
  → Service (domain)              ← lo que ya tenemos
  → Port out                      ← lo que ya tenemos
  → Adapter (capa application/adapters/persistence)
  → JpaRepository / MongoRepository
  → MySQL / MongoDB
  → Response DTO
  → Postman
```

El flujo de arriba es exactamente el que pediste. Avísame cuando estés listo y empezamos por el `Customer` (crear cliente) como primer end-to-end.
