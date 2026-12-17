package observer;

public interface Observer {
    void update(double currentTemperature, double delta, boolean changed, boolean reset);
}
