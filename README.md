# LLD-Practice
  
  Parking-lot
  
  
  Notify-me-observer
  
- Problem: the requirements in 4-5 lines.
- Pattern used and why: e.g. Observer, because many users wait on one product.
- Classes and roles: Product = subject, NotificationAlertObserver = observer, PushObserver = concrete observer.
- Key decisions and bugs you hit:
- Notify only on the 0 → positive transition.
- Update state first, then notify.
- Clear the list after the loop, not inside it (ConcurrentModificationException).
- Product name lives in the product only.
- Extensions: new channels = new observer classes (Open/Closed). 
- Next step: a User with channel preferences.
- How to run: the main class plus the expected output.
