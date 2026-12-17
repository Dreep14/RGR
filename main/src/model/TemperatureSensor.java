package model;

import observer.Observable;
import observer.Observer;

import java.util.ArrayList;
import java.util.List;

public class TemperatureSensor implements Observable {
    private static final double MIN_TEMP = -30.0;
    private static final double MAX_TEMP = 50.0;
    private static final double THRESHOLD = 0.5;

    private double currentTemperature;
    private final List<Observer> observers = new ArrayList<>();

    public TemperatureSensor(double initialTemperature) {
        this.currentTemperature = initialTemperature;
    }

    @Override
    public void addObserver(Observer observer) {
        observers.add(observer);
    }

    @Override
    public void removeObserver(Observer observer) {
        observers.remove(observer);
    }

    @Override
    public void notifyObservers(double rawDelta, int sign, boolean changed) {
        for (Observer observer : observers) {
            observer.update(currentTemperature, rawDelta, sign, changed);
        }
    }

    public double getCurrentTemperature() {
        return currentTemperature;
    }

    public void measure() {
        double rawDelta = Math.random(); // от 0.0 до 1.0
        int sign = Math.random() < 0.5 ? -1 : 1; // понижение или повышение
        boolean changed = false;

        if (rawDelta >= THRESHOLD) {
            double nextTemp = currentTemperature + (rawDelta * sign);
            currentTemperature = Math.max(MIN_TEMP, Math.min(MAX_TEMP, nextTemp));
            changed = true;
        }

        notifyObservers(rawDelta, sign, changed);
    }

    public void reset(double temperature) {
        this.currentTemperature = Math.max(MIN_TEMP, Math.min(MAX_TEMP, temperature));
        notifyObservers(0.0, 1, true);
    }

    public static double getMinTemp() {
        return MIN_TEMP;
    }

    public static double getMaxTemp() {
        return MAX_TEMP;
    }
}