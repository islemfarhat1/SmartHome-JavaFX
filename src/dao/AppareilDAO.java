package dao;

import java.sql.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import modele.appareils.*;


public class AppareilDAO {


    public static boolean sauvegarderAppareil(Appareil appareil, String piece) {
        String sql = """
            INSERT OR REPLACE INTO appareils 
            (nom, type, piece, etat, consommation, parametres, date_installation) 
            VALUES (?, ?, ?, ?, ?, ?, ?)
        """;

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            System.out.println("🔄 [AppareilDAO] Sauvegarde: " + appareil.getNom());

            pstmt.setString(1, appareil.getNom());
            pstmt.setString(2, appareil.getType());
            pstmt.setString(3, piece != null && !piece.isEmpty() ? piece : "Non assigné");
            pstmt.setString(4, appareil.estActif() ? "ALLUMÉ" : "ÉTEINT");
            pstmt.setDouble(5, calculerConsommation(appareil));
            pstmt.setString(6, construireParametres(appareil));

            // Date d'installation
            String dateInstall = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
            pstmt.setString(7, dateInstall);

            int rows = pstmt.executeUpdate();

            if (rows > 0) {
                System.out.println("✅ [AppareilDAO] " + appareil.getNom() + " sauvegardé");
                return true;
            }

            return false;

        } catch (SQLException e) {
            System.err.println("❌ [AppareilDAO] Erreur sauvegarde: " + e.getMessage());
            return false;
        }
    }

    /**
     * ✅ CALCULER LA CONSOMMATION (en Watts)
     */
    private static double calculerConsommation(Appareil appareil) {
        if (!appareil.estActif()) {
            return 0.0;
        }

        if (appareil instanceof Lumiere) {
            Lumiere l = (Lumiere) appareil;
            return 50.0 * (l.getLuminosite() / 100.0);
        } else if (appareil instanceof Climatisation) {
            return 1500.0;
        } else if (appareil instanceof Television) {
            return 300.0;
        } else if (appareil instanceof Camera) {
            return 200.0;
        } else if (appareil instanceof PorteIntelligente) {
            return 50.0;
        }

        return 100.0;
    }

    /**
     * ✅ CONSTRUIRE LES PARAMÈTRES
     */
    private static String construireParametres(Appareil appareil) {
        StringBuilder params = new StringBuilder();

        if (appareil instanceof Lumiere) {
            Lumiere l = (Lumiere) appareil;
            params.append("luminosite=").append(l.getLuminosite()).append("%");

        } else if (appareil instanceof Climatisation) {
            Climatisation c = (Climatisation) appareil;
            params.append("temperature=").append(c.getTemperatureConsigne()).append("°C,");
            params.append("mode=").append(c.getMode().toString());

        } else if (appareil instanceof Television) {
            Television tv = (Television) appareil;
            params.append("canal=").append(tv.getCanalActuel()).append(",");
            params.append("volume=").append(tv.getVolume()).append("%");

        } else if (appareil instanceof Camera) {
            Camera cam = (Camera) appareil;
            params.append("enregistrement=").append(cam.estEnEnregistrement());

        } else if (appareil instanceof PorteIntelligente) {
            PorteIntelligente porte = (PorteIntelligente) appareil;
            // ✅ CORRECTION : utiliser isVerrouillee() au lieu de estVerrouillee()
            params.append("verrouillee=").append(porte.isVerrouillee());
            params.append(",type=").append(porte.getTypeVerrou());
        }

        return params.toString();
    }

    /**
     * ✅ SYNCHRONISER TOUS LES APPAREILS
     */
    public static void synchroniserTousLesAppareils(modele.Maison maison) {
        System.out.println("\n🔄 [AppareilDAO] SYNCHRONISATION GLOBALE");
        System.out.println("═".repeat(50));

        int compteur = 0;
        int reussis = 0;

        for (Appareil appareil : maison.getAppareils().obtenirTousLesAppareils()) {
            compteur++;
            String piece = appareil.getPiece();

            if (piece == null || piece.isEmpty()) {
                piece = "Non assigné";
            }

            if (sauvegarderAppareil(appareil, piece)) {
                reussis++;
            }
        }

        System.out.println("═".repeat(50));
        System.out.println("✅ Synchronisation : " + reussis + "/" + compteur + " appareils");

        afficherTousLesAppareils();
    }


    public static boolean appareilExiste(String nom) {
        String sql = "SELECT nom FROM appareils WHERE nom = ?";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, nom);
            ResultSet rs = pstmt.executeQuery();

            return rs.next();

        } catch (SQLException e) {
            System.err.println("❌ [AppareilDAO] Erreur vérification: " + e.getMessage());
            return false;
        }
    }


    public static void afficherTousLesAppareils() {
        String sql = "SELECT nom, type, piece, etat, consommation FROM appareils ORDER BY piece, nom";

        try (Connection conn = DatabaseManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            System.out.println("\n📋 APPAREILS EN BASE DE DONNÉES");
            System.out.println("═".repeat(70));

            int count = 0;
            while (rs.next()) {
                count++;
                System.out.printf("%d. %-20s | %-15s | %-15s | %-8s | %.1fW\n",
                        count,
                        rs.getString("nom"),
                        rs.getString("type"),
                        rs.getString("piece"),
                        rs.getString("etat"),
                        rs.getDouble("consommation")
                );
            }

            System.out.println("═".repeat(70));
            System.out.println("📊 Total: " + count + " appareil(s)\n");

        } catch (SQLException e) {
            System.err.println("❌ [AppareilDAO] Erreur liste: " + e.getMessage());
        }
    }


    public static boolean supprimerAppareil(String nom) {
        String sql = "DELETE FROM appareils WHERE nom = ?";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, nom);
            int rows = pstmt.executeUpdate();

            if (rows > 0) {
                System.out.println("🗑️ [AppareilDAO] " + nom + " supprimé");
            }

            return rows > 0;

        } catch (SQLException e) {
            System.err.println("❌ [AppareilDAO] Erreur suppression: " + e.getMessage());
            return false;
        }
    }


    public static List<String> getAppareilsPourChatbot() {
        List<String> resultats = new ArrayList<>();
        String sql = "SELECT nom, type, piece, etat, consommation FROM appareils ORDER BY piece, nom";

        try (Connection conn = DatabaseManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                String ligne = String.format("%s|%s|%s|%s|%.1f",
                        rs.getString("nom"),
                        rs.getString("type"),
                        rs.getString("piece"),
                        rs.getString("etat"),
                        rs.getDouble("consommation")
                );
                resultats.add(ligne);
            }

            System.out.println("✅ [AppareilDAO] " + resultats.size() + " appareils chargés pour chatbot");

        } catch (SQLException e) {
            System.err.println("❌ [AppareilDAO] Erreur chargement: " + e.getMessage());
        }

        return resultats;
    }


    public static String getStatsPourChatbot() {
        try (Connection conn = DatabaseManager.getConnection();
             Statement stmt = conn.createStatement()) {

            ResultSet rs = stmt.executeQuery("""
                SELECT 
                    COUNT(*) as total,
                    SUM(CASE WHEN etat LIKE '%ALLUM%' THEN 1 ELSE 0 END) as actifs,
                    SUM(CASE WHEN etat LIKE '%ALLUM%' THEN consommation ELSE 0 END) as conso
                FROM appareils
            """);

            if (rs.next()) {
                int total = rs.getInt("total");
                int actifs = rs.getInt("actifs");
                double conso = rs.getDouble("conso") / 1000.0; // Convertir en kWh

                return String.format("%d|%d|%.2f", total, actifs, conso);
            }

        } catch (SQLException e) {
            System.err.println("❌ [AppareilDAO] Erreur stats: " + e.getMessage());
        }

        return "0|0|0.0";
    }
}