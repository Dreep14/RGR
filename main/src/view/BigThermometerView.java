package view;

import observer.Observer;

public class BigThermometerView implements Observer {

    @Override
    public void update(double temperature) {
        System.out.println("=========================================");
        System.out.printf("|         БОЛЬШОЙ ТЕРМОМЕТР: %6.2f°C   |%n", temperature);
        System.out.println("=========================================");
    }
}
