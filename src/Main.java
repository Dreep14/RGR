import controller.ThermometerController;
import model.TemperatureSensor;
import view.BigThermometerView;

import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            TemperatureSensor model = new TemperatureSensor(20.0);
            BigThermometerView view = new BigThermometerView();
            ThermometerController controller = new ThermometerController(model, view);
            controller.start();
        });
    }
}
