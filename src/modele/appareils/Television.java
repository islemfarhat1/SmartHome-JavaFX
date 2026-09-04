package modele.appareils;

import java.time.LocalDateTime;
import java.util.Timer;
import java.util.TimerTask;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;

public final class Television implements Appareil {
    private String id; // Changé de final pour setId()
    private String nom; // ENLEVER LE "final"
    private boolean active;
    private int channel;
    private int volume;
    private String piece;
    private double consommation;
    private LocalDateTime dateActivation;
    private LocalDateTime dateDesactivation;

    // Pour la fermeture automatique
    private ScheduledExecutorService scheduler;
    private Timer autoOffTimer;
    private Consumer<Television> onAutoShutdown;

    public Television(String id, String nom, String piece) {
        this.id = id;
        this.nom = nom;
        this.piece = piece;
        this.active = false;
        this.channel = 1;
        this.volume = 20;
        this.consommation = 0.120; // 120W par défaut pour une TV LED
        this.scheduler = Executors.newSingleThreadScheduledExecutor();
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
        if (!this.active) {
            this.active = true;
            this.dateActivation = LocalDateTime.now();
            this.dateDesactivation = null;
            // Ajuster consommation selon volume et type
            ajusterConsommation();
            System.out.println("📺 Télévision " + nom + " allumée - Canal: " + channel + " - Volume: " + volume);
        }
        return this;
    }

    @Override
    public Appareil desactiver() {
        if (this.active) {
            this.active = false;
            this.dateDesactivation = LocalDateTime.now();
            this.consommation = 0.001; // Mode veille
            annulerAutoShutdown(); // Annule la fermeture automatique
            System.out.println("📺 Télévision " + nom + " éteinte");
        }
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
        String etatBase = String.format("TV %s - Canal: %d - Volume: %d",
                (active ? "ON" : "OFF"), channel, volume);

        if (active) {
            etatBase += String.format(" [%.1fW]", getConsommation());
        }

        if (estAutoShutdownProgramme()) {
            etatBase += " - ⏰ Auto-shutdown activé";
        }
        return etatBase;
    }

    @Override
    public String getType() {
        return "Television";
    }



    // ========== MÉTHODES AJOUTÉES À L'INTERFACE ==========

    @Override
    public double getConsommation() {
        if (!active) {
            return 0.001; // 1W en veille
        }

        // Consommation de base pour une TV LED
        double consommationBase = 0.120; // 120W

        // Ajustement selon le volume (plus le volume est fort, plus la consommation augmente)
        double ajustementVolume = (volume / 100.0) * 0.050; // Jusqu'à 50W supplémentaires

        // Ajustement selon la taille (simulée par le nom)
        double ajustementTaille = 0.0;
        if (nom.toLowerCase().contains("grand") || nom.toLowerCase().contains("55") || nom.toLowerCase().contains("65")) {
            ajustementTaille = 0.050; // 50W supplémentaires pour grande TV
        }

        return consommationBase + ajustementVolume + ajustementTaille;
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

    // ========== MÉTHODES SPÉCIFIQUES À TELEVISION ==========

    public String getPiece() {
        return piece;
    }

    public void setPiece(String piece) {
        this.piece = piece;
    }

    // Fermeture automatique après un délai
    public Television activerAvecAutoShutdown(int delaiMinutes, Consumer<Television> onShutdown) {
        activer();
        programmerAutoShutdown(delaiMinutes, onShutdown);
        return this;
    }

    public void programmerAutoShutdown(int delaiMinutes, Consumer<Television> onShutdown) {
        if (delaiMinutes <= 0) {
            throw new IllegalArgumentException("Le délai doit être positif");
        }

        // Annule toute fermeture automatique précédente
        annulerAutoShutdown();

        this.onAutoShutdown = onShutdown;

        // Programme la fermeture automatique
        scheduler.schedule(() -> {
            if (this.active) {
                System.out.println("⏰ Fermeture automatique de la télévision " + nom + " après " + delaiMinutes + " minutes");
                desactiver();
                if (onAutoShutdown != null) {
                    onAutoShutdown.accept(this);
                }
            }
        }, delaiMinutes, TimeUnit.MINUTES);

        System.out.println("⏰ Fermeture automatique programmée dans " + delaiMinutes + " minutes");
    }

    // Version avec Timer (alternative)
    public void programmerAutoShutdownAvecTimer(int delaiMinutes) {
        annulerAutoShutdown();

        autoOffTimer = new Timer();
        autoOffTimer.schedule(new TimerTask() {
            @Override
            public void run() {
                if (active) {
                    System.out.println("⏰ Fermeture automatique (Timer) de la télévision " + nom);
                    desactiver();
                }
            }
        }, delaiMinutes * 60 * 1000L);
    }

    public void annulerAutoShutdown() {
        if (scheduler != null && !scheduler.isShutdown()) {
            scheduler.shutdownNow();
            scheduler = Executors.newSingleThreadScheduledExecutor();
        }

        if (autoOffTimer != null) {
            autoOffTimer.cancel();
            autoOffTimer = null;
        }

        onAutoShutdown = null;
    }

    public boolean estAutoShutdownProgramme() {
        return !scheduler.isShutdown() || autoOffTimer != null;
    }

    // Méthodes pour gérer les chaînes et le volume
    public Television changerCanal(int channel) {
        setChannel(channel);
        return this;
    }

    public Television setChannel(int channel) {
        if (channel < 1 || channel > 200) {
            throw new IllegalArgumentException("Canal doit être entre 1 et 200");
        }
        this.channel = channel;
        if (active) {
            System.out.println("📺 " + nom + " - Canal changé à: " + channel);
            ajusterConsommation();
        }
        return this;
    }

    public Television setVolume(int volume) {
        if (volume < 0 || volume > 100) {
            throw new IllegalArgumentException("Volume doit être entre 0 et 100");
        }
        this.volume = volume;
        if (active) {
            System.out.println("📺 " + nom + " - Volume réglé à: " + volume);
            ajusterConsommation();
        }
        return this;
    }

    public Television augmenterVolume() {
        return setVolume(Math.min(100, volume + 5));
    }

    public Television baisserVolume() {
        return setVolume(Math.max(0, volume - 5));
    }

    public Television canalSuivant() {
        return setChannel(channel >= 200 ? 1 : channel + 1);
    }

    public Television canalPrecedent() {
        return setChannel(channel <= 1 ? 200 : channel - 1);
    }

    public void setModeEconomie() {
        if (active) {
            setVolume(Math.min(volume, 30));
            System.out.println("🌿 Mode économie activé: volume limité à 30");
            ajusterConsommation();
        }
    }

    public String getCanalActuel() {
        return String.format("Canal %03d", channel);
    }

    public String getNomCanal() {
        // Simulation de noms de chaînes
        switch (channel) {
            case 1: return "TF1";
            case 2: return "France 2";
            case 3: return "France 3";
            case 6: return "M6";
            case 8: return "C8";
            case 10: return "TMC";
            case 15: return "BFM TV";
            case 33: return "Canal+";
            case 50: return "Disney Channel";
            case 77: return "Netflix";
            case 100: return "YouTube";
            default: return "Chaîne " + channel;
        }
    }

    public String getInfoConsommation() {
        double consommationActuelle = getConsommation();
        double consommationJour = (consommationActuelle * 24) / 1000.0; // kWh par jour
        double coutJour = consommationJour * 0.20; // 0.20€/kWh

        return String.format("Consommation: %.1fW (%.2f kWh/jour, ~%.2f€/jour)",
                consommationActuelle, consommationJour, coutJour);
    }

    private void ajusterConsommation() {
        if (active) {
            this.consommation = getConsommation();
        }
    }

    public double calculerConsommationHeures(int heures) {
        return (getConsommation() * heures) / 1000.0; // en kWh
    }

    public String getDureeVisionnage() {
        if (dateActivation == null || !active) {
            return "Non allumée";
        }

        java.time.Duration duree = java.time.Duration.between(dateActivation, LocalDateTime.now());
        long heures = duree.toHours();
        long minutes = duree.toMinutesPart();

        return String.format("%dh %02dm", heures, minutes);
    }

    // Getters
    public int getChannel() {
        return channel;
    }

    public int getVolume() {
        return volume;
    }

    // Méthode de nettoyage
    public void cleanup() {
        annulerAutoShutdown();
        if (scheduler != null && !scheduler.isShutdown()) {
            scheduler.shutdown();
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Television that = (Television) o;
        return id.equals(that.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }

    @Override
    public String toString() {
        return String.format(
                "Television[id='%s', nom='%s', active=%s, piece='%s', " +
                        "channel=%d, volume=%d, consommation=%.1fW]",
                id, nom, active, piece, channel, volume, getConsommation()
        );
    }
    public void notifierChangement() {

        System.out.println("🔄 Modification détectée pour " + this.getNom());


    }
}