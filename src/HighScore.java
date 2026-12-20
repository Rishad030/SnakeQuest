import java.io.*;

public class HighScore {

    private static final String FILE_NAME = "highscore.txt";

    public static int loadHighScore() {

        try {

            File file = new File(FILE_NAME);

            if (!file.exists()) {
                return 0;
            }

            BufferedReader reader = new BufferedReader(
                new FileReader(file)
            );

            int score = Integer.parseInt(reader.readLine());

            reader.close();

            return score;

        } catch (Exception e) {

            return 0;
        }
    }

    public static void saveHighScore(int score) {

        try {

            FileWriter writer = new FileWriter(FILE_NAME);

            writer.write(String.valueOf(score));

            writer.close();

        } catch (IOException e) {

            System.out.println("Error saving high score!");
        }
    }
}

