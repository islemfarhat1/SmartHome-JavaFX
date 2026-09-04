package dao;

import modele.utilisateurs.*;
import modele.appareils.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UtilisateurDAO {


    public static Utilisateur authentifier(String email, String motDePasse) {
        String sql = "SELECT id, nom, email, type FROM utilisateurs WHERE email = ? AND mot_de_passe = ?";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, email);
            pstmt.setString(2, motDePasse);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                String type = rs.getString("type");
                String idStr = String.valueOf(rs.getInt("id"));

                if ("PARENT".equalsIgnoreCase(type)) {
                    return new Parent(idStr, rs.getString("nom"), rs.getString("email"));
                } else {
                    return new Enfant(idStr, rs.getString("nom"), rs.getString("email"));
                }
            }

        } catch (SQLException e) {
            System.err.println("[DAO] Erreur authentification: " + e.getMessage());
        }
        return null;
    }

    public static boolean creerUtilisateur(String nom, String email, String motDePasse, String type) {
        String sql = "INSERT INTO utilisateurs (nom, email, mot_de_passe, type) VALUES (?, ?, ?, ?)";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, nom);
            pstmt.setString(2, email);
            pstmt.setString(3, motDePasse);
            pstmt.setString(4, type.toUpperCase());

            int rows = pstmt.executeUpdate();
            return rows > 0;

        } catch (SQLException e) {
            System.err.println("[DAO] Erreur création utilisateur: " + e.getMessage());
            return false;
        }
    }

    public static List<Utilisateur> getAllUtilisateurs() {
        List<Utilisateur> users = new ArrayList<>();
        String sql = "SELECT id, nom, email, type FROM utilisateurs ORDER BY nom";

        try (Connection conn = DatabaseManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                String idStr = String.valueOf(rs.getInt("id"));

                if ("PARENT".equalsIgnoreCase(rs.getString("type"))) {
                    users.add(new Parent(idStr, rs.getString("nom"), rs.getString("email")));
                } else {
                    users.add(new Enfant(idStr, rs.getString("nom"), rs.getString("email")));
                }
            }

        } catch (SQLException e) {
            System.err.println("[DAO] Erreur récupération utilisateurs: " + e.getMessage());
        }
        return users;
    }

    public static boolean utilisateurExiste(String email) {
        String sql = "SELECT COUNT(*) as count FROM utilisateurs WHERE email = ?";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, email);
            ResultSet rs = pstmt.executeQuery();

            return rs.next() && rs.getInt("count") > 0;

        } catch (SQLException e) {
            System.err.println("[DAO] Erreur vérification: " + e.getMessage());
            return false;
        }
    }



    public boolean ajouterAppareil(Appareil appareil, int idPiece) {
        String sql = "INSERT INTO appareils (nom, type, etat, id_piece) VALUES (?, ?, ?, ?)";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setString(1, appareil.getNom());
            pstmt.setString(2, appareil.getType());
            pstmt.setString(3, appareil.getEtat());
            pstmt.setInt(4, idPiece);

            int rows = pstmt.executeUpdate();

            if (rows > 0) {
                ResultSet rs = pstmt.getGeneratedKeys();
                if (rs.next()) {
                    // On ne peut pas appeler setId() car l'interface ne l'a pas
                    // L'ID sera géré par la base de données
                    System.out.println("[DAO] Appareil ajouté avec ID généré: " + rs.getInt(1));
                }
            }

            return rows > 0;

        } catch (SQLException e) {
            System.err.println("[DAO] Erreur ajout appareil: " + e.getMessage());
            return false;
        }
    }

    public boolean modifierAppareil(int id, Appareil appareil, int nouvellePiece) {
        String sql = "UPDATE appareils SET nom = ?, type = ?, etat = ?, id_piece = ? WHERE id = ?";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, appareil.getNom());
            pstmt.setString(2, appareil.getType());
            pstmt.setString(3, appareil.getEtat());
            pstmt.setInt(4, nouvellePiece);
            pstmt.setInt(5, id);

            int rows = pstmt.executeUpdate();
            return rows > 0;

        } catch (SQLException e) {
            System.err.println("[DAO] Erreur modification appareil: " + e.getMessage());
            return false;
        }
    }

    public boolean supprimerAppareil(int id) {
        String sql = "DELETE FROM appareils WHERE id = ?";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, id);
            int rows = pstmt.executeUpdate();
            return rows > 0;

        } catch (SQLException e) {
            System.err.println("[DAO] Erreur suppression appareil: " + e.getMessage());
            return false;
        }
    }

    public List<Appareil> getAllAppareils() {
        List<Appareil> appareils = new ArrayList<>();
        String sql = "SELECT id, nom, type, etat, id_piece FROM appareils";

        try (Connection conn = DatabaseManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                String id = String.valueOf(rs.getInt("id"));
                String nom = rs.getString("nom");
                String type = rs.getString("type");
                String etat = rs.getString("etat");
                int idPiece = rs.getInt("id_piece");

                // Créer l'appareil selon son type
                Appareil appareil = creerAppareilParType(id, nom, type);
                if (appareil != null) {
                    // Configurer l'état de l'appareil
                    if ("ALLUME".equalsIgnoreCase(etat) || "ACTIF".equalsIgnoreCase(etat)) {
                        appareil.activer();
                    } else {
                        appareil.desactiver();
                    }
                    appareils.add(appareil);
                }
            }

        } catch (SQLException e) {
            System.err.println("[DAO] Erreur récupération appareils: " + e.getMessage());
        }

        return appareils;
    }

    private Appareil creerAppareilParType(String id, String nom, String type) {
        // IMPORTANT: Vous devez avoir ces classes dans votre projet
        // Elles doivent implémenter l'interface Appareil

        switch(type.toUpperCase()) {
            case "LUMIERE":
            case "LUMIÈRE":
                // return new Lumiere(id, nom);

            case "TELEVISION":
            case "TÉLÉVISION":
            case "TV":
                // return new Television(id, nom);

            case "CLIMATISATION":
                // return new Climatisation(id, nom);

            case "CAMERA":
            case "CAMÉRA":
                // return new Camera(id, nom);

            case "PORTEINTELLIGENTE":
            case "PORTE_INTELLIGENTE":
                // return new PorteIntelligente(id, nom);

            default:
                System.err.println("[DAO] Type d'appareil inconnu ou classe non implémentée: " + type);
                return null;
        }
    }

    // Méthode utilitaire pour récupérer la consommation (si nécessaire)
    private double getConsommationPourType(String type) {
        switch(type.toUpperCase()) {
            case "LUMIERE": return 0.015; // 15W
            case "TELEVISION": return 0.120; // 120W
            case "CLIMATISATION": return 0.850; // 850W
            case "CAMERA": return 0.010; // 10W
            case "PORTEINTELLIGENTE": return 0.005; // 5W
            default: return 0.050; // 50W par défaut
        }
    }

    // Méthode pour récupérer un appareil par ID
    public Appareil getAppareilById(int id) {
        String sql = "SELECT id, nom, type, etat, id_piece FROM appareils WHERE id = ?";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                String idStr = String.valueOf(rs.getInt("id"));
                String nom = rs.getString("nom");
                String type = rs.getString("type");
                String etat = rs.getString("etat");

                Appareil appareil = creerAppareilParType(idStr, nom, type);
                if (appareil != null) {
                    if ("ALLUME".equalsIgnoreCase(etat) || "ACTIF".equalsIgnoreCase(etat)) {
                        appareil.activer();
                    } else {
                        appareil.desactiver();
                    }
                }
                return appareil;
            }

        } catch (SQLException e) {
            System.err.println("[DAO] Erreur récupération appareil par ID: " + e.getMessage());
        }

        return null;
    }

    // Méthode pour récupérer les appareils d'une pièce spécifique
    public List<Appareil> getAppareilsParPiece(int idPiece) {
        List<Appareil> appareils = new ArrayList<>();
        String sql = "SELECT id, nom, type, etat FROM appareils WHERE id_piece = ?";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, idPiece);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                String id = String.valueOf(rs.getInt("id"));
                String nom = rs.getString("nom");
                String type = rs.getString("type");
                String etat = rs.getString("etat");

                Appareil appareil = creerAppareilParType(id, nom, type);
                if (appareil != null) {
                    if ("ALLUME".equalsIgnoreCase(etat) || "ACTIF".equalsIgnoreCase(etat)) {
                        appareil.activer();
                    } else {
                        appareil.desactiver();
                    }
                    appareils.add(appareil);
                }
            }

        } catch (SQLException e) {
            System.err.println("[DAO] Erreur récupération appareils par pièce: " + e.getMessage());
        }

        return appareils;
    }
}