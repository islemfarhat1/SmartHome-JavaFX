package modele.vision;

/*
import java.io.Serializable;
import java.util.*;

public class FaceRecognizer implements Serializable {
    private final FaceDatabase database;
    private final FaceDetector detector;
    private final List<EvenementReconnaissance> evenements;

    public static class EvenementReconnaissance implements Serializable {
        public final String visageId;
        public final String nom;
        public final long timestamp;
        public final String statut; // AUTORISE, INTRUS

        public EvenementReconnaissance(String visageId, String nom, String statut) {
            this.visageId = visageId;
            this.nom = nom;
            this.timestamp = System.currentTimeMillis();
            this.statut = statut;
        }

        @Override
        public String toString() {
            return timestamp + " - " + nom + " (" + statut + ")";
        }
    }

    public FaceRecognizer(FaceDatabase database, FaceDetector detector) {
        this.database = database;
        this.detector = detector;
        this.evenements = new ArrayList<>();
    }

    public Optional<String> recognizeAndAuthorize() {
        Optional<String> signatureDetectee = detector.detecterVisage();

        if (signatureDetectee.isPresent()) {
            Optional<FaceDatabase.VisageEnregistre> visage =
                    database.rechercherParSignature(signatureDetectee.get());

            if (visage.isPresent()) {
                FaceDatabase.VisageEnregistre v = visage.get();
                if (v.autorise) {
                    evenements.add(new EvenementReconnaissance(v.id, v.nom, "AUTORISE"));
                    return Optional.of(v.nom);
                } else {
                    evenements.add(new EvenementReconnaissance(v.id, v.nom, "INTRUS"));
                    return Optional.empty();
                }
            } else {
                evenements.add(new EvenementReconnaissance("UNKNOWN", "Visage inconnu", "INTRUS"));
                return Optional.empty();
            }
        }

        return Optional.empty();
    }

    public List<EvenementReconnaissance> obtenirEvenements() {
        return new ArrayList<>(evenements);
    }

    public List<EvenementReconnaissance> obtenirEvenementsRecents(int nombre) {
        int debut = Math.max(0, evenements.size() - nombre);
        return evenements.subList(debut, evenements.size());
    }

    public void clearEvenements() {
        evenements.clear();
    }
}
*/
