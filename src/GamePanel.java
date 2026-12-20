import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.Random;

public class GamePanel extends JPanel implements ActionListener {

    private static final int SCREEN_WIDTH = 800;
    private static final int SCREEN_HEIGHT = 480;
    private static final int UNIT_SIZE = 20;
    private static final int GAME_TOP = 80;
    private static final int GAME_UNITS =
            (SCREEN_WIDTH * SCREEN_HEIGHT) / (UNIT_SIZE * UNIT_SIZE);

    private static final int BASE_DELAY = 150;

    private final int[] x = new int[GAME_UNITS];
    private final int[] y = new int[GAME_UNITS];

    private int bodyParts;
    private int foodX;
    private int foodY;

    private int score = 0;
    private int highScore = 0;
    private int level = 1;

    private char direction = 'R';

    private boolean running = false;
    private boolean paused = false;
    private boolean recordSaved = false;

    private Timer timer;
    private Random random;

    private final Runnable onMainMenu;

    private JButton pauseButton;
    private JButton resumeButton;
    private JButton restartButton;
    private JButton mainMenuButton;

    private JButton upButton;
    private JButton downButton;
    private JButton leftButton;
    private JButton rightButton;

    public GamePanel(Runnable onMainMenu) {

        this.onMainMenu = onMainMenu;

        setPreferredSize(new Dimension(800, 600));
        setBackground(ThemeManager.backgroundColor);
        setLayout(null);
        setFocusable(true);

        random = new Random();

        highScore = HighScore.loadHighScore();

        createButtons();
        setupKeyboardControls();

        timer = new Timer(BASE_DELAY, this);

        startGame();
    }

    // Create buttons
    private void createButtons() {

        pauseButton = new JButton("PAUSE");
        resumeButton = new JButton("RESUME");
        restartButton = new JButton("RESTART");
        mainMenuButton = new JButton("MAIN MENU");

        upButton = new JButton("UP");
        downButton = new JButton("DOWN");
        leftButton = new JButton("LEFT");
        rightButton = new JButton("RIGHT");

        pauseButton.setBounds(20, 500, 90, 35);
        resumeButton.setBounds(120, 500, 100, 35);
        restartButton.setBounds(230, 500, 100, 35);
        mainMenuButton.setBounds(340, 500, 120, 35);

        upButton.setBounds(665, 485, 70, 35);
        downButton.setBounds(665, 555, 70, 35);
        leftButton.setBounds(590, 520, 70, 35);
        rightButton.setBounds(720, 520, 70, 35);

        add(pauseButton);
        add(resumeButton);
        add(restartButton);
        add(mainMenuButton);

        add(upButton);
        add(downButton);
        add(leftButton);
        add(rightButton);

        pauseButton.addActionListener(e -> pauseGame());
        resumeButton.addActionListener(e -> resumeGame());

        restartButton.addActionListener(e -> restartGame());

        mainMenuButton.addActionListener(e -> {
            timer.stop();
            saveGame();
            onMainMenu.run();
        });

        upButton.addActionListener(e -> changeDirection('U'));
        downButton.addActionListener(e -> changeDirection('D'));
        leftButton.addActionListener(e -> changeDirection('L'));
        rightButton.addActionListener(e -> changeDirection('R'));
    }

    // Keyboard controls
    private void setupKeyboardControls() {

        InputMap inputMap =
                getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);

        ActionMap actionMap = getActionMap();

        inputMap.put(KeyStroke.getKeyStroke("UP"), "moveUp");
        inputMap.put(KeyStroke.getKeyStroke("DOWN"), "moveDown");
        inputMap.put(KeyStroke.getKeyStroke("LEFT"), "moveLeft");
        inputMap.put(KeyStroke.getKeyStroke("RIGHT"), "moveRight");

        actionMap.put("moveUp", new AbstractAction() {
            public void actionPerformed(ActionEvent e) {
                changeDirection('U');
            }
        });

        actionMap.put("moveDown", new AbstractAction() {
            public void actionPerformed(ActionEvent e) {
                changeDirection('D');
            }
        });

        actionMap.put("moveLeft", new AbstractAction() {
            public void actionPerformed(ActionEvent e) {
                changeDirection('L');
            }
        });

        actionMap.put("moveRight", new AbstractAction() {
            public void actionPerformed(ActionEvent e) {
                changeDirection('R');
            }
        });
    }

    // Start new game
    private void startGame() {

        timer.stop();

        score = 0;
        level = 1;

        bodyParts = 3;
        direction = 'R';

        paused = false;
        running = true;
        recordSaved = false;

        resetSnake();
        newFood();

        timer.setDelay(BASE_DELAY);
        timer.start();

        updateButtons();
        repaint();
    }

    // Restart game
    private void restartGame() {

        timer.stop();
        saveGame();

        startGame();
    }

    // Reset snake position
    private void resetSnake() {

        bodyParts = 3;
        direction = 'R';

        for (int i = 0; i < bodyParts; i++) {

            x[i] = 100 - (i * UNIT_SIZE);
            y[i] = GAME_TOP + 100;
        }
    }

    // Generate food
    public void newFood() {

    boolean foodOnSnake;

    do {
        foodOnSnake = false;

        foodX = random.nextInt(SCREEN_WIDTH / UNIT_SIZE) * UNIT_SIZE;

        // Food only inside the game area
        foodY = GAME_TOP + random.nextInt(19) * UNIT_SIZE;

        // Check food is not on snake
        for (int i = 0; i < bodyParts; i++) {
            if (foodX == x[i] && foodY == y[i]) {
                foodOnSnake = true;
                break;
            }
        }

    } while (foodOnSnake);
}

    @Override
    public void paintComponent(Graphics g) {

        super.paintComponent(g);
        draw(g);
    }

    // Draw game screen
    private void draw(Graphics g) {

        // Scoreboard
        g.setColor(ThemeManager.snakeColor);
        g.setFont(new Font("Arial", Font.BOLD, 15));

        g.drawString("Score: " + score, 15, 30);
        g.drawString("High: " + highScore, 150, 30);
        g.drawString("Level: " + level, 290, 30);
        g.drawString("Goal: " + getLevelGoal(), 410, 30);
        g.drawString("Speed: " + getSpeedName(), 550, 30);

        // Game border
        g.setColor(ThemeManager.snakeColor);

        g.drawRect(
                0,
                GAME_TOP,
                SCREEN_WIDTH - 1,
                SCREEN_HEIGHT - 1
        );

        if (running) {

            // Food
            g.setColor(ThemeManager.foodColor);

            g.fillOval(
                    foodX,
                    foodY,
                    UNIT_SIZE,
                    UNIT_SIZE
            );

            // Snake
            for (int i = 0; i < bodyParts; i++) {

                if (i == 0) {

                    g.setColor(ThemeManager.snakeColor);

                } else {

                    g.setColor(
                            ThemeManager.snakeColor.darker()
                    );
                }

                g.fillRect(
                        x[i],
                        y[i],
                        UNIT_SIZE,
                        UNIT_SIZE
                );
            }

            drawLevelProgress(g);

        } else {

            g.setColor(ThemeManager.foodColor);
            g.setFont(new Font("Arial", Font.BOLD, 35));

            g.drawString(
                    "GAME OVER",
                    280,
                    250
            );

            g.setFont(new Font("Arial", Font.BOLD, 20));

            g.drawString(
                    "Final Score: " + score,
                    320,
                    290
            );
        }

        if (paused) {

            g.setColor(ThemeManager.foodColor);
            g.setFont(new Font("Arial", Font.BOLD, 35));

            g.drawString(
                    "PAUSED",
                    330,
                    250
            );
        }
    }

    // Level progress bar
    private void drawLevelProgress(Graphics g) {

        int barWidth = 200;
        int barHeight = 12;

        int progress = (score * barWidth) / getLevelGoal();

        g.setColor(ThemeManager.snakeColor.darker());
        g.fillRect(300, 55, barWidth, barHeight);

        g.setColor(ThemeManager.foodColor);
        g.fillRect(300, 55, progress, barHeight);

        g.setColor(ThemeManager.snakeColor);
        g.drawRect(300, 55, barWidth, barHeight);
    }

    @Override
    public void actionPerformed(ActionEvent e) {

        if (running && !paused) {

            move();
            checkFood();
            checkCollision();
        }

        repaint();
    }

    // Move snake
    private void move() {

        for (int i = bodyParts; i > 0; i--) {

            x[i] = x[i - 1];
            y[i] = y[i - 1];
        }

        switch (direction) {

            case 'U':
                y[0] -= UNIT_SIZE;
                break;

            case 'D':
                y[0] += UNIT_SIZE;
                break;

            case 'L':
                x[0] -= UNIT_SIZE;
                break;

            case 'R':
                x[0] += UNIT_SIZE;
                break;
        }
    }

    // Check food and increase score
    private void checkFood() {

        if (x[0] == foodX && y[0] == foodY) {

            bodyParts++;
            score++;

            newFood();

            // Update highest score
            if (score > highScore) {

                highScore = score;
                HighScore.saveHighScore(highScore);
            }

            // Level up
            if (level < 5 && score >= getLevelGoal()) {

                levelCompleted();
            }
        }
    }

    // Required score for each level
    private int getLevelGoal() {

        return level * 5;
    }

    // Speed name
    private String getSpeedName() {

        switch (level) {

            case 1:
                return "Easy";

            case 2:
                return "Normal";

            case 3:
                return "Medium";

            case 4:
                return "Hard";

            case 5:
                return "Very Hard";

            default:
                return "Very Hard";
        }
    }

    // Level completion
    private void levelCompleted() {

        timer.stop();

        int completedLevel = level;

        level++;

        // Score will not reset
        resetSnake();
        newFood();

        // Increase speed
        int newDelay = BASE_DELAY - ((level - 1) * 25);

        timer.setDelay(Math.max(40, newDelay));

        JOptionPane.showMessageDialog(
                this,
                "Level " + completedLevel + " Completed!\n"
                        + "Welcome to Level " + level + "\n"
                        + "Current Score: " + score + "\n"
                        + "Next Goal: " + getLevelGoal()
                        + "\nSpeed: " + getSpeedName(),
                "Level Up!",
                JOptionPane.INFORMATION_MESSAGE
        );

        timer.start();
        repaint();
    }

    // Change direction
    private void changeDirection(char newDirection) {

        if (!running || paused) {
            return;
        }

        if (newDirection == 'U' && direction != 'D') {
            direction = 'U';
        }

        else if (newDirection == 'D' && direction != 'U') {
            direction = 'D';
        }

        else if (newDirection == 'L' && direction != 'R') {
            direction = 'L';
        }

        else if (newDirection == 'R' && direction != 'L') {
            direction = 'R';
        }
    }

    // Check collision
    private void checkCollision() {

        if (x[0] < 0
                || x[0] >= SCREEN_WIDTH
                || y[0] < GAME_TOP
                || y[0] >= GAME_TOP + SCREEN_HEIGHT) {

            endGame();
            return;
        }

        for (int i = 1; i < bodyParts; i++) {

            if (x[0] == x[i] && y[0] == y[i]) {

                endGame();
                return;
            }
        }
    }

    // Pause game
    private void pauseGame() {

        if (running && !paused) {

            paused = true;
            timer.stop();

            updateButtons();
            repaint();
        }
    }

    // Resume game
    private void resumeGame() {

        if (running && paused) {

            paused = false;
            timer.start();

            updateButtons();
            repaint();
        }
    }

    // Update button status
    private void updateButtons() {

        pauseButton.setEnabled(running && !paused);
        resumeButton.setEnabled(running && paused);

        upButton.setEnabled(running && !paused);
        downButton.setEnabled(running && !paused);
        leftButton.setEnabled(running && !paused);
        rightButton.setEnabled(running && !paused);
    }

    // Game over
    private void endGame() {

        running = false;
        timer.stop();

        saveGame();

        updateButtons();
        repaint();
    }

    // Save latest score
    private void saveGame() {

        if (!recordSaved) {

            Database.saveGame(score);
            recordSaved = true;
        }
    }
}
