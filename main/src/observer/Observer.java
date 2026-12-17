package observer;

public interface Observer {
    void update(double currentTemp, double rawDelta, int sign, boolean changed);
}