package modele.utilisateurs;

public final class Parent implements Utilisateur {
    private final String id;
    private final String nom;
    private final String email;

    public Parent(String id, String nom, String email) {
        this.id = id;
        this.nom = nom;
        this.email = email;
    }

    @Override
    public String getId() { return id; }

    @Override
    public String getNom() { return nom; }

    @Override
    public String getEmail() { return email; }

    @Override
    public Profil getProfil() { return Profil.PARENT; }

    @Override
    public String getRole() {
        return "";
    }

    @Override
    public boolean peutContrôlerAppareils() { return true; }

    @Override
    public boolean peutAccederSecurite() { return true; }

    @Override
    public boolean peutAccederHistorique() { return true; }
}

