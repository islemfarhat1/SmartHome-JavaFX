package modele.appareils;

import java.time.LocalDateTime;
import java.util.Objects;

public final class Lumiere implements Appareil {
    private String id;
    private boolean active;
    private String piece;
    private int luminosite;
    private double consommation;
    private LocalDateTime dateActivation;
    private LocalDateTime dateDesactivation;
    private String nom;

    public Lumiere(String id, String nom, String piece) {
        this.id = id;
        this.nom = nom;
        this.piece = piece;
        this.active = false;
        this.luminosite = 50;
        this.consommation = 0.015; // 15W par défaut pour une lumière LED
    }

    // ========== MÉTHODES DE L'INTERFACE APPAREIL ==========

    @Override
    public String getId() {
        return id;
    }

    @Override
    public String getNom() {
        return nom;
    }

    @Override
    public boolean estActif() {
        return active;
    }

    @Override
    public Appareil activer() {
        this.active = true;
        this.dateActivation = LocalDateTime.now();
        this.dateDesactivation = null;
        System.out.println("💡 Lumière " + nom + " allumée");
        // Ajuster la consommation selon la luminosité
        ajusterConsommation();
        return this;
    }

    @Override
    public Appareil desactiver() {
        this.active = false;
        this.dateDesactivation = LocalDateTime.now();
        this.consommation = 0.0; // Pas de consommation quand éteinte
        System.out.println("💡 Lumière " + nom + " éteinte");
        return this;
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
        String etatBase = String.format("Lumière %s", (active ? "ON" : "OFF"));

        if (active) {
            etatBase += String.format(" - Luminosité: %d%% [%.1fW]",
                    luminosite, getConsommation());
        }

        return etatBase;
    }

    @Override
    public String getType() {
        return "Lumiere";
    }

    @Override
    public String getPiece() {
        return piece;
    }

    // ========== MÉTHODES AJOUTÉES À L'INTERFACE ==========

    @Override
    public double getConsommation() {
        if (!active) {
            return 0.0;
        }


        double consommationBase = 0.015; // 15W
        double consommationAjustee = consommationBase * (luminosite / 100.0);

        // Minimum 2W même à faible luminosité
        return Math.max(consommationAjustee, 0.002);
    }

    @Override
    public void setId(String id) {
        this.id = id;
    }

    @Override
    public void setEtat(String etat) {
        if ("ACTIF".equalsIgnoreCase(etat) || "ON".equalsIgnoreCase(etat) || "ALLUMÉ".equalsIgnoreCase(etat)) {
            activer();
        } else if ("INACTIF".equalsIgnoreCase(etat) || "OFF".equalsIgnoreCase(etat) || "ÉTEINT".equalsIgnoreCase(etat)) {
            desactiver();
        }
    }

    @Override
    public void setConsommation(double consommation) {
        this.consommation = consommation;
    }

    @Override
    public double getConsommationActuelle() {
        return 0;
    }

    // ========== MÉTHODES SPÉCIFIQUES À LUMIERE ==========

    public void setPiece(String piece) {
        this.piece = piece;
    }

    public Appareil basculerEtat() {
        if (this.active) {
            return desactiver();
        } else {
            return activer();
        }
    }
    @Override
    public void setNom(String nom) {
        this.nom = nom;
    }
    public void setLuminosite(int luminosite) {
        if (luminosite < 0 || luminosite > 100) {
            throw new IllegalArgumentException("Luminosité doit être entre 0 et 100");
        }
        this.luminosite = luminosite;

        if (active) {
            System.out.println("💡 " + nom + " - Luminosité réglée à: " + luminosite + "%");
            ajusterConsommation();
        }
        notifierChangement();
    }

    public int getLuminosite() {
        return luminosite;
    }

    // Méthodes utilitaires
    public void augmenterLuminosite(int increment) {
        int nouvelleLuminosite = Math.min(100, this.luminosite + increment);
        setLuminosite(nouvelleLuminosite);
    }

    public void diminuerLuminosite(int decrement) {
        int nouvelleLuminosite = Math.max(0, this.luminosite - decrement);
        setLuminosite(nouvelleLuminosite);
    }

    public String getModeLuminosite() {
        if (luminosite == 0) return "Éteinte";
        if (luminosite <= 20) return "Très faible";
        if (luminosite <= 40) return "Faible";
        if (luminosite <= 60) return "Moyenne";
        if (luminosite <= 80) return "Forte";
        return "Très forte";
    }

    public String getDureeAllumage() {
        if (dateActivation == null || !active) {
            return "Non allumée";
        }

        java.time.Duration duree = java.time.Duration.between(dateActivation, LocalDateTime.now());
        long heures = duree.toHours();
        long minutes = duree.toMinutesPart();
        long secondes = duree.toSecondsPart();

        if (heures > 0) {
            return String.format("%dh %02dm %02ds", heures, minutes, secondes);
        } else if (minutes > 0) {
            return String.format("%dm %02ds", minutes, secondes);
        } else {
            return String.format("%ds", secondes);
        }
    }

    public double calculerConsommationTotale(double prixKWh) {
        if (!active || dateActivation == null) {
            return 0.0;
        }

        // Calculer la durée en heures
        java.time.Duration duree = java.time.Duration.between(dateActivation, LocalDateTime.now());
        double heures = duree.toMinutes() / 60.0;

        // Consommation en kWh
        double consommationKWh = (getConsommation() * heures) / 1000.0;

        // Coût
        return consommationKWh * prixKWh;
    }

    private void ajusterConsommation() {
        if (active) {
            // Recalculer la consommation basée sur la luminosité
            this.consommation = getConsommation();
        }
    }

    // Méthodes pour différents modes prédéfinis
    public void modeLecture() {
        setLuminosite(60);
        System.out.println("📚 Mode lecture activé: luminosité à 60%");
    }

    public void modeRepos() {
        setLuminosite(20);
        System.out.println("😴 Mode repos activé: luminosité à 20%");
    }

    public void modeFete() {
        setLuminosite(100);
        System.out.println("🎉 Mode fête activé: luminosité à 100%");
    }

    public void modeCinema() {
        setLuminosite(10);
        System.out.println("🎬 Mode cinéma activé: luminosité à 10%");
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Lumiere lumiere = (Lumiere) o;
        return Objects.equals(id, lumiere.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return String.format(
                "Lumiere[id='%s', nom='%s', actif=%s, piece='%s', " +
                        "luminosite=%d%%, consommation=%.1fW]",
                id, nom, active, piece, luminosite, getConsommation()
        );
    }
    public void notifierChangement() {

        System.out.println("🔄 Modification détectée pour " + this.getNom());


    }
}