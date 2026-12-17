
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class GameDataManager {

    public static void saveGame(
            String playerName,
            String difficulty,
            int attempts,
            int timeTaken,
            String result) {

        Connection connection = null;

        try {
            connection = DatabaseManager.getConnection();

            // Start database transaction
            connection.setAutoCommit(false);

            // Step 1: Insert player if new, otherwise find existing player
            String playerSQL =
                    "INSERT INTO players (player_name) VALUES (?) " +
                    "ON DUPLICATE KEY UPDATE " +
                    "player_id = LAST_INSERT_ID(player_id)";

            int playerId;

            try (PreparedStatement ps =
                         connection.prepareStatement(
                                 playerSQL,
                                 PreparedStatement.RETURN_GENERATED_KEYS)) {

                ps.setString(1, playerName);
                ps.executeUpdate();

                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (!rs.next()) {
                        throw new SQLException(
                                "Could not retrieve player ID.");
                    }

                    playerId = rs.getInt(1);
                }
            }

            // Step 2: Save game history
            String historySQL =
                    "INSERT INTO game_history " +
                    "(player_id, difficulty, attempts, time_taken, result) " +
                    "VALUES (?, ?, ?, ?, ?)";

            try (PreparedStatement ps =
                         connection.prepareStatement(historySQL)) {

                ps.setInt(1, playerId);
                ps.setString(2, difficulty);
                ps.setInt(3, attempts);
                ps.setInt(4, timeTaken);
                ps.setString(5, result);

                ps.executeUpdate();
            }

            // Step 3: Update player statistics
            int win = result.equalsIgnoreCase("WIN") ? 1 : 0;
            int loss = result.equalsIgnoreCase("LOSS") ? 1 : 0;

            String updateSQL =
                    "UPDATE players SET " +
                    "total_games = total_games + 1, " +
                    "total_wins = total_wins + ?, " +
                    "total_losses = total_losses + ? " +
                    "WHERE player_id = ?";

            try (PreparedStatement ps =
                         connection.prepareStatement(updateSQL)) {

                ps.setInt(1, win);
                ps.setInt(2, loss);
                ps.setInt(3, playerId);

                ps.executeUpdate();
            }

            // Save all changes together
            connection.commit();

            System.out.println("Game result saved successfully!");

        } catch (SQLException e) {

            System.out.println("Unable to save game result.");

            if (connection != null) {
                try {
                    connection.rollback();
                } catch (SQLException rollbackError) {
                    rollbackError.printStackTrace();
                }
            }

            e.printStackTrace();

        } finally {

            if (connection != null) {
                try {
                    connection.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
    }
}
