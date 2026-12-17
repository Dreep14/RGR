package controller;

import model.TemperatureSensor;
import view.BigThermometerView;

import javax.swing.Timer;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

public class ThermometerController {
    private static final double INITIAL_TEMPERATURE = 20.0;
    private final TemperatureSensor model;
    private final BigThermometerView view;
    private final Timer automaticTimer;

    public ThermometerController(TemperatureSensor model, BigThermometerView view) {
        this.model = model;
        this.view = view;
        model.addObserver(view);
        automaticTimer = new Timer(1000, event -> model.measure());
        initListeners();
    }

    private void initListeners() {
        view.addMeasureListener(event -> model.measure());
        view.addAutoToggleListener(event -> {
            if (automaticTimer.isRunning()) {
                automaticTimer.stop();
                view.setAutoMode(false);
            } else {
                automaticTimer.start();
                view.setAutoMode(true);
            }
        });
        view.addResetListener(event -> {
            automaticTimer.stop();
            view.setAutoMode(false);
            model.reset(INITIAL_TEMPERATURE);
        });
        view.addWindowClosingListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent event) {
                automaticTimer.stop();
            }
        });
    }

    public void start() {
        view.showTemperature(model.getCurrentTemperature());
        view.setVisible(true);
    }
}
