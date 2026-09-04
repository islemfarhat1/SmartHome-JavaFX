package controleur;

import modele.MeteoData;
import service.ServiceMeteoAPI;

public class MeteoControleur {
    private final ServiceMeteoAPI serviceMeteo;
    private MeteoData meteoActuelle;
    private String villeParDefaut = "Tunis,tn";

    public MeteoControleur() {
        this.serviceMeteo = new ServiceMeteoAPI();
        // Charger les données initiales
        actualiserMeteo();
    }

    public void actualiserMeteo() {
        this.meteoActuelle = serviceMeteo.getMeteoAutomatique();
    }

    public void changerVille(String nouvelleVille) {
        // Optionnel : Gardé pour compatibilité, mais ici on recharge en auto
        // Dans une version plus avancée, on pourrait chercher les coords de la ville
        this.villeParDefaut = nouvelleVille;
        actualiserMeteo();
    }

    // Getters pour la vue
    public double getTemperature() {
        return meteoActuelle != null ? meteoActuelle.getTemperature() : 23.0;
    }

    public String getCondition() {
        return meteoActuelle != null ? meteoActuelle.getConditionAvecIcone() : "🌤️ Ensoleillé";
    }

    public String getVille() {
        return meteoActuelle != null ? meteoActuelle.getVille() : "Tunis";
    }

    public String getTemperatureFormatee() {
        return meteoActuelle != null ? meteoActuelle.getTemperatureFormatee() : "23°C";
    }

    public boolean estTemperatureIdeale() {
        if (meteoActuelle == null)
            return true;
        double temp = meteoActuelle.getTemperature();
        return temp >= 20 && temp <= 25;
    }
}