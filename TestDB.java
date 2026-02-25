import java.sql.*;
import com.tournament.util.DatabaseConnection;

public class TestDB {
    public static void main(String[] args) throws Exception {
        try (Connection conn = DatabaseConnection.getConnection();
                Statement stmt = conn.createStatement()) {

            System.out.println("--- PLAYERS ---");
            ResultSet rs = stmt.executeQuery("SELECT * FROM players");
            while (rs.next()) {
                System.out.println("Player ID=" + rs.getInt("id") + " Name=" + rs.getString("name"));
            }
            rs.close();

            System.out.println("--- USERS ---");
            rs = stmt.executeQuery("SELECT * FROM users");
            while (rs.next()) {
                System.out.println("User ID=" + rs.getInt("id") + " Username=" + rs.getString("username"));
            }
        }
    }
}
