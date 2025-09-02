package auth;

import database.DatabaseConnection;
import org.mindrot.jbcrypt.BCrypt;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class AccountManager {
    private final DatabaseConnection db;

    public AccountManager(DatabaseConnection db) {
        this.db = db;
        createTableIfNotExists();
    }

    // Tworzy tabelę, jeśli nie istnieje
    public void createTableIfNotExists() {
        String sql = """
            CREATE TABLE IF NOT EXISTS accounts (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                username TEXT UNIQUE NOT NULL,
                password TEXT NOT NULL
            )
            """;
        try (PreparedStatement pstat = db.getConnection().prepareStatement(sql)) {
            pstat.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    // Rejestracja nowego użytkownika
    public boolean register(String username, String password) {
        String hashedPassword = BCrypt.hashpw(password, BCrypt.gensalt());
        String sql = "INSERT INTO accounts (username, password) VALUES (?, ?)";

        try (PreparedStatement stmt = db.getConnection().prepareStatement(sql)) {
            stmt.setString(1, username);
            stmt.setString(2, hashedPassword);
            stmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.out.println("Fail: " + e.getMessage());
            return false;
        }
    }

    // Autoryzacja użytkownika
    public boolean authenticate(String username, String password) {
        String sql = "SELECT password FROM accounts WHERE username = ?";
        try (PreparedStatement pstmt = db.getConnection().prepareStatement(sql)) {
            pstmt.setString(1, username);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                String hashedPassword = rs.getString("password");
                return BCrypt.checkpw(password, hashedPassword);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return false;
    }

    // Pobranie konta po nazwie użytkownika
    public Account getAccount(String username) {
        String sql = "SELECT id, username FROM accounts WHERE username = ?";
        try (PreparedStatement pstmt = db.getConnection().prepareStatement(sql)) {
            pstmt.setString(1, username);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return new Account(rs.getInt("id"), rs.getString("username"));
            }
        } catch (SQLException e) {
            System.out.println("Fail: " + e.getMessage());
        }
        return null;
    }

    // Pobranie konta po ID
    public Account getAccount(int id) {
        String sql = "SELECT id, username FROM accounts WHERE id = ?";
        try (PreparedStatement pstmt = db.getConnection().prepareStatement(sql)) {
            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return new Account(rs.getInt("id"), rs.getString("username"));
            }
        } catch (SQLException e) {
            System.out.println("Fail: " + e.getMessage());
        }
        return null;
    }
}
