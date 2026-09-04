package dao;

import modele.pieces.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PieceDAO {

    public static void sauvegarderPiece(Piece piece) {
        String sql = "INSERT OR REPLACE INTO pieces (id, nom, type, superficie) VALUES (?, ?, ?, ?)";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            // CORRECTION : Utiliser setString au lieu de setInt
            pstmt.setString(1, piece.getId());
            pstmt.setString(2, piece.getNom());
            pstmt.setString(3, getTypePieceBD(piece));
            pstmt.setDouble(4, 0.0);

            pstmt.executeUpdate();
            System.out.println("✅ [PieceDAO] Pièce sauvegardée: " + piece.getNom() + " (ID: " + piece.getId() + ")");

        } catch (SQLException e) {
            System.err.println("❌ [PieceDAO] Erreur sauvegarde: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public static List<Piece> chargerToutesLesPieces() {
        List<Piece> pieces = new ArrayList<>();
        String sql = "SELECT id, nom, type FROM pieces";

        try (Connection conn = DatabaseManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Piece piece = creerPieceDepuisResultSet(rs);
                if (piece != null) {
                    pieces.add(piece);
                }
            }

            System.out.println("✅ [PieceDAO] " + pieces.size() + " pièces chargées depuis BD");

        } catch (SQLException e) {
            System.err.println("❌ [PieceDAO] Erreur chargement: " + e.getMessage());
            e.printStackTrace();
        }
        return pieces;
    }

    private static Piece creerPieceDepuisResultSet(ResultSet rs) throws SQLException {
        // CORRECTION : Utiliser getString pour l'ID
        String id = rs.getString("id");
        String nom = rs.getString("nom");
        String type = rs.getString("type");

        System.out.println("🔍 [PieceDAO] Chargement pièce: " + nom + " (ID: " + id + ", Type: " + type + ")");

        switch (type.toUpperCase()) {
            case "SALON":
                return new Salon(id, nom);
            case "CUISINE":
                return new Cuisine(id, nom);
            case "CHAMBRE":
                return new Chambre(id, nom);
            case "SALLE DE BAIN":
            case "SALLEDEBAIN":
            case "SALLE_DE_BAIN":  // Ajouté cette option
                return new SalleDebain(id, nom);
            case "COULOIR":
                return new Couloir(id, nom);
            default:
                System.out.println("⚠️ [PieceDAO] Type inconnu: " + type + ", création Salon par défaut");
                return new Salon(id, nom);
        }
    }

    private static String getTypePieceBD(Piece piece) {
        if (piece instanceof Salon) return "SALON";
        if (piece instanceof Cuisine) return "CUISINE";
        if (piece instanceof Chambre) return "CHAMBRE";
        if (piece instanceof SalleDebain) return "SALLE_DE_BAIN";  // Standardisé
        if (piece instanceof Couloir) return "COULOIR";
        return "AUTRE";
    }

    public static void supprimerPiece(String id) {
        String sql = "DELETE FROM pieces WHERE id = ?";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, id);
            int rowsDeleted = pstmt.executeUpdate();
            System.out.println("✅ [PieceDAO] " + rowsDeleted + " pièce(s) supprimée(s) ID: " + id);

        } catch (SQLException e) {
            System.err.println("❌ [PieceDAO] Erreur suppression: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public static boolean pieceExiste(String id) {
        String sql = "SELECT COUNT(*) FROM pieces WHERE id = ?";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, id);
            ResultSet rs = pstmt.executeQuery();
            return rs.next() && rs.getInt(1) > 0;

        } catch (SQLException e) {
            System.err.println("❌ [PieceDAO] Erreur vérification: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    public static String getIdPieceParNom(String nom) {
        String sql = "SELECT id FROM pieces WHERE nom = ? LIMIT 1";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, nom);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getString("id");
            }

        } catch (SQLException e) {
            System.err.println("❌ [PieceDAO] Erreur recherche ID pièce: " + e.getMessage());
            e.printStackTrace();
        }

        return null;
    }


    public static void verifierTablePieces() {
        try (Connection conn = DatabaseManager.getConnection();
             Statement stmt = conn.createStatement()) {

            System.out.println("\n🔍 [PieceDAO] VÉRIFICATION TABLE PIECES");
            System.out.println("========================================");

            // Vérifier si la table existe
            ResultSet tables = conn.getMetaData().getTables(null, null, "pieces", null);
            if (!tables.next()) {
                System.out.println("❌ Table 'pieces' n'existe pas!");
                return;
            }

            // Compter les enregistrements
            ResultSet rs = stmt.executeQuery("SELECT COUNT(*) as count FROM pieces");
            if (rs.next()) {
                System.out.println("📊 Pièces dans la table: " + rs.getInt("count"));
            }

            // Lister les pièces
            rs = stmt.executeQuery("SELECT id, nom, type FROM pieces");
            System.out.println("📋 Liste des pièces:");
            while (rs.next()) {
                System.out.println("  - " + rs.getString("nom") +
                        " (ID: " + rs.getString("id") +
                        ", Type: " + rs.getString("type") + ")");
            }

            System.out.println("========================================\n");

        } catch (SQLException e) {
            System.err.println("❌ [PieceDAO] Erreur vérification table: " + e.getMessage());
            e.printStackTrace();
        }
    }
}