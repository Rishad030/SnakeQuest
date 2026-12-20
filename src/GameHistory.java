import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;

public class GameHistory {

    public static void saveRecord(String name, int score) {

        try {

            FileWriter writer = new FileWriter("gamehistory.txt", true);

            writer.write(
                name + " | " +
                score + " | " +
                LocalDateTime.now() + "\n"
            );

            writer.close();

        } catch (IOException e) {

            System.out.println("Error saving game history!");
        }
    }
}
