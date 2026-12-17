package view;

import model.TemperatureSensor;
import observer.Observer;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class BigThermometerView extends JFrame implements Observer {
    private final ThermometerPanel thermometerPanel = new ThermometerPanel();
    private final JLabel temperatureLabel = new JLabel("20.00 °C", SwingConstants.CENTER);
    private final JLabel statusLabel = new JLabel("Готов к измерению", SwingConstants.CENTER);
    private final JTextArea logArea = new JTextArea(14, 30);
    private final JButton measureButton = new JButton("Снять показания");
    private final JButton autoButton = new JButton("Автоопрос: ВЫКЛ");
    private final JButton resetButton = new JButton("Сбросить к 20 °C");
    private final DateTimeFormatter timeFormat = DateTimeFormatter.ofPattern("HH:mm:ss");

    public BigThermometerView() {
        super("Большой термометр — MVC и Observer");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(12, 12));
        ((JComponent) getContentPane()).setBorder(new EmptyBorder(12, 12, 12, 12));

        add(thermometerPanel, BorderLayout.WEST);
        JPanel right = new JPanel(new BorderLayout(8, 8));
        JPanel heading = new JPanel(new GridLayout(2, 1, 4, 4));
        temperatureLabel.setFont(new Font("SansSerif", Font.BOLD, 32));
        statusLabel.setFont(new Font("SansSerif", Font.PLAIN, 14));
        heading.add(temperatureLabel);
        heading.add(statusLabel);
        right.add(heading, BorderLayout.NORTH);

        logArea.setEditable(false);
        logArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        JScrollPane scroll = new JScrollPane(logArea);
        scroll.setBorder(BorderFactory.createTitledBorder("Журнал измерений"));
        right.add(scroll, BorderLayout.CENTER);

        JPanel buttons = new JPanel(new GridLayout(3, 1, 6, 6));
        buttons.add(measureButton);
        buttons.add(autoButton);
        buttons.add(resetButton);
        right.add(buttons, BorderLayout.SOUTH);
        add(right, BorderLayout.CENTER);

        pack();
        setMinimumSize(new Dimension(700, 530));
        setLocationRelativeTo(null);
    }

    @Override
    public void update(double currentTemperature, double delta, boolean changed, boolean reset) {
        if (!SwingUtilities.isEventDispatchThread()) {
            SwingUtilities.invokeLater(() -> update(currentTemperature, delta, changed, reset));
            return;
        }
        showTemperature(currentTemperature);
        String time = LocalTime.now().format(timeFormat);
        if (reset) {
            statusLabel.setText("Температура сброшена");
            statusLabel.setForeground(new Color(55, 90, 150));
            appendLog("[%s] Сброс показания: %.2f °C%n", time, currentTemperature);
        } else if (changed) {
            statusLabel.setText(String.format("Температура изменена: Δ = %+.3f °C", delta));
            statusLabel.setForeground(new Color(0, 125, 55));
            appendLog("[%s] Δ = %+.3f °C — обновлено: %.2f °C%n", time, delta, currentTemperature);
        } else {
            statusLabel.setText(String.format("Изменение меньше порога: |Δ| = %.3f °C", Math.abs(delta)));
            statusLabel.setForeground(new Color(160, 90, 0));
            appendLog("[%s] Δ = %+.3f °C — показание без изменений: %.2f °C%n", time, delta, currentTemperature);
        }
    }

    public void showTemperature(double temperature) {
        thermometerPanel.setTemperature(temperature);
        temperatureLabel.setText(String.format("%.2f °C", temperature));
    }

    private void appendLog(String format, Object... args) {
        logArea.append(String.format(format, args));
        logArea.setCaretPosition(logArea.getDocument().getLength());
    }

    public void setAutoMode(boolean enabled) {
        autoButton.setText(enabled ? "Автоопрос: ВКЛ" : "Автоопрос: ВЫКЛ");
    }

    public void addMeasureListener(ActionListener listener) { measureButton.addActionListener(listener); }
    public void addAutoToggleListener(ActionListener listener) { autoButton.addActionListener(listener); }
    public void addResetListener(ActionListener listener) { resetButton.addActionListener(listener); }
    public void addWindowClosingListener(java.awt.event.WindowListener listener) { addWindowListener(listener); }

    private static class ThermometerPanel extends JPanel {
        private double temperature = 20.0;

        ThermometerPanel() {
            setPreferredSize(new Dimension(270, 470));
            setBackground(Color.WHITE);
        }

        void setTemperature(double temperature) {
            this.temperature = temperature;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int cx = getWidth() / 2 - 15;
            int top = 35;
            int tubeW = 42;
            int bulbD = 82;
            int bulbY = getHeight() - 42 - bulbD;
            int bottom = bulbY - 8;
            int scaleTop = top + 20;
            int scaleBottom = bottom - 8;
            int scaleHeight = scaleBottom - scaleTop;
            double ratio = (temperature - TemperatureSensor.MIN_TEMP) /
                    (TemperatureSensor.MAX_TEMP - TemperatureSensor.MIN_TEMP);
            ratio = Math.max(0.0, Math.min(1.0, ratio));
            int liquidTop = scaleBottom - (int) Math.round(ratio * scaleHeight);
            int innerW = tubeW - 14;

            g.setColor(new Color(235, 240, 245));
            g.fill(new RoundRectangle2D.Double(cx - tubeW / 2.0, top, tubeW, bulbY - top + 35, tubeW, tubeW));
            g.fill(new Ellipse2D.Double(cx - bulbD / 2.0, bulbY, bulbD, bulbD));

            Color liquid = temperature < 0 ? new Color(40, 145, 220) :
                    temperature < 25 ? new Color(245, 145, 30) : new Color(220, 55, 55);
            g.setColor(liquid);
            g.fill(new RoundRectangle2D.Double(cx - innerW / 2.0, liquidTop, innerW,
                    Math.max(0, bulbY + 27 - liquidTop), innerW, innerW));
            int innerBulb = bulbD - 16;
            g.fill(new Ellipse2D.Double(cx - innerBulb / 2.0, bulbY + 8, innerBulb, innerBulb));

            g.setColor(new Color(75, 85, 95));
            g.setStroke(new BasicStroke(3f));
            g.draw(new RoundRectangle2D.Double(cx - tubeW / 2.0, top, tubeW, bulbY - top + 35, tubeW, tubeW));
            g.draw(new Ellipse2D.Double(cx - bulbD / 2.0, bulbY, bulbD, bulbD));

            g.setFont(new Font("SansSerif", Font.BOLD, 12));
            for (int t = (int) TemperatureSensor.MIN_TEMP; t <= (int) TemperatureSensor.MAX_TEMP; t += 10) {
                int y = scaleBottom - (int) Math.round(((t - TemperatureSensor.MIN_TEMP) /
                        (TemperatureSensor.MAX_TEMP - TemperatureSensor.MIN_TEMP)) * scaleHeight);
                g.drawLine(cx + tubeW / 2, y, cx + tubeW / 2 + 12, y);
                g.drawString(t + "°", cx + tubeW / 2 + 17, y + 4);
            }
            for (int t = -25; t <= 45; t += 10) {
                double r = (t - TemperatureSensor.MIN_TEMP) / (TemperatureSensor.MAX_TEMP - TemperatureSensor.MIN_TEMP);
                int y = scaleBottom - (int) Math.round(r * scaleHeight);
                g.drawLine(cx + tubeW / 2, y, cx + tubeW / 2 + 7, y);
            }

            String value = String.format("%.1f°", temperature);
            g.setFont(new Font("SansSerif", Font.BOLD, 15));
            FontMetrics fm = g.getFontMetrics();
            g.setColor(Color.WHITE);
            g.drawString(value, cx - fm.stringWidth(value) / 2, bulbY + bulbD / 2 + fm.getAscent() / 2 - 2);
            g.dispose();
        }
    }
}
