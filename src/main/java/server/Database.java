package server;

import java.sql.*;
import java.util.LinkedHashMap;
import java.util.Map;

public class Database {
    private Connection connection;

    public Database() {
        try {
            connection = DriverManager.getConnection("jdbc:sqlite:users.db");
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public boolean authenticate(String login, String password) {
        String query = "SELECT * FROM users WHERE login = ? AND password = ?";
        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setString(1, login);
            stmt.setString(2, password);
            return stmt.executeQuery().next();
        } catch (SQLException e) {
            return false;
        }
    }

    public void updateLeaderboard(String winner, String loser) {
        try {
            PreparedStatement winStmt = connection.prepareStatement("UPDATE users SET points = points + 1 WHERE login = ?");
            winStmt.setString(1, winner);
            winStmt.executeUpdate();

            PreparedStatement loseStmt = connection.prepareStatement("UPDATE users SET points = points - 1 WHERE login = ?");
            loseStmt.setString(1, loser);
            loseStmt.executeUpdate();
        } catch (SQLException ignored) {
        }
    }

    public Map<String, Integer> getLeaderboard() {
        Map<String, Integer> leaderboard = new LinkedHashMap<>();
        String query = "SELECT login, points FROM users ORDER BY points DESC";
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            while (rs.next()) {
                leaderboard.put(rs.getString("login"), rs.getInt("points"));
            }
        } catch (SQLException ignored) {
        }
        return leaderboard;
    }
}