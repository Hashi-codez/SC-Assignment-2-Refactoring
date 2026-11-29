# Task 2 - Code Smells and SOLID Violations Audit
File audited: `OrderBillingEngine.java` (legacy, 160 lines; line numbers are for the file as provided)

## Code smells (minimum 5 required)
| # | Code smell | Lines | Why it is bad | How I fixed it |
|---|---|---|---|---|
| 1 | **God Class / Long Method** | 21-150 | `processOrder` is ~130 lines and does validation, pricing, tax, payment, saving and notifying | Split into `OrderValidator`, `DiscountCalculator`, `TaxCalculator`, payment, notification and repository classes; engine only coordinates |
| 2 | **Magic Numbers** | 62-77, 85-91, 120 | 0.15, 0.10, 0.08, 0.20, 5000, 10000, 500, 0.17, 25000... have no names, so rules are hard to find and change | Named constants in `DiscountCalculator`, `TaxCalculator`, `CashOnDeliveryPayment` |
| 3 | **Primitive Obsession** | 21, 28, 35, 58, 84, 98 | Order is a `Map<String,Object>`; customer type, country, payment method are raw Strings with unchecked casts | Isolated casts in the validator/strategies; constants and registries keyed by name (an enum / `Order` class is the next step) |
| 4 | **Direct File I/O in business logic** | 19, 131-136 | Hardcoded `order_audit.log`; engine cannot be tested or run without touching the disk | `OrderRepository` interface + `FileOrderRepository` |
| 5 | **Console printing used for errors and output** | 24, 30, 37, 45, 51 and others | Errors are printed, not reported; business logic mixed with UI output | `OrderValidator` returns the message; only the engine prints it; notifications behind an interface |
| 6 | **Deeply nested if-else chains (Switch statements smell)** | 61-79, 86-92, 101-128, 140-147 | Adding a rule or method means editing a long chain; hard to read | Strategy pattern + registries; small `switch` / lookup map for rates |
| 7 | **Hardcoded dependencies / poor testability** | 19, 131, 141, 145 | Uses `FileWriter` and `System.out` directly, no seams for tests | Constructor injection of all collaborators |

## SOLID violations (minimum 3 required)
| Principle | Lines | What is broken | Fix |
|---|---|---|---|
| **S - Single Responsibility** | whole class (21-150) | One class has seven reasons to change (validation, discount, tax, payment, logging, notification, orchestration) | One class per responsibility |
| **O - Open/Closed** | 101-128, 139-147 | Adding JazzCash or WhatsApp means editing `processOrder` | `PaymentStrategy` / `NotificationService` + registries: add a class, register it, change nothing else |
| **D - Dependency Inversion** | 19, 131, 141, 145 | High-level billing logic depends on concrete `FileWriter` and `System.out` | Engine depends on `OrderRepository`, `PaymentStrategy`, `NotificationService` abstractions |
| **L / I** | - | Not violated in the legacy code (no inheritance or fat interfaces). In the new design each interface has a single method, so ISP is respected | - |
