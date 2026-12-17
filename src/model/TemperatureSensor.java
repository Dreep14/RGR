package model;

import observer.Observable;
import observer.Observer;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public class TemperatureSensor implements Observable {
    public static final double MIN_TEMP = -30.0;
    public static final double MAX_TEMP = 50.0;
    public static final double THRESHOLD = 0.5;

    private final List<Observer> observers = new ArrayList<>();
    private double currentTemperature;

    public TemperatureSensor(double initialTemperature) {
        currentTemperature = clamp(initialTemperature);
    }

    @Override
    public void addObserver(Observer observer) {
        if (observer != null && !observers.contains(observer)) observers.add(observer);
    }

    @Override
    public void removeObserver(Observer observer) {
        observers.remove(observer);
    }

    @Override
    public void notifyObservers(double delta, boolean changed, boolean reset) {
        for (Observer observer : new ArrayList<>(observers)) {
            observer.update(currentTemperature, delta, changed, reset);
        }
    }

    public double getCurrentTemperature() {
        return currentTemperature;
    }

    // Случайное изменение от -1.0 до +1.0 градуса.
    public void measure() {
        double magnitude = ThreadLocalRandom.current().nextDouble(0.0, 1.0);
        double delta = ThreadLocalRandom.current().nextBoolean() ? magnitude : -magnitude;
        boolean changed = Math.abs(delta) >= THRESHOLD;

        if (changed) {
            double next = clamp(currentTemperature + delta);
            changed = Double.compare(next, currentTemperature) != 0;
            currentTemperature = next;
        }
        notifyObservers(delta, changed, false);
    }

    public void reset(double temperature) {
        currentTemperature = clamp(temperature);
        notifyObservers(0.0, true, true);
    }

    private double clamp(double value) {
        return Math.max(MIN_TEMP, Math.min(MAX_TEMP, value));
    }
}
