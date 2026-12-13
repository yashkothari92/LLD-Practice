package org.practice.lld.parkinglot;

public class CashPayment implements PaymentStrategy {
    @Override
    public void pay(double amount) {
        System.out.println("Paying "+amount+" via Cash");
    }
}
