package modele.utilisateurs;

import java.io.Serializable;

public sealed interface Utilisateur extends Serializable permits Parent , Enfant {

    String getId();

    String getNom();

    String getEmail();

    Profil getProfil();

    String getRole();

    boolean peutContrôlerAppareils();

    boolean peutAccederSecurite();

    boolean peutAccederHistorique();

    enum Profil {
        PARENT, ENFANT
    }
}