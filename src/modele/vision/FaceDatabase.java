package modele.vision;
/*
import java.io.Serializable;
import java.util.*;

public class FaceDatabase implements Serializable {
    private final Map<String, VisageEnregistre> visages;

    public static class VisageEnregistre implements Serializable {
        public final String id;
        public final String nom;
        public final String signature; // Signature du visage (simplified)
        public final long dateEnregistrement;
        public final boolean autorise;

        public VisageEnregistre(String id, String nom, String signature, boolean autorise) {
            this.id = id;
            this.nom = nom;
            this.signature = signature;
            this.dateEnregistrement = System.currentTimeMillis();
            this.autorise = autorise;
        }
    }

    public FaceDatabase() {
        this.visages = new HashMap<>();
        initialiserVisagesParDefaut();
    }

    private void initialiserVisagesParDefaut() {
        ajouterVisage("admin1", "Administrator", "ADMIN_FACE_SIG_001", true);
        ajouterVisage("invite1", "Invité", "INVITE_FACE_SIG_001", true);
        ajouterVisage("enfant1", "Enfant", "CHILD_FACE_SIG_001", true);
    }

    public void ajouterVisage(String id, String nom, String signature, boolean autorise) {
        visages.put(id, new VisageEnregistre(id, nom, signature, autorise));
        System.out.println("Visage enregistré: " + nom);
    }

    public VisageEnregistre obtenirVisage(String id) {
        return visages.get(id);
    }

    public Optional<VisageEnregistre> rechercherParSignature(String signature) {
        return visages.values().stream()
                .filter(v -> v.signature.equals(signature))
                .findFirst();
    }

    public List<VisageEnregistre> obtenirTousLesVisages() {
        return new ArrayList<>(visages.values());
    }

    public boolean estAutorise(String id) {
        VisageEnregistre visage = obtenirVisage(id);
        return visage != null && visage.autorise;
    }

    public void bloquerVisage(String id) {
        VisageEnregistre visage = obtenirVisage(id);
        if (visage != null) {
            visages.put(id, new VisageEnregistre(visage.id, visage.nom, visage.signature, false));
            System.out.println("Visage bloqué: " + visage.nom);
        }
    }
}
*/
