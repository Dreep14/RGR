package model;

import observer.Observable;
import observer.Observer;
import java.util.ArrayList;
import java.util.List;

public class TemperatureSensor implements Observable {
    private final List<Observer> observers = new ArrayList<>();
    private double currentTemperature;

    public TemperatureSensor(double initialTemperature) {
        this.currentTemperature = initialTemperature;
}

    @Override
    public void registerObserver(Observer o) {
        observers.add(o);
    }

    @Override
    public void removeObserver(Observer o) {
        observers.remove(o);
    }

    @Override
    public void notifyObservers() {
        for (Observer observer : observers) {
            observer.update(currentTemperature);
        }
    }

    public double getCurrentTemperature() {
        return currentTemperature;
    }

    // Имитация измерения: изменение от -1.0 до 1.0 через Math.random()
    public void measure() {
        double direction = Math.random() < 0.5 ? -1.0 : 1.0;
        double delta = direction * Math.random(); // от -1.0 до 1.0

        if (Math.abs(delta) >= 0.5) {
            currentTemperature += delta;
            System.out.printf("Датчик: изменение %+.2f -> температура %.2f°C%n", delta, currentTemperature);
            notifyObservers();
        } else {
            System.out.printf("Датчик: изменение %.2f слишком мало (< 0.5), реакции нет.%n", delta);
        }
    }
}
