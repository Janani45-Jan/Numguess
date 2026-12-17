
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseManager {

    private static final String URL =
            "jdbc:mysql://localhost:3306/number_guessing_game";

    private static final String USER =
            "root";

    private static final String PASSWORD =
            "Janu@8248";

    public static Connection getConnection()
            throws SQLException {

        return DriverManager.getConnection(
                URL, USER, PASSWORD);
    }

    public static void main(String[] args) {

        try {
            Connection connection = getConnection();

            System.out.println(
                    "MySQL Connected Successfully!");

            System.out.println(
                    "Database: " +
                    connection.getCatalog());

            connection.close();

        } catch (SQLException e) {
            System.out.println(
                    "Database connection failed!");
            e.printStackTrace();
        }
    }
}
