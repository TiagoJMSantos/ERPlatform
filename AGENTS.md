# ERPlatform — Antigravity Context

## Project scope

ERPlatform is a Java ERP domain-model project. The domain package is `erp.core`; user-interface commands and menus live under `erp.app` and must not be represented in the domain UML.

## UML sources of truth

- `uml/architecture.puml` is the main domain architecture and must be updated first.
- `uml/domains_new/` contains the domain-specific decompositions derived from the main architecture.
- `uml/domains/` contains older domain diagrams and is reference material only. Do not overwrite it unless explicitly requested.
- `uml/test.puml` is an original UML snapshot. Preserve it unless the user explicitly requests a change.

## Current domain decomposition

1. `01-product-catalog.puml`: `Category`, `Product`, `NationalProduct`, `ImportedProduct`, `CountryOriginProvider`.
2. `02-product-search.puml`: `ProductSearchCriterion` and the name/category/origin criteria.
3. `03-company-inventory.puml`: `Company` and `InventoryItemDetails`.
4. `04-client-basket.puml`: `Client`, `Basket`, and `BasketItem`.
5. `05-purchasing-orders.puml`: `Purchase`, `PurchaseItem`, and `Order`.
6. `06-transport-services.puml`: `TransportModality` and `AdditionalService`.
7. `07-notifications-time.puml`: `NotificationType`, `Notification`, and `TimeManager`.
8. `08-change-tracking.puml`: `ChangeTracker`.
9. `09-erp.puml`: `Erp` and its domain registries.
10. `10-erp-manager-and-persistence.puml`: `ErpManager` and the application-facing persistence facade.

Cross-domain classes may be declared as `<<external>>` in a domain file so that relevant associations remain visible. Do not duplicate full class definitions across domains.

## Design decisions

- `ErpManager` is a separate application-facing facade domain. It owns the current `Erp`, the file association, persistence operations, and command-facing delegators.
- `Erp` owns domain registries and domain operations. Its `importFile()` performs domain import; `ErpManager.importFile()` delegates to it and translates errors for the application layer.
- `BuyStrategy` is outside the modeled domain: show it only as `<<external>>` where the `Basket` and `Erp` refer to it. Do not define its fields, methods, concrete strategies, or a separate strategy domain.
- `ImportedProduct` has its own `internationalDeliveryTime`, distinct from the inherited `Product.baseDeliveryTime`; include that value in the registration signature.
- A `Purchase` may temporarily have zero orders and zero purchase rows. A registered purchase must contain at least one order, and each order must contain at least one purchase row.
- Notification delivery mechanisms are outside the current delivery scope. Keep only the notification data/time concepts required by the domain contract.
- All UML relationships are ordinary associations. Do not use composition notation (`*--` or `*-->`).
- Association labels in the diagrams are written in English.
- Do not include simple attribute getters or setters in the diagrams. Keep domain queries and entity lookup operations where they express behavior beyond returning one attribute.

## Required workflow for UML changes

1. Update `uml/architecture.puml` first.
2. Implement the corresponding change in one `uml/domains_new/*.puml` file at a time.
3. After each domain, verify that its primary classes exist in the main architecture and that every relevant association, multiplicity, and external reference is consistent.
4. Do not add UI commands, menus, persistence implementation details beyond the `ErpManager` facade contract, or classes not justified by the domain model.
5. Preserve the original `test.puml` unless explicitly asked to revise it.
6. Before committing, check that every PlantUML file has balanced `@startuml`/`@enduml`, no forbidden composition arrows, no excluded notification/splitting implementation details, and no unrelated files are staged.

## Version-control safety

Work on the requested feature branch. Keep unrelated existing changes out of commits. Never commit directly to `main` unless explicitly requested.
