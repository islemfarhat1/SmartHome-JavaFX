package modele.utilisateurs;

import java.io.*;
import java.util.HashMap;
import java.util.Map;

public class GestionnaireAuth {
    private static final String DOSSIER_DATA = "data";
    private static final String FICHIER_AUTH = DOSSIER_DATA + "/auth_data.ser";
    private Map<String, UtilisateurAuth> utilisateurs;
    private UtilisateurAuth utilisateurConnecte;

    public GestionnaireAuth() {
        utilisateurs = new HashMap<>();
        creerDossierData();
        chargerUtilisateurs();
        if (utilisateurs.isEmpty()) {
            // Créer utilisateur parent
            UtilisateurAuth admin = new UtilisateurAuth("admin", "admin123", "PARENT", "admin@smarthome.com");
            utilisateurs.put("admin", admin);

            // Créer utilisateur enfant
            UtilisateurAuth enfant = new UtilisateurAuth("enfant", "enfant123", "ENFANT", "enfant@smarthome.com");
            utilisateurs.put("enfant", enfant);

            sauvegarderUtilisateurs();
            System.out.println("Utilisateurs par défaut créés : admin/admin123 et enfant/enfant123");
        }
    }

    private void creerDossierData() {
        File dossier = new File(DOSSIER_DATA);
        if (!dossier.exists()) {
            dossier.mkdirs();
        }
    }

    private void ajouterUtilisateurParDefaut() {
        UtilisateurAuth admin = new UtilisateurAuth(
                "admin",
                "admin123",
                "PARENT",
                "admin@smarthome.com"
        );
        utilisateurs.put(admin.getUsername(), admin);
        sauvegarderUtilisateurs();
    }

    public boolean inscrire(String username, String password, String email, String role) {
        if (utilisateurs.containsKey(username)) {
            return false;
        }

        UtilisateurAuth nouvelUtilisateur = new UtilisateurAuth(
                username, password, role, email
        );
        utilisateurs.put(username, nouvelUtilisateur);
        sauvegarderUtilisateurs();
        dao.DatabaseAuthAdapter.synchroniserUtilisateur(username, email, password, role);

        return true;
    }

    public boolean connecter(String username, String password) {
        UtilisateurAuth utilisateur = utilisateurs.get(username);
        if (utilisateur != null && utilisateur.getPassword().equals(password)) {
            this.utilisateurConnecte = utilisateur;

            // AJOUTEZ CETTE LIGNE pour synchroniser avec SQLite
            dao.DatabaseAuthAdapter.synchroniserUtilisateur(
                    username,
                    utilisateur.getEmail(),
                    password,
                    utilisateur.getRole()
            );

            return true;
        }
        return false;
    }

    public void deconnecter() {
        this.utilisateurConnecte = null;
    }

    public UtilisateurAuth getUtilisateurConnecte() {
        return utilisateurConnecte;
    }

    public boolean estConnecte() {
        return utilisateurConnecte != null;
    }

    public boolean utilisateurExiste(String username) {
        return utilisateurs.containsKey(username);
    }

    private void sauvegarderUtilisateurs() {
        try (ObjectOutputStream oos = new ObjectOutputStream(
                new FileOutputStream(FICHIER_AUTH))) {
            oos.writeObject(utilisateurs);
        } catch (IOException e) {
            System.err.println("Erreur lors de la sauvegarde: " + e.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    private void chargerUtilisateurs() {
        File fichier = new File(FICHIER_AUTH);
        if (!fichier.exists()) {
            return;
        }

        try (ObjectInputStream ois = new ObjectInputStream(
                new FileInputStream(FICHIER_AUTH))) {
            utilisateurs = (Map<String, UtilisateurAuth>) ois.readObject();
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Erreur lors du chargement: " + e.getMessage());
        }
    }
}