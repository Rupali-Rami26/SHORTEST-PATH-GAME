package game;

import javax.swing.*;
import java.awt.*;

public class StartScreen extends JFrame {

    public StartScreen() {
        setTitle("Shortest Path Challenge");
        setSize(600, 400);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JLabel title = new JLabel("Shortest Path Challenge", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 28));

        JButton startButton = new JButton("▶ START GAME");
        startButton.setFont(new Font("Arial", Font.BOLD, 18));

        startButton.addActionListener(e -> {
            dispose();
            new GameScreen();
        });

        setLayout(new BorderLayout());
        add(title, BorderLayout.CENTER);
        add(startButton, BorderLayout.SOUTH);

        setVisible(true);
    }
}
