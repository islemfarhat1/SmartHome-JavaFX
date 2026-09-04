package modele.appareils;

import java.time.LocalDateTime;
import java.time.Duration;

public final class PorteIntelligente implements Appareil {
    private String id;
    private String nom;
    private boolean ouverte;
    private boolean verrouillee;
    private String typeVerrou;
    private String piece;
    private LocalDateTime dateActivation;
    private LocalDateTime dateDesactivation;
    private double consommation;
    @Override
    public void setNom(String nom) {
        this.nom = nom;
    }
    public PorteIntelligente(String id, String nom) {
        this(id, nom, "", false, true, "biometrique");
    }

    public PorteIntelligente(String id, String nom, String piece) {
        this(id, nom, piece, false, true, "biometrique");
    }

    public PorteIntelligente(String id, String nom, String piece, boolean ouverte, boolean verrouillee, String typeVerrou) {
        this.id = id;
        this.nom = nom;
        this.piece = piece;
        this.ouverte = ouverte;
        this.verrouillee = verrouillee;
        this.typeVerrou = typeVerrou;
        this.consommation = 0.005; // 5W par défaut pour une porte intelligente
        this.dateActivation = ouverte ? LocalDateTime.now() : null;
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
        return ouverte;
    }

    @Override
    public Appareil activer() {
        this.ouverte = true;
        this.dateActivation = LocalDateTime.now();
        this.dateDesactivation = null;
        System.out.println("🚪 Porte " + nom + " ouverte");
        return this;
    }

    @Override
    public Appareil desactiver() {
        this.ouverte = false;
        this.dateDesactivation = LocalDateTime.now();
        System.out.println("🚪 Porte " + nom + " fermée");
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
        String etat = ouverte ? "OUVERTE" : "FERMÉE";
        String verrou = verrouillee ? "VERROUILLÉE" : "DÉVERROUILLÉE";
        return String.format("Porte %s - %s (%s) [%.1fW]",
                etat, verrou, typeVerrou, getConsommation());
    }

    @Override
    public String getType() {
        return "PorteIntelligente";
    }

    @Override
    public String getPiece() {
        return piece;
    }

    // ========== MÉTHODES AJOUTÉES À L'INTERFACE ==========

    @Override
    public double getConsommation() {
        if (!ouverte) {
            return 0.001; // 1W en veille
        }

        // Consommation selon l'état
        double consommationBase = 0.005; // 5W base

        // Ajouter selon le type de verrou
        if ("biometrique".equalsIgnoreCase(typeVerrou)) {
            consommationBase += 0.003; // 3W supplémentaires pour biométrie
        } else if ("electronique".equalsIgnoreCase(typeVerrou)) {
            consommationBase += 0.002; // 2W supplémentaires pour électronique
        }

        // Si déverrouillée, moins de consommation
        if (!verrouillee) {
            consommationBase -= 0.001;
        }

        return Math.max(consommationBase, 0.001); // Minimum 1W
    }

    @Override
    public void setId(String id) {
        this.id = id;
    }

    @Override
    public void setEtat(String etat) {
        if ("ACTIF".equalsIgnoreCase(etat) || "OUVERTE".equalsIgnoreCase(etat) || "OUVERT".equalsIgnoreCase(etat)) {
            activer();
        } else if ("INACTIF".equalsIgnoreCase(etat) || "FERMÉE".equalsIgnoreCase(etat) || "FERME".equalsIgnoreCase(etat)) {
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

    // ========== MÉTHODES SPÉCIFIQUES À PORTE INTELLIGENTE ==========

    public PorteIntelligente ouvrir() {
        this.ouverte = true;
        this.dateActivation = LocalDateTime.now();
        this.dateDesactivation = null;
        System.out.println("🚪 Porte " + nom + " ouverte");
        return this;
    }

    public PorteIntelligente fermer() {
        this.ouverte = false;
        this.dateDesactivation = LocalDateTime.now();
        System.out.println("🚪 Porte " + nom + " fermée");
        return this;
    }

    public PorteIntelligente toggle() {
        return ouverte ? fermer() : ouvrir();
    }

    public PorteIntelligente verrouiller() {
        this.verrouillee = true;
        System.out.println("🔒 Porte " + nom + " verrouillée");
        return this;
    }

    public PorteIntelligente deverrouiller() {
        this.verrouillee = false;
        System.out.println("🔓 Porte " + nom + " déverrouillée");
        return this;
    }

    public boolean isOuverte() {
        return ouverte;
    }

    public boolean isVerrouillee() {
        return verrouillee;
    }

    public String getTypeVerrou() {
        return typeVerrou;
    }

    public void setTypeVerrou(String typeVerrou) {
        this.typeVerrou = typeVerrou;
    }

    public void setPiece(String piece) {
        this.piece = piece;
    }

    // Méthodes utilitaires
    public Duration getDureeOuverture() {
        if (ouverte && dateActivation != null) {
            return Duration.between(dateActivation, LocalDateTime.now());
        }
        if (!ouverte && dateActivation != null && dateDesactivation != null) {
            return Duration.between(dateActivation, dateDesactivation);
        }
        return Duration.ZERO;
    }

    public String getStatutSecurite() {
        if (!ouverte && verrouillee) {
            return "SÉCURISÉE";
        } else if (!ouverte && !verrouillee) {
            return "FERMÉE NON VERROUILLÉE";
        } else if (ouverte && verrouillee) {
            return "OUVERTE VERROUILLÉE (anormal)";
        } else {
            return "OUVERTE";
        }
    }

    public boolean estSecurisee() {
        return !ouverte && verrouillee;
    }

    public void alertSecurite() {
        if (ouverte && !verrouillee) {
            System.out.println("⚠️ ALERTE SÉCURITÉ: Porte " + nom + " ouverte et non verrouillée!");
        } else if (ouverte) {
            System.out.println("ℹ️ Porte " + nom + " ouverte");
        }
    }

    public double calculerConsommationJournaliere() {
        double consommationMoyenne = getConsommation();
        double heuresUtilisation = 24.0; // Estimation sur 24h
        return (consommationMoyenne * heuresUtilisation) / 1000.0; // en kWh
    }

    public double estimerAutonomieBatterie(double capaciteBatterieWh) {
        double consommationActuelle = getConsommation();
        if (consommationActuelle <= 0) {
            return Double.POSITIVE_INFINITY;
        }
        return capaciteBatterieWh / consommationActuelle; // en heures
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        PorteIntelligente that = (PorteIntelligente) o;
        return id.equals(that.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }

    @Override
    public String toString() {
        return String.format(
                "PorteIntelligente[id='%s', nom='%s', piece='%s', " +
                        "ouverte=%s, verrouillee=%s, typeVerrou='%s', consommation=%.1fW]",
                id, nom, piece, ouverte, verrouillee, typeVerrou, getConsommation()
        );
    }

    public void notifierChangement() {

        System.out.println("🔄 Modification détectée pour " + this.getNom());


    }
}
