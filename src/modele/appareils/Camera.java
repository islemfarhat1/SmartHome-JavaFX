package modele.appareils;

import java.time.LocalDateTime;

public final class Camera implements Appareil {

    private String id;
    private String nom;
    private boolean active;
    private boolean enregistrement;
    private LocalDateTime dateActivation;
    private LocalDateTime dateDesactivation;
    private double consommation;
    private String piece;

    public Camera(String id, String nom) {
        this.id = id;
        this.nom = nom;
        this.active = false;
        this.enregistrement = false;
        this.consommation = 0.010; // 10W par défaut
        this.piece = "";
    }

    @Override
    public String getId() { return id; }

    @Override
    public String getNom() { return nom; }

    @Override
    public boolean estActif() { return active; }

    @Override
    public Appareil activer() {
        this.active = true;
        this.dateActivation = LocalDateTime.now();
        return this;
    }

    @Override
    public Appareil desactiver() {
        this.active = false;
        this.dateDesactivation = LocalDateTime.now();
        return this;
    }

    // Méthodes spécifiques à Camera
    public void demarrerEnregistrement() {
        if (active) {
            this.enregistrement = true;
            this.consommation = 0.015; // 15W quand enregistrement
        }
    }

    public void arreterEnregistrement() {
        this.enregistrement = false;
        this.consommation = 0.010; // Retour à 10W
    }

    public boolean estEnEnregistrement() {
        return enregistrement;
    }

    @Override
    public LocalDateTime getDateActivation() {
        return dateActivation;
    }

    @Override
    public LocalDateTime getDateDesactivation() {
        return dateDesactivation;
    }

    @Override
    public String getEtat() {
        if (active) {
            return "Caméra " + (enregistrement ? "ON - ENREGISTREMENT" : "ON");
        }
        return "Caméra OFF";
    }

    @Override
    public String getType() {
        return "Camera";
    }

    @Override
    public String getPiece() {
        return piece;
    }

    // ========== IMPLÉMENTATION DES MÉTHODES AJOUTÉES ==========

    @Override
    public double getConsommation() {
        return consommation;
    }

    @Override
    public void setId(String id) {
        this.id = id;
    }

    @Override
    public void setEtat(String etat) {
        if ("ACTIF".equalsIgnoreCase(etat) || "ON".equalsIgnoreCase(etat)) {
            this.active = true;
            if (!this.enregistrement) {
                this.consommation = 0.010;
            }
        } else {
            this.active = false;
            this.enregistrement = false;
            this.consommation = 0.0;
        }
    }
    @Override
    public void setNom(String nom) {
        this.nom = nom;
    }
    @Override
    public void setConsommation(double consommation) {
        this.consommation = consommation;
    }

    @Override
    public double getConsommationActuelle() {
        return 0;
    }

    // Méthodes utilitaires supplémentaires
    public void setPiece(String piece) {
        this.piece = piece;
    }

    @Override
    public String toString() {
        return String.format("Camera{id='%s', nom='%s', active=%s, enregistrement=%s, consommation=%.3fW}",
                id, nom, active, enregistrement, consommation);
    }

    public void notifierChangement() {

        System.out.println("🔄 Modification détectée pour " + this.getNom());


    }
}


