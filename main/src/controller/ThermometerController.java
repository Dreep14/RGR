package controller;

import model.TemperatureSensor;
import view.BigThermometerView;

import javax.swing.*;

public class ThermometerController {
    private static final double INITIAL_TEMP = 20.0;

    private final TemperatureSensor model;
    private final BigThermometerView view;
    private final Timer autoTimer;

    public ThermometerController(TemperatureSensor model, BigThermometerView view) {
        this.model = model;
        this.view = view;

        this.model.addObserver(this.view);
        this.autoTimer = new Timer(1000, e -> this.model.measure());

        initListeners();
    }

    private void initListeners() {
        view.addMeasureListener(e -> model.measure());

        view.addAutoToggleListener(e -> {
            if (autoTimer.isRunning()) {
                autoTimer.stop();
                view.setAutoButtonText(false);
            } else {
                autoTimer.start();
                view.setAutoButtonText(true);
            }
        });

        view.addResetListener(e -> model.reset(INITIAL_TEMP));
    }

    public void start() {
        view.setVisible(true);
    }
}