package org.practice.lld.notifyme;

public class PushObserver implements NotificationAlertObserver {
    String user;

    public PushObserver(String user) {
        this.user = user;
    }

    @Override
    public void update(String product) {
        System.out.println("Hi "+user+ "! Product " + product+" is back in stock, hurry now!")  ;
    }
}
