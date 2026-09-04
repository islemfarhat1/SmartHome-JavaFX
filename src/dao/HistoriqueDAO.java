package dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class HistoriqueDAO {

    // ⭐ MÉTHODE SIMPLIFIÉE POUR ENREGISTRER UNE ACTION
    public static void enregistrerAction(String nomUtilisateur, String nomAppareil,
                                         String action, String ancienEtat, String nouvelEtat) {
        // Obtenir les IDs
        Integer userId = getIdUtilisateur(nomUtilisateur);
        Integer appareilId = getIdAppareil(nomAppareil);

        if (userId == null || appareilId == null) {
            System.err.println("[HistoriqueDAO] Impossible d'enregistrer: utilisateur ou appareil non trouvé");
            System.err.println("  Utilisateur: " + nomUtilisateur + " (id=" + userId + ")");
            System.err.println("  Appareil: " + nomAppareil + " (id=" + appareilId + ")");
            return;
        }

        // Sauvegarder dans la table historique_appareils
        String sql = "INSERT INTO historique_appareils (utilisateur_id, appareil_id, action, ancien_etat, nouvel_etat) " +
                "VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userId);
            pstmt.setInt(2, appareilId);
            pstmt.setString(3, action);
            pstmt.setString(4, ancienEtat);
            pstmt.setString(5, nouvelEtat);

            pstmt.executeUpdate();
            System.out.println("📝 [HistoriqueDAO] Action '" + action + "' sur '" + nomAppareil + "' par '" + nomUtilisateur + "'");

        } catch (SQLException e) {
            System.err.println("[HistoriqueDAO] Erreur enregistrement action: " + e.getMessage());
        }
    }

    // ⭐ MÉTHODE POUR OBENIR L'HISTORIQUE COMPLET
    public static List<String> obtenirHistoriqueComplet() {
        List<String> historique = new ArrayList<>();
        String sql = """
            SELECT h.timestamp, u.username, a.nom AS appareil, h.action, h.ancien_etat, h.nouvel_etat
            FROM historique_appareils h
            JOIN utilisateurs u ON h.utilisateur_id = u.id
            JOIN appareils a ON h.appareil_id = a.id
            ORDER BY h.timestamp DESC
            LIMIT 100
        """;

        try (Connection conn = DatabaseManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                String ligne = String.format("[%s] %s | %s: %s (%s → %s)",
                        rs.getString("timestamp").substring(0, 16),
                        rs.getString("username"),
                        rs.getString("appareil"),
                        rs.getString("action"),
                        rs.getString("ancien_etat"),
                        rs.getString("nouvel_etat")
                );
                historique.add(ligne);
            }

        } catch (SQLException e) {
            System.err.println("[HistoriqueDAO] Erreur récupération historique: " + e.getMessage());
        }

        return historique;
    }

    // ⭐ MÉTHODE POUR OBENIR L'HISTORIQUE D'UN APPAREIL
    public static List<String> obtenirHistoriqueAppareil(String nomAppareil) {
        List<String> historique = new ArrayList<>();
        String sql = """
            SELECT h.timestamp, u.nom, h.action, h.ancien_etat, h.nouvel_etat
            FROM historique_appareils h
            JOIN utilisateurs u ON h.utilisateur_id = u.id
            JOIN appareils a ON h.appareil_id = a.id
            WHERE a.nom = ?
            ORDER BY h.timestamp DESC
            LIMIT 50
        """;

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, nomAppareil);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                String ligne = String.format("[%s] %s: %s → %s (%s)",
                        rs.getString("timestamp").substring(0, 16),
                        rs.getString("nom"),
                        rs.getString("ancien_etat"),
                        rs.getString("nouvel_etat"),
                        rs.getString("action")
                );
                historique.add(ligne);
            }

        } catch (SQLException e) {
            System.err.println("[HistoriqueDAO] Erreur récupération appareil: " + e.getMessage());
        }

        return historique;
    }

    // ⭐ MÉTHODE POUR OBENIR L'ID D'UN APPAREIL
    public static Integer getIdAppareil(String nomAppareil) {
        String sql = "SELECT id FROM appareils WHERE nom = ? LIMIT 1";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, nomAppareil);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getInt("id");
            }

        } catch (SQLException e) {
            System.err.println("[HistoriqueDAO] Erreur recherche ID appareil: " + e.getMessage());
        }

        return null;
    }

    // ⭐ MÉTHODE POUR OBENIR L'ID D'UN UTILISATEUR
    public static Integer getIdUtilisateur(String nomUtilisateur) {
        String sql = "SELECT id FROM utilisateurs WHERE nom = ? LIMIT 1";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, nomUtilisateur);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getInt("id");
            }

        } catch (SQLException e) {
            System.err.println("[HistoriqueDAO] Erreur recherche ID utilisateur: " + e.getMessage());
        }

        return null;
    }

    // ⭐ MÉTHODE POUR COMPTER LE NOMBRE D'ACTIONS
    public static int obtenirNombreActions() {
        String sql = "SELECT COUNT(*) as count FROM historique_appareils";

        try (Connection conn = DatabaseManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            if (rs.next()) {
                return rs.getInt("count");
            }

        } catch (SQLException e) {
            System.err.println("[HistoriqueDAO] Erreur comptage: " + e.getMessage());
        }

        return 0;
    }

    // ⭐ MÉTHODES EXISTANTES POUR L'HISTORIQUE IA (à conserver)
    public static void sauvegarderConversation(int utilisateurId, String question, String reponse) {
        String sql = "INSERT INTO historique_ia (utilisateur_id, question, reponse) VALUES (?, ?, ?)";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, utilisateurId);
            pstmt.setString(2, question);
            pstmt.setString(3, reponse);
            pstmt.executeUpdate();

        } catch (SQLException e) {
            System.err.println("[Historique] Erreur sauvegarde conversation IA: " + e.getMessage());
        }
    }

    public static List<String> getDernieresConversations(int utilisateurId, int limite) {
        List<String> conversations = new ArrayList<>();
        String sql = "SELECT question, reponse, timestamp FROM historique_ia " +
                "WHERE utilisateur_id = ? ORDER BY timestamp DESC LIMIT ?";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, utilisateurId);
            pstmt.setInt(2, limite);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                conversations.add("Q: " + rs.getString("question"));
                conversations.add("R: " + rs.getString("reponse"));
                conversations.add("---");
            }

        } catch (SQLException e) {
            System.err.println("[Historique] Erreur récupération conversations IA: " + e.getMessage());
        }

        return conversations;
    }

    public static int getNombreConversations(int utilisateurId) {
        String sql = "SELECT COUNT(*) as count FROM historique_ia WHERE utilisateur_id = ?";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, utilisateurId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getInt("count");
            }

        } catch (SQLException e) {
            System.err.println("[Historique] Erreur comptage conversations IA: " + e.getMessage());
        }

        return 0;
    }
}