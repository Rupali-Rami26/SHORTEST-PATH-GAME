package game;

import javax.swing.*;
import java.awt.*;

public class GameScreen extends JFrame {

    public GameScreen() {
        setTitle("Shortest Path Game");
        setSize(900, 650);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JLabel infoLabel = new JLabel("", SwingConstants.CENTER);
        infoLabel.setFont(new Font("Arial", Font.BOLD, 16));
        infoLabel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        setLayout(new BorderLayout());
        add(infoLabel, BorderLayout.NORTH);

        GraphPanel panel = new GraphPanel(this, infoLabel);
        add(panel, BorderLayout.CENTER);

        setVisible(true);
    }
}
