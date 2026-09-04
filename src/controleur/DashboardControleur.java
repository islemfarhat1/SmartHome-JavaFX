package controleur;

import modele.Maison;
import modele.appareils.Appareil;

public class DashboardControleur {
    private final Maison maison;
    private final MeteoControleur meteoControleur;

    public DashboardControleur(Maison maison, MeteoControleur meteoControleur) {
        this.maison = maison;
        this.meteoControleur = meteoControleur;
    }

    // ===== CALCULS DES STATISTIQUES =====

    public double calculerConsommationTotale() {
        double consommation = 0.0;
        for (Appareil appareil : maison.getAppareils().obtenirTousLesAppareils()) {
            if (appareil.estActif()) {
                consommation += appareil.getConsommationActuelle();
            }
        }

        // Appliquer le facteur du mode
        String mode = maison.getModeExploitation() != null ?
                maison.getModeExploitation().toString() : "NORMAL";

        switch (mode) {
            case "ECONOMIE": return consommation * 0.7;
            case "TRAVAIL": return consommation * 1.1;
            case "NUIT": return consommation * 0.4;
            case "VACANCES": return consommation * 0.3;
            default: return consommation;
        }
    }

    public int calculerEconomies() {
        double consommationActuelle = calculerConsommationTotale();
        double consommationReference = 3.5; // Référence pour une maison moyenne
        int economie = (int) ((1 - (consommationActuelle / consommationReference)) * 100);
        return Math.max(0, Math.min(100, economie));
    }

    public int compterAppareilsActifs() {
        return (int) maison.getAppareils().obtenirTousLesAppareils().stream()
                .filter(Appareil::estActif)
                .count();
    }

    public int getTotalAppareils() {
        return maison.getAppareils().obtenirTousLesAppareils().size();
    }

    public String getModeMaison() {
        return maison.getModeExploitation() != null ?
                maison.getModeExploitation().toString() : "NORMAL";
    }

    // ===== DONNÉES POUR LA VUE =====

    public DashboardData getDonneesDashboard() {
        return new DashboardData(
                meteoControleur.getTemperatureFormatee(),
                meteoControleur.getCondition(),
                String.format("%.2f kWh", calculerConsommationTotale()),
                calculerEconomies() + "%",
                compterAppareilsActifs() + "/" + getTotalAppareils(),
                calculerScoreIA(),
                meteoControleur.estTemperatureIdeale() ? "Température agréable à Tunis" :
                        meteoControleur.getTemperature() > 25 ? "Il fait chaud à Tunis" : "Il fait frais à Tunis"
        );
    }

    private int calculerScoreIA() {
        // Logique de calcul du score basée sur différents facteurs
        int baseScore = 70;
        int appareilsActifs = compterAppareilsActifs();
        int totalAppareils = getTotalAppareils();

        if (totalAppareils > 0) {
            double ratioActifs = (double) appareilsActifs / totalAppareils;
            // Moins d'appareils actifs = meilleur score
            baseScore += (int)((1 - ratioActifs) * 20);
        }

        // Bonus pour température idéale
        if (meteoControleur.estTemperatureIdeale()) {
            baseScore += 10;
        }

        return Math.min(100, baseScore);
    }

    // Classe interne pour structurer les données
    public static class DashboardData {
        public final String temperature;
        public final String conditionMeteo;
        public final String consommation;
        public final String economies;
        public final String appareils;
        public final int scoreIA;
        public final String messageStatut;

        public DashboardData(String temperature, String conditionMeteo,
                             String consommation, String economies,
                             String appareils, int scoreIA, String messageStatut) {
            this.temperature = temperature;
            this.conditionMeteo = conditionMeteo;
            this.consommation = consommation;
            this.economies = economies;
            this.appareils = appareils;
            this.scoreIA = scoreIA;
            this.messageStatut = messageStatut;
        }
    }
}