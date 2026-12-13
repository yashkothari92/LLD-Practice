package org.practice.lld.notifyme;

public class App {
    static void main() {
        ProductObservableImpl iPhone = new ProductObservableImpl("iPhone");
        ProductObservableImpl book = new ProductObservableImpl("Book");

        NotificationAlertObserver dan = new PushObserver("Dan");
        NotificationAlertObserver julie = new PushObserver("Julie");
        NotificationAlertObserver sam = new PushObserver("Sam");

        iPhone.subscribe(dan);
        iPhone.subscribe(julie);
        book.subscribe(sam);

        iPhone.setStock(5);
        iPhone.setStock(5);
        iPhone.setStock(0);
        iPhone.setStock(3);
        book.setStock(2);

        iPhone.subscribe(dan);
        iPhone.setStock(0);
        iPhone.setStock(3);
    }
}
