package config;

import java.io.*;
import java.util.Properties;

public class ConfigManager {
    private static ConfigManager instance;
    private Properties properties;

    private ConfigManager() {
        properties = new Properties();
        chargerConfiguration();
    }

    public static ConfigManager getInstance() {
        if (instance == null) {
            instance = new ConfigManager();
        }
        return instance;
    }

    private void chargerConfiguration() {
        try (InputStream input = getClass().getClassLoader()
                .getResourceAsStream("config-ia.properties")) {

            if (input == null) {
                System.err.println("⚠️ Fichier config-ia.properties non trouvé!");
                chargerValeursParDefaut();
                return;
            }

            properties.load(input);
            System.out.println("✅ Configuration IA chargée avec succès");

        } catch (IOException e) {
            System.err.println("❌ Erreur chargement configuration: " + e.getMessage());
            chargerValeursParDefaut();
        }
    }

    private void chargerValeursParDefaut() {
        System.out.println("🔄 Chargement des valeurs par défaut");
        properties.setProperty("ia.mode", "APPRENTISSAGE");
        properties.setProperty("ia.active", "true");
        properties.setProperty("assistant.langue", "fr");
        // ... autres valeurs par défaut
    }

    // Getters avec types appropriés
    public String getString(String key) {
        return properties.getProperty(key, "");
    }

    public boolean getBoolean(String key) {
        return Boolean.parseBoolean(properties.getProperty(key, "false"));
    }

    public int getInt(String key) {
        try {
            return Integer.parseInt(properties.getProperty(key, "0"));
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    public double getDouble(String key) {
        try {
            return Double.parseDouble(properties.getProperty(key, "0.0"));
        } catch (NumberFormatException e) {
            return 0.0;
        }
    }

    // Getters spécifiques pour l'IA
    public String getModeIA() {
        return getString("ia.mode");
    }

    public boolean isIAActive() {
        return getBoolean("ia.active");
    }

    public double getSeuilAlerteConsommation() {
        return getDouble("ia.consommation.seuil_alerte");
    }

    public String getLangueAssistant() {
        return getString("assistant.langue");
    }

    // Méthode pour mettre à jour la configuration
    public void mettreAJourConfig(String key, String value) {
        properties.setProperty(key, value);
        sauvegarderConfiguration();
    }

    private void sauvegarderConfiguration() {
        try (OutputStream output = new FileOutputStream(
                "src/main/resources/config-ia.properties")) {

            properties.store(output, "Configuration IA - Mise à jour: " +
                    java.time.LocalDateTime.now());
            System.out.println("💾 Configuration sauvegardée");

        } catch (IOException e) {
            System.err.println("❌ Erreur sauvegarde configuration: " + e.getMessage());
        }
    }

    // Afficher toute la configuration
    public void afficherConfiguration() {
        System.out.println("\n⚙️ CONFIGURATION IA ACTUELLE:");
        System.out.println("══════════════════════════════");
        properties.forEach((key, value) ->
                System.out.printf("• %s = %s%n", key, value));
    }
}
