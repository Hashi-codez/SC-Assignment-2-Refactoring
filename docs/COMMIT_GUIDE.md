# Task 4 - Build your own 10+ commit history

The marks for git history (3) and the viva (3) depend on a REAL step-by-step history.
Do the steps in order, run the tests after every step, and commit when they are green.
Use the files in this project as a reference, but type/adapt them yourself so you can explain them.

```
git init
git config user.name  "Your Name"
git config user.email "you@example.com"
```

| # | Do this | Commit message |
|---|---|---|
| 1 | New Maven project in NetBeans (use this `pom.xml`). Copy `legacy/OrderBillingEngine.java` into `src/main/java/com/uet/legacy/`. `.gitignore` too. | `chore: add baseline legacy OrderBillingEngine file` |
| 2 | Create `OrderBillingEngineTest` with the helpers, standard-order, discount, corporate-bulk and tax tests. Run: all green on the LEGACY code. | `test: add characterization tests for discount calculations` |
| 3 | Add payment tests (card / EasyPaisa / COD), invalid-input tests, audit-log tests, notification tests. All green on legacy. | `test: add tests for payment options and invalid error paths` |
| 4 | Copy `docs/AUDIT.md` into your repo (and check the line numbers yourself in NetBeans). | `docs: document baseline code smells and SOLID violations` |
| 5 | Create `DiscountCalculator` and `TaxCalculator`. In the legacy engine, replace the discount and tax if-else blocks with calls to them. Run tests. | `refactor: extract tax and discount calculator classes` |
| 6 | Create `PaymentStrategy`, `PaymentResult`, the 3 payment classes and `PaymentRegistry`. Replace the payment if-else block. Run tests. | `refactor: implement strategy pattern for payments` |
| 7 | Create `NotificationService`, Email/SMS classes and `NotificationRegistry`. Replace the notification block. Run tests. | `refactor: decouple email and sms notification dispatchers` |
| 8 | Create `OrderRepository` + `FileOrderRepository`. Replace the `FileWriter` block. Run tests. | `refactor: move file persistence behind repository interface` |
| 9 | Create `OrderValidator`. Add the injection constructor. Reduce `processOrder` to coordination only. Keep `setLogFilePath`/`getLogFilePath`. Run tests. | `refactor: clean up main service to follow single responsibility` |
| 10 | Add `ExtensibilityTest`, `Main`, README. Run `mvn test`; note the test count and lines of code (see `REPORT_TEMPLATE.md`). | `test: verify all unit tests pass with clean architecture` |

You may add more small commits (pom, README, report) - more real commits is fine.

Example of the wiring edit in step 5 (inside the legacy class, before the discount if-else):
```java
private final DiscountCalculator discountCalculator = new DiscountCalculator();
...
double discount = discountCalculator.calculate(customerType, rawTotal, items.size());
```

IMPORTANT: never edit the assertions in the test file after step 3. Only the production code changes.

When done: `git log --oneline` -> paste the output into the PDF report, push to a PRIVATE GitHub/GitLab repo.
