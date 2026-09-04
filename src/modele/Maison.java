package modele;

import controleur.MaisonControleur;
import modele.collections.CollectionAppareils;
import modele.collections.CollectionPieces;
import modele.collections.CollectionUtilisateurs;
import modele.exceptions.PieceIntrouvableException;
import modele.pieces.Piece;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Classe centrale représentant la maison intelligente
 */
public class Maison implements Serializable {
    private final String id;
    private final String nom;
    private final CollectionPieces pieces;
    private final CollectionAppareils appareils;
    private final CollectionUtilisateurs utilisateurs;
    private ModeExploitation modeExploitation;
    private LocalDateTime dateCreation;

    public enum ModeExploitation {
        NORMAL, NUIT, TRAVAIL, VACANCES, ECONOMIE
    }

    public Maison(String id, String nom) {
        this.id = id;
        this.nom = nom;
        this.pieces = new CollectionPieces();
        this.appareils = new CollectionAppareils();
        this.utilisateurs = new CollectionUtilisateurs();
        this.modeExploitation = ModeExploitation.NORMAL;
        this.dateCreation = LocalDateTime.now();
    }

    // Getters
    public String getId() { return id; }
    public String getNom() { return nom; }
    public CollectionPieces getPieces() { return pieces; }
    public CollectionAppareils getAppareils() { return appareils; }
    public CollectionUtilisateurs getUtilisateurs() { return utilisateurs; }
    public ModeExploitation getModeExploitation() { return modeExploitation; }
    public LocalDateTime getDateCreation() { return dateCreation; }



    // Mode Management
    public void changerMode(ModeExploitation nouveauMode) {
        System.out.println("Changement de mode : " + modeExploitation + " -> " + nouveauMode);
        this.modeExploitation = nouveauMode;
        appliquerModeExploitation();
    }
    public void ajouterPiece(Piece nouvellePiece) throws PieceIntrouvableException {
        if (nouvellePiece == null) {
            throw new IllegalArgumentException("La pièce ne peut pas être null");
        }
        // Ajouter la pièce à la collection
        pieces.ajouterPiece(nouvellePiece);
        System.out.println("✅ Pièce ajoutée: " + nouvellePiece.getNom() + " (ID: " + nouvellePiece.getId() + ")");
    }

    private void appliquerModeExploitation() {
        switch (modeExploitation) {
            case NUIT:
                desactiverLesLumieresNonEssentielles();
                break;
            case TRAVAIL:
                optimiserPourTravail();
                break;
            case VACANCES:
                simulerPresence();
                break;
            case ECONOMIE:
                minimiserConsommation();
                break;
            default:
                break;
        }
    }

    private void desactiverLesLumieresNonEssentielles() {
        // À implémenter avec la logique IA
    }

    private void optimiserPourTravail() {
        // À implémenter avec la logique IA
    }

    private void simulerPresence() {
        // À implémenter avec la logique IA
    }

    private void minimiserConsommation() {
        // À implémenter avec la logique IA
    }

    public double obtenirConsommationTotale() {
        return pieces.obtenirConsommationTotale();
    }

    @Override
    public String toString() {
        return "Maison{" +
                "id='" + id + '\'' +
                ", nom='" + nom + '\'' +
                ", mode=" + modeExploitation +
                ", consommation=" + obtenirConsommationTotale() +
                '}';
    }
}