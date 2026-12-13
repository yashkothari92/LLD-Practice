package org.practice.lld.notifyme;

public interface ProductObservable {
    void subscribe(NotificationAlertObserver observer);
    void unsubscribe(NotificationAlertObserver observer);
    void notifyObservers();
}
