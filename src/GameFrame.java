import javax.swing.*;
import java.awt.*;

public class GameFrame extends JFrame {

    public GameFrame() {

        setTitle("Snake Quest");
        setSize(800, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        showMainMenu();
    }

    public void showMainMenu() {

        JPanel panel = new JPanel();

        panel.setBackground(ThemeManager.backgroundColor);
        panel.setLayout(null);

        JLabel title = new JLabel("SNAKE QUEST");
        title.setFont(new Font("Arial", Font.BOLD, 45));
        title.setForeground(ThemeManager.snakeColor);
        title.setBounds(210, 100, 400, 60);

        JButton startButton = new JButton("START GAME");
        startButton.setBounds(300, 250, 200, 45);

        JButton themeButton = new JButton("THEME");
        themeButton.setBounds(300, 320, 200, 45);

        JButton historyButton = new JButton("GAME HISTORY");
        historyButton.setBounds(300, 380, 200, 45);

        JButton exitButton = new JButton("EXIT");
        exitButton.setBounds(300, 450, 200, 45);

        panel.add(title);
        panel.add(startButton);
        panel.add(themeButton);
        panel.add(historyButton);
        panel.add(exitButton);

        startButton.addActionListener(e -> {

            GamePanel gamePanel = new GamePanel(
                    () -> showMainMenu()
            );

            setContentPane(gamePanel);
            revalidate();
            repaint();

            gamePanel.requestFocusInWindow();
        });

        themeButton.addActionListener(e -> {

            String[] themes = {
                    "Classic Retro",
                    "Neon",
                    "Dark Mode",
                    "Nature Theme"
            };

            String selected = (String) JOptionPane.showInputDialog(
                    this,
                    "Choose Your Theme",
                    "Theme Selection",
                    JOptionPane.PLAIN_MESSAGE,
                    null,
                    themes,
                    themes[0]
            );

            if (selected != null) {

                ThemeManager.setTheme(selected);

                showMainMenu();
            }
        });

        historyButton.addActionListener(e -> {

            String history = Database.getGameHistory();

            JTextArea textArea = new JTextArea(history);
            textArea.setEditable(false);

            JScrollPane scrollPane = new JScrollPane(textArea);
            scrollPane.setPreferredSize(new Dimension(400, 300));

            JOptionPane.showMessageDialog(
                    this,
                    scrollPane,
                    "Game History",
                    JOptionPane.INFORMATION_MESSAGE
            );
        });

        exitButton.addActionListener(e -> System.exit(0));

        setContentPane(panel);
        revalidate();
        repaint();
    }
}
