import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class GameHistoryManager {

    public static String getGameHistory(String playerName) {

        StringBuilder history = new StringBuilder();

        String sql =
            "SELECT g.difficulty, g.attempts, " +
            "g.time_taken, g.result, g.played_at " +
            "FROM game_history g " +
            "JOIN players p ON g.player_id = p.player_id " +
            "WHERE p.player_name = ? " +
            "ORDER BY g.played_at DESC";

        try (Connection con = DatabaseManager.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, playerName);

            try (ResultSet rs = ps.executeQuery()) {

                history.append("===== YOUR GAME HISTORY =====\n\n");

                int count = 1;

                while (rs.next()) {

                    history.append("Game ").append(count++).append("\n");
                    history.append("Difficulty: ")
                           .append(rs.getString("difficulty")).append("\n");

                    history.append("Attempts: ")
                           .append(rs.getInt("attempts")).append("\n");

                    history.append("Time: ")
                           .append(rs.getInt("time_taken"))
                           .append(" seconds\n");

                    history.append("Result: ")
                           .append(rs.getString("result")).append("\n");

                    history.append("Date: ")
                           .append(rs.getTimestamp("played_at"))
                           .append("\n\n");
                }

                if (count == 1) {
                    history.append("No games found.");
                }
            }

        } catch (Exception e) {
            return "Unable to load game history: " + e.getMessage();
        }

        return history.toString();
    }
}