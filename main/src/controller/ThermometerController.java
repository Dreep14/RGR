package controller;

import model.TemperatureSensor;
import view.BigThermometerView;

public class ThermometerController {
    private final TemperatureSensor model;
    private final BigThermometerView view;

    public ThermometerController(TemperatureSensor model, BigThermometerView view) {
        this.model = model;
        this.view = view;
    }

    public void init() {
        // Наблюдатель: View подписывается на Model
        model.registerObserver(view);
        view.update(model.getCurrentTemperature());
    }

    public void run(int cycles) {
        for (int i = 1; i <= cycles; i++) {
            System.out.println("\n--- Цикл измерения " + i + " ---");
            model.measure();
            try {
                Thread.sleep(500);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }
}