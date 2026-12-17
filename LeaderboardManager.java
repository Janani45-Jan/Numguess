
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class LeaderboardManager {

    public static String getLeaderboard() {

        StringBuilder leaderboard = new StringBuilder();

        String sql = "SELECT player_name, total_games, total_wins, " +
                     "total_losses FROM players " +
                     "ORDER BY total_wins DESC, total_games ASC LIMIT 10";

        try (Connection con = DatabaseManager.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            leaderboard.append("===== TOP 10 PLAYERS =====\n\n");

            int rank = 1;

            while (rs.next()) {

                leaderboard.append(rank++)
                    .append(". ")
                    .append(rs.getString("player_name"))
                    .append(" | Wins: ")
                    .append(rs.getInt("total_wins"))
                    .append(" | Games: ")
                    .append(rs.getInt("total_games"))
                    .append(" | Losses: ")
                    .append(rs.getInt("total_losses"))
                    .append("\n");
            }

            if (rank == 1) {
                leaderboard.append("No players found.");
            }

        } catch (Exception e) {
            return "Unable to load leaderboard: " + e.getMessage();
        }

        return leaderboard.toString();
    }
}
