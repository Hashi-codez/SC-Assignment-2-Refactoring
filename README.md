# Assignment 02 - Refactoring Legacy Code (Software Construction & Development)

Refactoring of the legacy `OrderBillingEngine` using JUnit 5 safety tests,
SOLID principles and the Strategy pattern.

## Open and run in NetBeans (needs JDK 11+ and internet for the first Maven download)
1. **File > Open Project...** and select this folder (`my-assignment-02`).
   NetBeans recognises it as a Maven project and downloads JUnit automatically.
2. **Run the demo:** right-click the project > **Run** (or open `Main.java` > Run File).
3. **Run all tests:** right-click the project > **Test** (or press Alt+F6).
   Expected: `Tests run: 54, Failures: 0, Errors: 0`.

Command line alternative: `mvn test` and `mvn exec:java -Dexec.mainClass=com.uet.legacy.Main`.

## What is in the folder
| Path | Purpose |
|---|---|
| `src/main/java/com/uet/legacy/` | The refactored code (Task 3) |
| `src/test/java/com/uet/legacy/OrderBillingEngineTest.java` | 51 safety tests (Task 1). Pass on the legacy AND refactored code. |
| `src/test/java/com/uet/legacy/ExtensibilityTest.java` | 3 tests proving new payment/notification types need no existing-class changes |
| `docs/AUDIT.md` | Code smells and SOLID audit table (Task 2) |
| `docs/COMMIT_GUIDE.md` | How to build your own 10+ commit history (Task 4) |
| `docs/REPORT_TEMPLATE.md` | Outline for the 3-page PDF report |
| `docs/class-diagram.mmd` | Mermaid class diagram (paste into https://mermaid.live) |

## Architecture
`OrderBillingEngine` only coordinates. Work is done by:
`OrderValidator`, `DiscountCalculator`, `TaxCalculator`, `PaymentStrategy` (+ `CreditCardPayment`,
`EasyPaisaPayment`, `CashOnDeliveryPayment`, looked up through `PaymentRegistry`),
`NotificationService` (+ `EmailNotificationService`, `SmsNotificationService`,
looked up through `NotificationRegistry`) and `OrderRepository` (+ `FileOrderRepository`).

## Practise the viva live challenge (3 minutes)
Add **JazzCash** without editing any existing class:
1. Create `payment/JazzCashPayment.java` implementing `PaymentStrategy`
   (copy the shape of `EasyPaisaPayment`).
2. Register it where the engine is wired up:
   `registry.register("JAZZCASH", new JazzCashPayment());`
   (see `ExtensibilityTest` for a working example using the injection constructor).
3. Run the tests - everything must stay green.

Add **WhatsApp** the same way with `NotificationService` + `NotificationRegistry.register("WHATSAPP", ...)`.
