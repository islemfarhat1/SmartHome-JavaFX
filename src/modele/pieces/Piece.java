package modele.pieces;

import modele.appareils.Appareil;
import java.io.Serializable;
import java.util.List;

/**
 * Interface scellée pour les pièces de la maison
 */
public sealed interface Piece extends Serializable
        permits Salon, Chambre, Cuisine, SalleDebain, Couloir, Jardin {

    String getId();
    String getNom();
    List<Appareil> getAppareils();
    void ajouterAppareil(Appareil appareil);
    void supprimerAppareil(String idAppareil);
    double obtenirConsommationEnergieSimulee();

    double getSuperficie();

    String getType();
    // Dans Appareil.java (classe abstraite)
}
