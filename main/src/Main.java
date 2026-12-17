import java.util.ArrayList;
import java.util.List;

interface Observer {
    void update(double temperature);
}

interface Observable {
    void registerObserver(Observer o);
    void removeObserver(Observer o);
    void notifyObservers();
}

class TemperatureSensor implements Observable {
    private List<Observer> observers;
    private double currentTemperature;

    public TemperatureSensor(double initialTemperature) {
        this.observers = new ArrayList<>();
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

    public void measure() {
        double change = (Math.random() * 2) - 1.0;

        if (Math.abs(change) >= 0.5) {
            currentTemperature += change;
            System.out.printf("Датчик: Зафиксировано изменение на %.2f. Новая температура: %.2f°C%n",
                    change, currentTemperature);
            notifyObservers();
        } else {
            System.out.printf("Датчик: Изменение (%.2f) слишком мало. Температура не меняется.%n", change);
        }
    }
}

class BigThermometer implements Observer {
    @Override
    public void update(double temperature) {
        System.out.println("=====================================");
        System.out.printf("||  БОЛЬШОЙ ТЕРМОМЕТР: %.2f°C       ||%n", temperature);
        System.out.println("=====================================");
    }
}

public class Main {
    public static void main(String[] args) {
        TemperatureSensor sensor = new TemperatureSensor(20.0);

        BigThermometer thermometer = new BigThermometer();

        sensor.registerObserver(thermometer);

        for (int i = 1; i <= 10; i++) {
            System.out.println("\n--- Цикл измерения " + i + " ---");
            sensor.measure();

            try {
                Thread.sleep(500);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
    }
}