import javax.swing.*;
import java.awt.*;

public class Main extends JFrame {
    private JButton simulatorBtn;

    public Main() {
        setTitle("Fleet Highway Simulator");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(400, 200);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        Frame();
    }
    private void Frame() {
        // Header
        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(new Color(240, 240, 240));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel titleLabel = new JLabel("Fleet Highway Simulator");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
        titleLabel.setForeground(Color.BLACK);

        headerPanel.add(titleLabel);
        // Button panel
        JPanel buttonPanel = new JPanel();
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(20, 50, 20, 50));

        simulatorBtn = new JButton("Launch Highway Simulator");
        simulatorBtn.setFont(new Font("Arial", Font.PLAIN, 14));
        simulatorBtn.setFocusPainted(false);
        simulatorBtn.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        simulatorBtn.addActionListener(e -> launchSimulator());
        buttonPanel.add(simulatorBtn);
        // Layout
        add(headerPanel, BorderLayout.NORTH);
        add(buttonPanel, BorderLayout.CENTER);
    }
    private void launchSimulator() {
        SwingUtilities.invokeLater(() -> {
            new Simulator().setVisible(true);
            this.dispose();
        });
    }
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new Main().setVisible(true);
        });
    }
}