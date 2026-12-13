package org.practice.lld.parkinglot;

public class CardPayment implements PaymentStrategy {
    @Override
    public void pay(double amount) {
        System.out.println("Paying "+ amount+ " via Card");
    }
}
