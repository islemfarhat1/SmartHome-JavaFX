package dao;

import modele.utilisateurs.UtilisateurAuth;
import java.sql.*;
import java.util.Optional;


public class DatabaseAuthAdapter {

    // Méthode qui synchronise votre système avec SQLite
    public static void synchroniserUtilisateur(String username, String email, String password, String role) {
        String sql = """
            INSERT OR REPLACE INTO utilisateurs (username, email, password, role)
            VALUES (?, ?, ?, ?)
            """;

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, username);
            pstmt.setString(2, email);
            pstmt.setString(3, password); // À hasher en production
            pstmt.setString(4, role.toUpperCase());

            pstmt.executeUpdate();
            System.out.println("[DB Adapter] ✅ Utilisateur " + username + " synchronisé avec SQLite");

        } catch (SQLException e) {
            System.err.println("[DB Adapter] ❌ Erreur synchronisation: " + e.getMessage());
        }
    }

    // Méthode pour vérifier les credentials dans SQLite (en parallèle de votre système)
    public static Optional<UtilisateurAuth> verifierCredentials(String username, String password) {
        String sql = "SELECT username, email, role FROM utilisateurs WHERE username = ? AND password = ?";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, username);
            pstmt.setString(2, password);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return Optional.of(new UtilisateurAuth(
                        rs.getString("username"),
                        password, // On garde le mot de passe en clair pour votre système
                        rs.getString("role"),
                        rs.getString("email")
                ));
            }

        } catch (SQLException e) {
            System.err.println("[DB Adapter] Erreur vérification: " + e.getMessage());
        }

        return Optional.empty();
    }

    // Méthode pour sauvegarder l'historique IA
    public static void sauvegarderInteractionIA(String username, String question, String reponse, String modeMaison) {
        String sql = """
            INSERT INTO historique_ia (username, question, reponse, mode_maison)
            VALUES (?, ?, ?, ?)
            """;

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, username);
            pstmt.setString(2, question);
            pstmt.setString(3, reponse);
            pstmt.setString(4, modeMaison);

            pstmt.executeUpdate();
            System.out.println("[DB Adapter] 💾 Interaction IA sauvegardée pour " + username);

        } catch (SQLException e) {
            System.err.println("[DB Adapter] Erreur sauvegarde IA: " + e.getMessage());
        }
    }

    // Méthode pour récupérer l'historique d'un utilisateur
    public static String getHistoriqueIA(String username, int limit) {
        StringBuilder historique = new StringBuilder();
        String sql = """
            SELECT question, reponse, timestamp 
            FROM historique_ia 
            WHERE username = ? 
            ORDER BY timestamp DESC 
            LIMIT ?
            """;

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, username);
            pstmt.setInt(2, limit);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                historique.append("Q: ").append(rs.getString("question")).append("\n");
                historique.append("R: ").append(rs.getString("reponse")).append("\n");
                historique.append("---\n");
            }

        } catch (SQLException e) {
            System.err.println("[DB Adapter] Erreur récupération historique: " + e.getMessage());
        }

        return historique.toString();
    }
}