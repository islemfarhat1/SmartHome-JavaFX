package controleur;


import  modele.collections.CollectionUtilisateurs;
import  modele.utilisateurs.Utilisateur;
import  modele.exceptions.AccesRefuseException;

/**
 * Contrôleur pour la gestion des utilisateurs
 */
public class UtilisateurControleur {
    private final CollectionUtilisateurs utilisateurs;

    public UtilisateurControleur(CollectionUtilisateurs utilisateurs) {
        this.utilisateurs = utilisateurs;
    }

    public void changerUtilisateurActif(String idUtilisateur) throws AccesRefuseException {
        utilisateurs.definirUtilisateurActif(idUtilisateur);
    }

    public Utilisateur obtenirUtilisateurActif() {
        return utilisateurs.obtenirUtilisateurActif();
    }

    public String obtenirInformationsUtilisateur(String idUtilisateur) throws AccesRefuseException {
        Utilisateur user = utilisateurs.obtenirUtilisateur(idUtilisateur);
        return "Utilisateur: " + user.getNom() +
                " | Email: " + user.getEmail() +
                " | Profil: " + user.getProfil();
    }
}
