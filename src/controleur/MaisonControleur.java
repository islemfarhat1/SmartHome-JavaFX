package controleur;

import modele.Maison;
import modele.appareils.Appareil;
import modele.exceptions.AccesRefuseException;
import modele.pieces.Piece;
import modele.utilisateurs.Utilisateur;
import dao.DatabaseManager;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


public class MaisonControleur {
    private final Maison maison;


    public MaisonControleur(Maison maison) {
        this.maison = maison;
    }

    public Maison getMaison() {
        return maison;
    }

    public void changerMode(Maison.ModeExploitation mode) throws AccesRefuseException {
        Utilisateur utilisateur = maison.getUtilisateurs().obtenirUtilisateurActif();
        if (utilisateur == null || !utilisateur.peutContrôlerAppareils()) {
            throw new AccesRefuseException("Vous n'avez pas les permissions pour changer le mode");
        }

        // Sauvegarder l'ancien mode pour l'historique
        Maison.ModeExploitation ancienMode = maison.getModeExploitation();

        // Changer le mode
        maison.changerMode(mode);

        // Sauvegarder le changement en base de données
        sauvegarderChangementMode(utilisateur.getId(), ancienMode, mode);
        sauvegarderStatistiques();
    }

    public double obtenirConsommationEnergie() {
        return maison.obtenirConsommationTotale();
    }

    public String obtenirResume() {
        return "Maison: " + maison.getNom() +
                " | Mode: " + maison.getModeExploitation() +
                " | Consommation: " + String.format("%.2f", obtenirConsommationEnergie()) + " kWh";
    }

    /**
     * Sauvegarde un changement de mode dans l'historique
     */
    private void sauvegarderChangementMode(String utilisateurId, Maison.ModeExploitation ancienMode, Maison.ModeExploitation nouveauMode) {
        String sql = "INSERT INTO historique_appareils (utilisateur_id, action, ancien_etat, nouvel_etat) VALUES (?, ?, ?, ?)";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, utilisateurId);
            pstmt.setString(2, "CHANGEMENT_MODE_MAISON");
            pstmt.setString(3, ancienMode.toString());
            pstmt.setString(4, nouveauMode.toString());

            pstmt.executeUpdate();
            System.out.println("[MaisonControleur] Changement de mode sauvegardé: " + ancienMode + " -> " + nouveauMode);

        } catch (SQLException e) {
            System.err.println("[MaisonControleur] Erreur sauvegarde changement mode: " + e.getMessage());
        }
    }

    /**
     * Sauvegarde les statistiques actuelles de la maison
     */
    private void sauvegarderStatistiques() {
        String sql = "INSERT INTO statistiques (consommation_kwh, appareils_actifs, score_ia, mode_actuel) VALUES (?, ?, ?, ?)";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            double consommation = obtenirConsommationEnergie();
            int appareilsActifs = maison.getAppareils().obtenirAppareilsActifs().size();
            int scoreIA = 85; // Score IA par défaut, pourrait être calculé dynamiquement
            String modeActuel = maison.getModeExploitation().toString();

            pstmt.setDouble(1, consommation);
            pstmt.setInt(2, appareilsActifs);
            pstmt.setInt(3, scoreIA);
            pstmt.setString(4, modeActuel);

            pstmt.executeUpdate();
            System.out.println("[MaisonControleur] Statistiques sauvegardées: " + consommation + " kWh, " + appareilsActifs + " appareils actifs");

        } catch (SQLException e) {
            System.err.println("[MaisonControleur] Erreur sauvegarde statistiques: " + e.getMessage());
        }
    }

    /**
     * Méthode utilitaire pour sauvegarder un appareil modifié
     */
    public void sauvegarderAppareilModifie(String appareilId, String ancienEtat, String nouvelEtat) {
        String sql = "INSERT INTO historique_appareils (appareil_id, utilisateur_id, action, ancien_etat, nouvel_etat) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            Utilisateur utilisateur = maison.getUtilisateurs().obtenirUtilisateurActif();
            String utilisateurId = (utilisateur != null) ? utilisateur.getId() : "SYSTEM";

            pstmt.setString(1, appareilId);
            pstmt.setString(2, utilisateurId);
            pstmt.setString(3, "MODIFICATION_ETAT");
            pstmt.setString(4, ancienEtat);
            pstmt.setString(5, nouvelEtat);

            pstmt.executeUpdate();
            System.out.println("[MaisonControleur] Modification appareil sauvegardée: " + appareilId + " " + ancienEtat + " -> " + nouvelEtat);

        } catch (SQLException e) {
            System.err.println("[MaisonControleur] Erreur sauvegarde modification appareil: " + e.getMessage());
        }
    }
}
