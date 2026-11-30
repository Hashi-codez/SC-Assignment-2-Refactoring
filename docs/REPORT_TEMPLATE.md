# Report outline (3 pages) - fill in your own details

**Name / Roll no / Section:** ...
**Repository link (private):** ...

## 1. Code Smells and SOLID audit table
(copy from `AUDIT.md`)

## 2. New class diagram
(render `class-diagram.mmd` at https://mermaid.live and paste the image; or draw in draw.io)

## 3. Before and after
| Metric | Before (legacy) | After (refactored) |
|---|---|---|
| Lines in `OrderBillingEngine.java` | 160 | 95 |
| Lines in `processOrder()` | ~130 | 37 |
| Number of classes / interfaces | 1 | 17 (incl. `Main`) |
| Largest nested if-else chain | 4 chains in one method | none |
| Unit tests | 0 | 54 (51 safety + 3 extensibility) |
| Tests passing | - | 54 / 54 |

(Re-measure with NetBeans or `wc -l` and use YOUR numbers; also paste the Maven "Tests run" line.)

## 4. `git log --oneline`
(paste your output here)

## 5. Design decisions (2-3 lines each, helps in the viva)
- Why tests first
- Why Strategy + registry for payments and notifications
- Why the engine keeps the same public API
