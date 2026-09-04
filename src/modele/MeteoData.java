package modele;

import java.time.LocalDateTime;

public class MeteoData {
    private double temperature;
    private String condition;
    private String ville;
    private LocalDateTime derniereMiseAJour;
    private int humidite;
    private double pression;

    public MeteoData(double temperature, String condition, String ville) {
        this.temperature = temperature;
        this.condition = condition;
        this.ville = ville;
        this.derniereMiseAJour = LocalDateTime.now();
    }

    // Getters et Setters
    public double getTemperature() { return temperature; }
    public void setTemperature(double temperature) {
        this.temperature = temperature;
        this.derniereMiseAJour = LocalDateTime.now();
    }

    public String getCondition() { return condition; }
    public void setCondition(String condition) {
        this.condition = condition;
        this.derniereMiseAJour = LocalDateTime.now();
    }

    public String getVille() { return ville; }
    public void setVille(String ville) { this.ville = ville; }

    public LocalDateTime getDerniereMiseAJour() { return derniereMiseAJour; }

    // Méthode utilitaire
    public String getTemperatureFormatee() {
        return String.format("%.0f°C", temperature);
    }

    public String getConditionAvecIcone() {
        if (condition.toLowerCase().contains("ensoleillé") || condition.toLowerCase().contains("clear")) {
            return "☀️ " + condition;
        } else if (condition.toLowerCase().contains("nuageux") || condition.toLowerCase().contains("cloud")) {
            return "☁️ " + condition;
        } else if (condition.toLowerCase().contains("pluie") || condition.toLowerCase().contains("rain")) {
            return "🌧️ " + condition;
        }
        return "🌤️ " + condition;
    }
}