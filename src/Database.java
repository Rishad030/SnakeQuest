import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;

public class Database {

    private static final String URL = "jdbc:sqlite:snakequest.db";

    public static Connection connect() {

        try {
            return DriverManager.getConnection(URL);
        } catch (Exception e) {
            System.out.println("Database connection failed: " + e.getMessage());
            return null;
        }
    }

    public static void createTable() {

        String sql = """
                CREATE TABLE IF NOT EXISTS game_stats (
                    id INTEGER PRIMARY KEY,
                    latest_score INTEGER,
                    highest_score INTEGER
                )
                """;

        try (Connection con = connect();
             Statement stmt = con.createStatement()) {

            stmt.execute(sql);

            stmt.executeUpdate(
                    "INSERT OR IGNORE INTO game_stats "
                    + "(id, latest_score, highest_score) "
                    + "VALUES (1, 0, 0)"
            );

        } catch (Exception e) {
            System.out.println("Table creation error: " + e.getMessage());
        }
    }

    public static void saveGame(int score) {

        String sql = """
                UPDATE game_stats
                SET latest_score = ?,
                    highest_score = MAX(highest_score, ?)
                WHERE id = 1
                """;

        try (Connection con = connect();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, score);
            ps.setInt(2, score);

            ps.executeUpdate();

        } catch (Exception e) {
            System.out.println("Save error: " + e.getMessage());
        }
    }

    public static String getGameHistory() {

        String result = "";

        String sql = """
                SELECT latest_score, highest_score
                FROM game_stats
                WHERE id = 1
                """;

        try (Connection con = connect();
             Statement stmt = con.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            if (rs.next()) {

                int latestScore = rs.getInt("latest_score");
                int highestScore = rs.getInt("highest_score");

                result = "===== GAME HISTORY =====\n\n"
                        + "Latest Score: " + latestScore + "\n"
                        + "Highest Score: " + highestScore;
            }

        } catch (Exception e) {
            result = "Unable to load game history.";
            System.out.println("History error: " + e.getMessage());
        }

        return result;
    }
}
