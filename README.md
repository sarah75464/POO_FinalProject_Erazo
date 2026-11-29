# Video Game Store Management System

## Integrantes
- **Nombre Completo:** [sarah maria Erazo Sanchez] — **Código:** [75464]

## Descripción General del Sistema
Aplicación interna de gestión para el personal de una tienda de videojuegos (`Store`). Relaciona el catálogo organizado por categorías (`Category`), el inventario y movimientos de mercancía (`InventoryMovement`), proveedores (`Supplier`), empleados (`Employee`) y las ventas (`Sale` y `SaleItem`). Permite responder consultas sobre títulos disponibles, registrar entradas y ajustes de existencias, procesar ventas conservando el precio histórico y generar reportes de ingresos y recomendaciones de reposición.

## Arquitectura por Capas
- `domain/`: 10 clases del modelo de negocio con encapsulamiento, herencia (`VideoGame` -> `StandardGame`, `CollectorGame`), polimorfismo y validaciones.
- `data/`: `DataManager` para serialización binaria (`ObjectOutputStream` / `ObjectInputStream`) y `CsvExporter` para exportar reportes a `.csv`.
- `ui/`: `ConsoleUI` y `Main` para la operación del empleado mediante menú de consola.

## Operaciones CRUD, Reglas de Negocio y Trazabilidad

| Entidad | Operaciones CRUD | Restricciones y Alternativas de Integridad |
| :--- | :--- | :--- |
| `Category` | Crear, Buscar, Listar, Modificar, Eliminar | Solo se permite eliminar físicamente si **ningún videojuego** pertenece a la categoría. |
| `VideoGame` (`StandardGame`, `CollectorGame`) | Crear, Buscar (código/título), Filtrar, Modificar, Eliminar/Retirar | Si el título no tiene ventas ni movimientos, se elimina físicamente. Si tiene historial de ventas, **se retira del catálogo** (`active = false`) conservando su información. |
| `InventoryMovement` | Registrar entrada/ajuste, Listar por título | Registro histórico inmutable. Valida que ningún ajuste deje el stock en un valor negativo. |
| `Sale` y `SaleItem` | Registrar venta, Consultar por fecha/título, Anular | Verifica stock suficiente antes de vender. `SaleItem` **congela el precio unitario** al momento de la venta aunque el catálogo cambie después. No se eliminan ventas; se permite anularlas devolviendo el stock. |
| `Supplier` y `Employee` | Crear, Buscar, Listar, Modificar, Eliminar/Desactivar | Si tienen registros asociados, se desactivan (`active = false`) en lugar de eliminarse. |

## Apoyo a Decisiones (Recomendación de Reposición)
El método `generateRestockRecommendations()` en `Store` evalúa para cada videojuego activo sus existencias actuales frente al stock mínimo y el volumen de unidades vendidas recientemente, clasificándolo en `URGENT_RESTOCK`, `MODERATE_RESTOCK` u `OK` y sugiriendo la cantidad exacta a pedir.

## Instrucciones para Ejecutar
```bash
javac -d out src/domain/*.java src/data/*.java src/ui/*.java
java -cp out ui.Main
```

## Ejemplo de Entrada / Salida (Verificación de Existencias)
```text
--- REGISTER SALE ---
Game Code: VG01 (Halo Infinite - Current Stock: 1)
Quantity to sell: 1
Sale S01 registered successfully! Total: $59.99 | Remaining Stock: 0

--- REGISTER SECOND SALE (SAME TITLE) ---
Game Code: VG01 (Halo Infinite - Current Stock: 0)
Quantity to sell: 1
Error: Insufficient stock for title 'Halo Infinite'. Available: 0, Requested: 1. Sale rejected.
```

## Diagrama de Clases (Mermaid)

```mermaid
classDiagram
    direction TB

    class Store {
        -String name
        -ArrayList~Category~ categories
        -ArrayList~VideoGame~ catalog
        -ArrayList~InventoryMovement~ movements
        -ArrayList~Sale~ sales
        -ArrayList~Employee~ employees
        -ArrayList~Supplier~ suppliers
        +registerCategory(Category category) boolean
        +deleteCategory(String categoryId) boolean
        +registerGame(VideoGame game) boolean
        +removeOrRetireGame(String code) String
        +registerInventoryMovement(String id, String date, String gameCode, int delta, String type, String reason, Employee emp) boolean
        +registerSale(String id, String date, Employee emp, String customerName, ArrayList~SaleItem~ items) Sale
        +findGameByCode(String code) VideoGame
        +searchGamesByTitle(String partialTitle) ArrayList~VideoGame~
        +filterGames(String categoryId, boolean onlyAvailable) ArrayList~VideoGame~
        +findSalesByDateRange(String startDate, String endDate) ArrayList~Sale~
        +findSalesByGameTitle(String partialTitle) ArrayList~Sale~
        +generatePeriodReport(String startDate, String endDate) String
        +generateRestockRecommendations() ArrayList~String~
    }

    class Category {
        -String id
        -String name
        -String description
        +setName(String name) void
        +setDescription(String description) void
    }

    class VideoGame {
        <<abstract>>
        -String code
        -String title
        -Category category
        -String platform
        -double basePrice
        -int stock
        -int minStock
        -boolean active
        -Supplier supplier
        +calculateSalePrice()* double
        +getEditionType()* String
        +adjustStock(int delta) void
        +isAvailable() boolean
    }

    class StandardGame {
        -boolean preOwned
        -double preOwnedDiscountRate
        +calculateSalePrice() double
        +getEditionType() String
    }

    class CollectorGame {
        -double collectorSurcharge
        -String bonusContent
        +calculateSalePrice() double
        +getEditionType() String
    }

    class InventoryMovement {
        -String id
        -String date
        -VideoGame game
        -int quantityDelta
        -String type
        -String reason
        -Employee employee
    }

    class Sale {
        -String id
        -String date
        -Employee employee
        -String customerName
        -ArrayList~SaleItem~ items
        -boolean cancelled
        -String cancellationReason
        +calculateTotal() double
        +cancelSale(String reason) void
    }

    class SaleItem {
        -VideoGame game
        -String frozenTitle
        -int quantity
        -double frozenUnitPrice
        +calculateSubtotal() double
    }

    class Employee {
        -String id
        -String name
        -String role
        -boolean active
    }

    class Supplier {
        -String id
        -String companyName
        -String contactEmail
        -boolean active
    }

    VideoGame <|-- StandardGame
    VideoGame <|-- CollectorGame

    Store "1" *-- "0..*" Category : manages
    Store "1" *-- "0..*" VideoGame : catalogs
    Store "1" *-- "0..*" InventoryMovement : logs
    Store "1" *-- "0..*" Sale : records
    Store "1" *-- "0..*" Employee : employs
    Store "1" *-- "0..*" Supplier : partners

    VideoGame "0..*" --> "1" Category : belongs to
    VideoGame "0..*" --> "1" Supplier : supplied by
    InventoryMovement "0..*" --> "1" VideoGame : updates
    InventoryMovement "0..*" --> "1" Employee : recorded by
    Sale "0..*" --> "1" Employee : processed by
    Sale "1" *-- "1..*" SaleItem : contains
    SaleItem "0..*" --> "1" VideoGame : references
```