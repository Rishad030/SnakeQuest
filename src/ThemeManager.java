import java.awt.Color;

public class ThemeManager {

    public static Color backgroundColor = Color.BLACK;
    public static Color snakeColor = Color.GREEN;
    public static Color foodColor = Color.RED;

    public static void setTheme(String theme) {

        if (theme.equals("Classic Retro")) {

            backgroundColor = Color.BLACK;
            snakeColor = Color.GREEN;
            foodColor = Color.RED;

        }

        else if (theme.equals("Neon")) {

            backgroundColor = new Color(20, 0, 40);
            snakeColor = Color.CYAN;
            foodColor = Color.MAGENTA;

        }

        else if (theme.equals("Dark Mode")) {

            backgroundColor = new Color(30, 30, 30);
            snakeColor = Color.WHITE;
            foodColor = Color.ORANGE;

        }

        else if (theme.equals("Nature Theme")) {

            backgroundColor = new Color(220, 240, 200);
            snakeColor = new Color(30, 120, 40);
            foodColor = Color.RED;

        }
    }
}

