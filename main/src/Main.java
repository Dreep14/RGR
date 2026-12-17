import controller.ThermometerController;
import model.TemperatureSensor;
import view.BigThermometerView;

public class Main {
    public static void main(String[] args) {
        TemperatureSensor model = new TemperatureSensor(20.0);
        BigThermometerView view = new BigThermometerView();
        ThermometerController controller = new ThermometerController(model, view);

        controller.init();
        controller.run(10);
    }
}