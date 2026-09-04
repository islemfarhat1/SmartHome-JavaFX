package modele.appareils;

import java.time.LocalDateTime;
import java.time.Duration;

public final class Climatisation implements Appareil {
    private String id;
    private String nom;
    private boolean active;
    private String piece;
    private double temperature;
    private double temperatureConsigne;
    private Mode mode;
    private LocalDateTime dateActivation;
    private LocalDateTime dateDesactivation;
    private double consommation; // Ajouté pour getConsommation()
    @Override
    public void setNom(String nom) {
        this.nom = nom;
    }
    public enum Mode {
        REFROIDIR("❄️ Refroidir"),
        CHAUFFER("🔥 Chauffer");

        private final String description;

        Mode(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }

    public Climatisation(String id, String nom, String piece) {
        this.id = id;
        this.nom = nom;
        this.piece = piece;
        this.active = false;
        this.temperature = 22.0;
        this.temperatureConsigne = 22.0;
        this.mode = Mode.REFROIDIR;
        this.consommation = 0.850; // 850W pour climatisation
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
        System.out.println("❄️ Climatisation " + nom + " activée");
        return this;
    }

    @Override
    public Appareil desactiver() {
        this.active = false;
        this.dateDesactivation = LocalDateTime.now();
        this.consommation = 0.0; // Pas de consommation quand éteinte
        System.out.println("❄️ Climatisation " + nom + " désactivée");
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
        if (!active) {
            return "Climatisation OFF";
        }

        String etatDetail = String.format("Clim ON - %s à %.1f°C (Temp actuelle: %.1f°C)",
                mode.getDescription(),
                temperatureConsigne,
                temperature);

        etatDetail += String.format(" [Consommation: %.1fW]", getConsommation());

        return etatDetail;
    }

    @Override
    public String getType() {
        return "Climatisation";
    }

    @Override
    public String getPiece() {
        return piece;
    }


    @Override
    public double getConsommation() {
        if (!active) {
            return 0.0;
        }

        // Consommation de base + ajustement selon la différence de température
        double consommationBase = 0.850; // 850W de base
        double diffTemperature = Math.abs(temperatureConsigne - temperature);

        // Plus la différence est grande, plus la consommation est élevée
        double consommationAjustee = consommationBase * (1 + diffTemperature / 10.0);

        // Limiter à une valeur maximale
        return Math.min(consommationAjustee, 1.500); // Max 1500W
    }

    @Override
    public void setId(String id) {
        this.id = id;
    }

    @Override
    public void setEtat(String etat) {
        if ("ACTIF".equalsIgnoreCase(etat) || "ON".equalsIgnoreCase(etat)) {
            activer();
        } else if ("INACTIF".equalsIgnoreCase(etat) || "OFF".equalsIgnoreCase(etat)) {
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

    // ========== MÉTHODES SPÉCIFIQUES À CLIMATISATION ==========

    public Appareil activerAvecConfiguration(double temperature, Mode mode) {
        this.temperatureConsigne = temperature;
        this.mode = mode;
        return activer();
    }

    public void setTemperatureConsigne(double temp) {
        if (temp < 10 || temp > 35) {
            throw new IllegalArgumentException("Température doit être entre 10°C et 35°C");
        }
        this.temperatureConsigne = temp;
        if (active) {
            System.out.println("🌡️ " + nom + " - Consigne réglée à: " + temp + "°C");
            // Simuler l'ajustement de la température
            ajusterTemperature();
        }
        notifierChangement();
    }

    public void setMode(Mode mode) {
        this.mode = mode;
        if (active) {
            System.out.println("🔧 " + nom + " - Mode changé à: " + mode.getDescription());
        }
    }

    public void setPiece(String piece) {
        this.piece = piece;
    }

    // Méthodes utilitaires
    public double getTemperatureConsigne() {
        return temperatureConsigne;
    }

    public double getTemperatureActuelle() {
        return temperature;
    }

    public Mode getMode() {
        return mode;
    }

    public double getDifferenceTemperature() {
        return Math.abs(temperatureConsigne - temperature);
    }

    public String getDureeFonctionnement() {
        if (dateActivation == null || !active) {
            return "Non activée";
        }

        Duration duree = Duration.between(dateActivation, LocalDateTime.now());
        long heures = duree.toHours();
        long minutes = duree.toMinutesPart();

        return String.format("%dh %02dm", heures, minutes);
    }

    // Simule l'ajustement de la température
    private void ajusterTemperature() {
        if (!active) return;

        double increment = 0.5; // Degrés par minute (simulation)

        if (mode == Mode.REFROIDIR) {
            // Refroidir la pièce
            if (temperature > temperatureConsigne) {
                temperature = Math.max(temperatureConsigne, temperature - increment);
            }
        } else {
            // Chauffer la pièce
            if (temperature < temperatureConsigne) {
                temperature = Math.min(temperatureConsigne, temperature + increment);
            }
        }
    }

    // Simule les changements de température ambiante
    public void simulerChangementTemperatureExterieure(double changement) {
        this.temperature += changement;
        System.out.println("🌡️ Température ambiante changée de " + changement + "°C");
        System.out.println("   Température actuelle: " + temperature + "°C");

        if (active) {
            ajusterTemperature();
        }
    }

    // Méthode pour calculer le coût d'utilisation
    public double calculerCoutConsommation(double prixKWh, long heuresUtilisation) {
        double consommationTotaleKWh = (getConsommation() * heuresUtilisation) / 1000.0;
        return consommationTotaleKWh * prixKWh;
    }

    @Override
    public String toString() {
        return String.format(
                "Climatisation[id='%s', nom='%s', actif=%s, piece='%s', " +
                        "mode=%s, consigne=%.1f°C, consommation=%.1fW]",
                id, nom, active, piece, mode, temperatureConsigne, getConsommation()
        );
    }
    public void notifierChangement() {

        System.out.println("🔄 Modification détectée pour " + this.getNom());


    }
}
