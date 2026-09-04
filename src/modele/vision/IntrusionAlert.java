package modele.vision;

/*
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.*;


public class IntrusionAlert implements Serializable {
    private final FaceRecognizer recognizer;
    private final List<Alerte> alertes;
    private boolean systemActif;
    private int niveauAlerte; // 0 = normal, 1 = attention, 2 = critique

    public static class Alerte implements Serializable {
        public final String type;
        public final String message;
        public final LocalDateTime timestamp;
        public final String niveau; // NORMAL, ATTENTION, CRITIQUE

        public Alerte(String type, String message, String niveau) {
            this.type = type;
            this.message = message;
            this.timestamp = LocalDateTime.now();
            this.niveau = niveau;
        }

        @Override
        public String toString() {
            return "[" + niveau + "] " + type + ": " + message + " (" + timestamp + ")";
        }
    }

    public IntrusionAlert(FaceRecognizer recognizer) {
        this.recognizer = recognizer;
        this.alertes = new ArrayList<>();
        this.systemActif = true;
        this.niveauAlerte = 0;
    }

    public void verifierIntrusion() {
        if (!systemActif) return;

        Optional<String> resultat = recognizer.recognizeAndAuthorize();

        if (resultat.isEmpty()) {
            // Intrusion potentielle détectée
            niveauAlerte = 2;
            Alerte alerte = new Alerte(
                    "INTRUSION_DETECTEE",
                    "Visage non autorisé détecté à la caméra",
                    "CRITIQUE"
            );
            alertes.add(alerte);
            activerSirene();
        } else {
            niveauAlerte = 0;
        }
    }

    private void activerSirene() {
        System.out.println("🚨 SIRENE DECLENCHEE - ALERTE INTRUSION!");
    }

    public void analyserComportementAnormal(String appareilId, String action, int horaireHabituele) {
        int heureActuelle = LocalDateTime.now().getHour();

        if (Math.abs(heureActuelle - horaireHabituele) > 4) {
            niveauAlerte = 1;
            Alerte alerte = new Alerte(
                    "COMPORTEMENT_SUSPECT",
                    "Activation inhabituelle de " + appareilId + " en dehors des horaires habituels",
                    "ATTENTION"
            );
            alertes.add(alerte);
        }
    }

    public void activerSysteme() {
        systemActif = true;
        System.out.println("Système d'alerte d'intrusion ACTIF");
    }

    public void desactiverSysteme() {
        systemActif = false;
        System.out.println("Système d'alerte d'intrusion INACTIF");
    }

    public List<Alerte> obtenirAlertes() {
        return new ArrayList<>(alertes);
    }

    public List<Alerte> obtenirAlertesCritiques() {
        return alertes.stream()
                .filter(a -> a.niveau.equals("CRITIQUE"))
                .toList();
    }

    public int obtenirNiveauAlerte() {
        return niveauAlerte;
    }

    public void reinitialiserNiveauAlerte() {
        niveauAlerte = 0;
    }

    public void clearAlertes() {
        alertes.clear();
    }
}
*/
