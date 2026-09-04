package modele.utilisateurs;

public class SessionUtilisateur {
    private static SessionUtilisateur instance;
    private UtilisateurAuth utilisateurCourant;

    private SessionUtilisateur() {}

    public static SessionUtilisateur getInstance() {
        if (instance == null) {
            instance = new SessionUtilisateur();
        }
        return instance;
    }

    public void setUtilisateurCourant(UtilisateurAuth utilisateur) {
        this.utilisateurCourant = utilisateur;
    }

    // CORRECTION : Retirer "static" et passer par l'instance
    public UtilisateurAuth getUtilisateurCourant() {
        return this.utilisateurCourant;
    }

    // OU garder static mais passer par getInstance()
    public static UtilisateurAuth getUtilisateurCourantStatic() {
        return getInstance().utilisateurCourant;
    }

    public void clear() {
        this.utilisateurCourant = null;
    }

    public boolean estConnecte() {
        return utilisateurCourant != null;
    }

    public boolean estParent() {
        return estConnecte() && "PARENT".equals(utilisateurCourant.getRole());
    }

    public boolean estEnfant() {
        return estConnecte() && "ENFANT".equals(utilisateurCourant.getRole());
    }

    public String getNomUtilisateur() {
        return estConnecte() ? utilisateurCourant.getUsername() : "Invité";
    }
}