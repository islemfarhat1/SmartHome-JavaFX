package modele.pieces;

import modele.appareils.Appareil;
import java.util.ArrayList;
import java.util.List;

public final class Jardin implements Piece {
    private final String id;
    private final String nom;
    private final List<Appareil> appareils;

    public Jardin(String id, String nom) {
        this.id = id;
        this.nom = nom;
        this.appareils = new ArrayList<>();
    }

    @Override
    public String getId() { return id; }

    @Override
    public String getNom() { return nom; }

    @Override
    public List<Appareil> getAppareils() { return new ArrayList<>(appareils); }

    @Override
    public void ajouterAppareil(Appareil appareil) {
        appareils.add(appareil);
    }

    @Override
    public void supprimerAppareil(String idAppareil) {
        appareils.removeIf(a -> a.getId().equals(idAppareil));
    }

    @Override
    public double obtenirConsommationEnergieSimulee() {
        return appareils.stream()
                .filter(Appareil::estActif)
                .count() * 0.5; // Moins de consommation dans le jardin
    }

    @Override
    public double getSuperficie() {
        return 0;
    }

    @Override
    public String getType() {
        return "Jardin";
    }
}