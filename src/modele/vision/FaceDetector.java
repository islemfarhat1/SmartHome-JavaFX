package modele.vision;
import java.io.Serializable;
import java.util.*;
/*
public class FaceDetector implements Serializable {
    private boolean active;
    private final List<String> detectionsRecentes;

    public FaceDetector() {
        this.active = false;
        this.detectionsRecentes = new ArrayList<>();
    }

    public void activer() {
        this.active = true;
        System.out.println("FaceDetector activé");
    }

    public void desactiver() {
        this.active = false;
        System.out.println("FaceDetector désactivé");
    }

    public boolean estActif() {
        return active;
    }

    public Optional<String> detecterVisage() {
        if (!active) {
            return Optional.empty();
        }

        // Simulation: générer une signature de visage aléatoire
        String[] signatures = {
                "ADMIN_FACE_SIG_001",
                "INVITE_FACE_SIG_001",
                "CHILD_FACE_SIG_001",
                "UNKNOWN_FACE_SIG_999"
        };

        Random rand = new Random();
        String signature = signatures[rand.nextInt(signatures.length)];
        detectionsRecentes.add(signature);

        System.out.println("Visage détecté: " + signature);
        return Optional.of(signature);
    }

    public List<String> obtenirDetectionsRecentes() {
        return new ArrayList<>(detectionsRecentes);
    }

    public void clearDetections() {
        detectionsRecentes.clear();
    }
}*/