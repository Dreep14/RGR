package view;

import model.TemperatureSensor;
import observer.Observer;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionListener;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class BigThermometerView extends JFrame implements Observer {
    private final ThermometerPanel thermometerPanel = new ThermometerPanel();
    private final JLabel tempValueLabel = new JLabel("20.00 °C", SwingConstants.CENTER);
    private final JLabel statusLabel = new JLabel("Ожидание замера...", SwingConstants.CENTER);
    private final JTextArea logArea = new JTextArea(14, 30);

    private final JButton measureButton = new JButton("Снять показания");
    private final JButton autoToggleButton = new JButton("Авто-опрос: ВЫКЛ");
    private final JButton resetButton = new JButton("Сброс (20.0 °C)");

    private final DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm:ss");

    public BigThermometerView() {
        setTitle("РГР №16 — Большой термометр (MVC + Observer)");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(12, 12));
        ((JComponent) getContentPane()).setBorder(new EmptyBorder(12, 12, 12, 12));

        add(thermometerPanel, BorderLayout.WEST);

        JPanel rightPanel = new JPanel(new BorderLayout(10, 10));

        JPanel headerPanel = new JPanel(new GridLayout(2, 1, 4, 4));
        tempValueLabel.setFont(new Font("SansSerif", Font.BOLD, 34));
        statusLabel.setFont(new Font("SansSerif", Font.PLAIN, 14));
        headerPanel.add(tempValueLabel);
        headerPanel.add(statusLabel);
        rightPanel.add(headerPanel, BorderLayout.NORTH);

        logArea.setEditable(false);
        logArea.setFont(new Font("Monospaced", Font.PLAIN, 13));
        JScrollPane scrollPane = new JScrollPane(logArea);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Журнал изменений датчика"));
        rightPanel.add(scrollPane, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new GridLayout(3, 1, 6, 6));
        buttonPanel.add(measureButton);
        buttonPanel.add(autoToggleButton);
        buttonPanel.add(resetButton);
        rightPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(rightPanel, BorderLayout.CENTER);

        pack();
        setMinimumSize(new Dimension(680, 520));
        setLocationRelativeTo(null);
    }

    @Override
    public void update(double currentTemp, double rawDelta, int sign, boolean changed) {
        thermometerPanel.setTemperature(currentTemp);
        tempValueLabel.setText(String.format("%.2f °C", currentTemp));

        String time = LocalTime.now().format(timeFormatter);
        String signStr = sign >= 0 ? "+" : "-";

        if (rawDelta == 0.0 && changed) {
            statusLabel.setText("Сброс датчика выполнен");
            statusLabel.setForeground(new Color(60, 60, 60));
            appendLog("[%s] Сброс -> %.2f °C%n", time, currentTemp);
            return;
        }

        if (changed) {
            statusLabel.setText(String.format("Температура изменилась (%s%.3f >= 0.5)", signStr, rawDelta));
            statusLabel.setForeground(new Color(0, 128, 0));
            appendLog("[%s] Δ=%s%.3f | ИЗМЕНЕНО -> %.2f °C%n", time, signStr, rawDelta, currentTemp);
        } else {
            statusLabel.setText(String.format("Без изменений (%.3f < 0.5)", rawDelta));
            statusLabel.setForeground(new Color(160, 80, 0));
            appendLog("[%s] Δ=%s%.3f | игнорировано (%.2f °C)%n", time, signStr, rawDelta, currentTemp);
        }
    }

    private void appendLog(String format, Object... args) {
        logArea.append(String.format(format, args));
        logArea.setCaretPosition(logArea.getDocument().getLength());
    }

    public void setAutoButtonText(boolean running) {
        autoToggleButton.setText(running ? "Авто-опрос: ВКЛ" : "Авто-опрос: ВЫКЛ");
    }

    public void addMeasureListener(ActionListener listener) {
        measureButton.addActionListener(listener);
    }

    public void addAutoToggleListener(ActionListener listener) {
        autoToggleButton.addActionListener(listener);
    }

    public void addResetListener(ActionListener listener) {
        resetButton.addActionListener(listener);
    }

    // Внутренний класс для отрисовки самого термометра
    private static class ThermometerPanel extends JPanel {
        private double temperature = 20.0;

        public ThermometerPanel() {
            setPreferredSize(new Dimension(260, 480));
            setBackground(Color.WHITE);
        }

        public void setTemperature(double temperature) {
            this.temperature = temperature;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int width = getWidth();
            int height = getHeight();

            int tubeWidth = 44;
            int bulbDiameter = 86;
            int topMargin = 40;
            int bottomMargin = 35;

            int centerX = width / 2;
            int tubeX = centerX - tubeWidth / 2;
            int bulbY = height - bottomMargin - bulbDiameter;
            int tubeHeight = bulbY - topMargin + 20;

            g2.setColor(new Color(235, 240, 245));
            g2.fill(new RoundRectangle2D.Double(tubeX, topMargin, tubeWidth, tubeHeight, tubeWidth, tubeWidth));
            g2.fill(new Ellipse2D.Double(centerX - bulbDiameter / 2.0, bulbY, bulbDiameter, bulbDiameter));

            Color liquidColor;
            if (temperature <= 0) {
                liquidColor = new Color(33, 150, 243);
            } else if (temperature < 25) {
                liquidColor = new Color(255, 152, 0);
            } else {
                liquidColor = new Color(244, 67, 54);
            }

            double min = TemperatureSensor.getMinTemp();
            double max = TemperatureSensor.getMaxTemp();
            double clamped = Math.max(min, Math.min(max, temperature));
            double ratio = (clamped - min) / (max - min);

            int scaleTop = topMargin + 30;
            int scaleBottom = bulbY - 10;
            int scaleHeight = scaleBottom - scaleTop;
            int liquidTopY = scaleBottom - (int) (ratio * scaleHeight);

            int innerWidth = tubeWidth - 16;
            int innerX = centerX - innerWidth / 2;

            g2.setColor(liquidColor);
            g2.fill(new RoundRectangle2D.Double(innerX, liquidTopY, innerWidth, (bulbY + 20) - liquidTopY, innerWidth, innerWidth));

            int innerBulb = bulbDiameter - 16;
            g2.fill(new Ellipse2D.Double(centerX - innerBulb / 2.0, bulbY + 8, innerBulb, innerBulb));

            g2.setColor(new Color(80, 90, 100));
            g2.setStroke(new BasicStroke(3f));
            g2.draw(new RoundRectangle2D.Double(tubeX, topMargin, tubeWidth, tubeHeight, tubeWidth, tubeWidth));
            g2.draw(new Ellipse2D.Double(centerX - bulbDiameter / 2.0, bulbY, bulbDiameter, bulbDiameter));

            g2.setFont(new Font("SansSerif", Font.BOLD, 12));
            for (int t = (int) min; t <= (int) max; t += 10) {
                double r = (t - min) / (max - min);
                int y = scaleBottom - (int) (r * scaleHeight);

                g2.setStroke(new BasicStroke(2f));
                g2.drawLine(tubeX + tubeWidth, y, tubeX + tubeWidth + 14, y);
                g2.drawString(t + " °C", tubeX + tubeWidth + 20, y + 5);
            }

            g2.setStroke(new BasicStroke(1f));
            for (int t = (int) min; t <= (int) max; t += 5) {
                if (t % 10 == 0) continue;
                double r = (t - min) / (max - min);
                int y = scaleBottom - (int) (r * scaleHeight);
                g2.drawLine(tubeX + tubeWidth, y, tubeX + tubeWidth + 8, y);
            }

            g2.setColor(Color.WHITE);
            g2.setFont(new Font("SansSerif", Font.BOLD, 16));
            String text = String.format("%.1f°", temperature);
            FontMetrics fm = g2.getFontMetrics();
            int textX = centerX - fm.stringWidth(text) / 2;
            int textY = bulbY + bulbDiameter / 2 + fm.getAscent() / 2 - 2;
            g2.drawString(text, textX, textY);

            g2.dispose();
        }
    }
}