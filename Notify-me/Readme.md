# Notify Me (Back-in-Stock Alert): Observer Pattern

## Problem
Users click "Notify me" on products (iPhone, a book). When a product's
stock goes from 0 to more than 0, every user waiting on that product
is told. Notification is one-shot: after being told, the user must
click "Notify me" again.

## Pattern
**Observer.** Many users wait on one product, and the product should
not know how each user is told.

## Classes and roles
| Class | Role |
|---|---|
| `ProductObservable` | Subject interface: `subscribe`, `unsubscribe`, `notifyObservers` |
| `ProductObservableImpl` | Concrete subject: has `name`, `stockCount`, `private final` observer list |
| `NotificationAlertObserver` | Observer interface: `update(String productName)` |
| `PushObserver` | Concrete observer: prints a push message for a user |
| `App` | Demo `main` |

## Key decisions
- **Notify only on the 0 → positive transition:** `old == 0 && n > 0`.
  Calling `setStock(5)` twice, or `setStock(0)`, does not notify.
- **Update state first, then notify**, so observers never see stale stock.
- **Product name lives only in the product** and is passed to
  `update(name)`. The observer stores just the user. This avoids the
  message saying the wrong product.
- **One product class, many instances**, not `IPhoneObservable` and
  `BookObservable`. They differ in data, not behavior.
- **One-shot:** notify everyone, then `observerList.clear()` *after*
  the loop. Removing inside the for-each throws
  `ConcurrentModificationException`.
- **`private final` list:** `private` forces use of `subscribe` and
  `unsubscribe`. `final` stops the reference being reassigned. It does
  not make the list immutable.

## Bugs I hit (and fixes)
- Called `setStock` on a brand-new product object, so its observer
  list was empty. Fix: reuse the same instance.
- Leftover debug prints in `notifyObservers`.
- Used `+=` inside a method named `setStock`. Fix: set the value, or
  rename to `addStock`.

## Extension
New channels (Email, SMS) are new classes implementing
`NotificationAlertObserver`. Nothing existing changes (Open/Closed).
Next step if channels grow: a `User` holding channel preferences.

## Run
Run `App.main`. Expected output:

```
Hi Dan! Product iPhone is back in stock, hurry now!
Hi Julie! Product iPhone is back in stock, hurry now!
Hi Sam! Product Book is back in stock, hurry now!
Hi Dan! Product iPhone is back in stock, hurry now!
```

## Not covered
Threading, persistence, async delivery via a queue, retries, templates.
