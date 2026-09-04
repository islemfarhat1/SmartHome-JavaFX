package modele.appareils;

import java.io.Serializable;
import java.time.LocalDateTime;

public sealed interface Appareil extends Serializable permits Camera, Climatisation, Lumiere, PorteIntelligente, Television {
    String getId();
    String getNom();
    boolean estActif();
    Appareil activer();
    Appareil desactiver();
    LocalDateTime getDateActivation();
    LocalDateTime getDateDesactivation();
    String getEtat();
    String getType();
    String getPiece();

    // Ajoutez ces méthodes manquantes :
    double getConsommation();
    void setId(String id);
    void setEtat(String etat);
    void setConsommation(double consommation);
    void setPiece(String piece);

    void setNom(String nom); // AJOUTÉ

    // 2. Dans chaque classe qui implémente Appareil, ajoutez :
    default String getParametres() {
        return "";
    }

    double getConsommationActuelle();
}