//package org.practice.lld.notiftyme;
//
//import java.util.ArrayList;
//import java.util.List;
//
//public class BookObservableImpl implements ProductObservable{
//    List<NotificationAlertObserver> observerList = new ArrayList<>();
//    private int stockCount = 0;
//    @Override
//    public void subscribe(NotificationAlertObserver observer) {
//        observerList.add(observer);
//    }
//
//    @Override
//    public void unsubscribe(NotificationAlertObserver observer) {
//        observerList.remove(observer);
//    }
//
//    @Override
//    public void notifyObservers(String product) {
//        for(NotificationAlertObserver observer : observerList) {
//            observer.update(product);
//        }
//    }
//
//    public void setStock(String product, int n) {
//        int oldStock = this.stockCount;
//        stockCount += n;
//        if(oldStock == 0 && n > 0) {
//            notifyObservers(product);
//        }
//    }
//}
