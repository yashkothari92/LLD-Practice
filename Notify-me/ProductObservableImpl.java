package org.practice.lld.notifyme;

import java.util.ArrayList;
import java.util.List;

public class ProductObservableImpl implements ProductObservable {
    private final List<NotificationAlertObserver> observerList = new ArrayList<>();
    private int stockCount = 0;
    String name;

    public ProductObservableImpl(String name) {
        this.name = name;
    }

    @Override
    public void subscribe(NotificationAlertObserver observer) {
        observerList.add(observer);
    }

    @Override
    public void unsubscribe(NotificationAlertObserver observer) {
        observerList.remove(observer);
    }

    @Override
    public void notifyObservers() {
        for(NotificationAlertObserver observer : observerList) {
            observer.update(this.name);
        }
        observerList.clear();
    }

    public void setStock(int n) {
        int oldStock = this.stockCount;
        stockCount = n;
        if(oldStock == 0 && n > 0) {
            notifyObservers();
        }
    }
}
