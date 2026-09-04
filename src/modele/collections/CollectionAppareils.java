package modele.collections;

import modele.appareils.Appareil;
import modele.exceptions.AppareilException;
import java.util.*;

public class CollectionAppareils {
    private final Map<String, Appareil> appareils;
    private final List<ActionHistorique> historiqueActions;
    private String utilisateurCourant = "Système";

    public CollectionAppareils() {
        this.appareils = new HashMap<>();
        this.historiqueActions = new ArrayList<>();
        // Le chargement depuis la BD est désactivé pour l'instant
        System.out.println("✅ [CollectionAppareils] Collection initialisée");
    }

    public void setUtilisateurCourant(String utilisateur) {
        this.utilisateurCourant = utilisateur;
    }

    public void ajouterAppareil(Appareil appareil) throws AppareilException {
        if (appareils.containsKey(appareil.getNom())) {
            throw new AppareilException("Appareil avec le nom " + appareil.getNom() + " existe déjà");
        }

        // 1. Ajouter en mémoire
        appareils.put(appareil.getNom(), appareil);

        // 2. Enregistrer dans l'historique
        enregistrerActionHistorique(
                appareil.getNom(),
                appareil.getNom(),
                "AJOUT",
                "N/A",
                appareil.estActif() ? "ALLUMÉ" : "ÉTEINT"
        );

        System.out.println("➕ [CollectionAppareils] Appareil '" + appareil.getNom() + "' ajouté");
    }

    public void supprimerAppareil(String nom) throws AppareilException {
        Appareil appareil = appareils.get(nom);
        if (appareil == null) {
            throw new AppareilException("Appareil avec le nom " + nom + " introuvable");
        }

        // 1. Enregistrer dans l'historique
        enregistrerActionHistorique(
                nom,
                appareil.getNom(),
                "SUPPRESSION",
                appareil.estActif() ? "ALLUMÉ" : "ÉTEINT",
                "SUPPRIMÉ"
        );

        // 2. Supprimer de la mémoire
        appareils.remove(nom);

        System.out.println("🗑️ [CollectionAppareils] Appareil '" + appareil.getNom() + "' supprimé");
    }

    public void mettreAJourAppareil(Appareil appareil) {
        String ancienEtat = appareils.containsKey(appareil.getNom()) ?
                (appareils.get(appareil.getNom()).estActif() ? "ALLUMÉ" : "ÉTEINT") : "INCONNU";

        // 1. Enregistrer dans l'historique si changement d'état
        if (!appareils.containsKey(appareil.getNom()) ||
                appareils.get(appareil.getNom()).estActif() != appareil.estActif()) {
            enregistrerActionHistorique(
                    appareil.getNom(),
                    appareil.getNom(),
                    appareil.estActif() ? "ALLUMER" : "ÉTEINDRE",
                    ancienEtat,
                    appareil.estActif() ? "ALLUMÉ" : "ÉTEINT"
            );
        }

        // 2. Mettre à jour en mémoire
        appareils.put(appareil.getNom(), appareil);

        System.out.println("🔄 [CollectionAppareils] Appareil '" + appareil.getNom() + "' mis à jour");
    }

    // ⭐ MÉTHODES POUR L'HISTORIQUE ⭐

    public void enregistrerActionHistorique(String idAppareil, String nomAppareil,
                                            String action, String ancienEtat, String nouvelEtat) {
        ActionHistorique historique = new ActionHistorique(
                idAppareil,
                nomAppareil,
                action,
                new Date(),
                utilisateurCourant,
                String.format("%s → %s", ancienEtat, nouvelEtat)
        );

        // Ajouter à la liste en mémoire
        historiqueActions.add(historique);

        System.out.println("📝 [Historique] " + action + " sur " + nomAppareil +
                " (" + ancienEtat + " → " + nouvelEtat + ")");
    }

    public List<ActionHistorique> obtenirHistorique() {
        // Retourner une copie triée par date décroissante
        List<ActionHistorique> copie = new ArrayList<>(historiqueActions);
        copie.sort((a1, a2) -> a2.getDate().compareTo(a1.getDate()));
        return copie;
    }

    public List<ActionHistorique> obtenirHistoriqueAppareil(String nomAppareil) {
        List<ActionHistorique> resultat = new ArrayList<>();
        for (ActionHistorique action : historiqueActions) {
            if (action.getNomAppareil().equals(nomAppareil)) {
                resultat.add(action);
            }
        }

        // Trier par date décroissante
        resultat.sort((a1, a2) -> a2.getDate().compareTo(a1.getDate()));

        return resultat;
    }

    public List<ActionHistorique> obtenirHistoriqueRecente(int limite) {
        List<ActionHistorique> historique = obtenirHistorique();
        int taille = Math.min(limite, historique.size());
        return historique.subList(0, taille);
    }

    // ⭐ MÉTHODES POUR LA GESTION DES APPAREILS ⭐

    public Appareil obtenirAppareil(String nom) throws AppareilException {
        Appareil appareil = appareils.get(nom);
        if (appareil == null) {
            throw new AppareilException("Appareil avec le nom " + nom + " introuvable");
        }
        return appareil;
    }

    public List<Appareil> obtenirTousLesAppareils() {
        return new ArrayList<>(appareils.values());
    }

    public List<Appareil> obtenirAppareilsActifs() {
        List<Appareil> actifs = new ArrayList<>();
        for (Appareil appareil : appareils.values()) {
            if (appareil.estActif()) {
                actifs.add(appareil);
            }
        }
        return actifs;
    }

    public int obtenirNombreAppareils() {
        return appareils.size();
    }

    public double obtenirConsommationTotale() {
        double consommation = 0.0;
        for (Appareil appareil : appareils.values()) {
            consommation += appareil.getConsommation();
        }
        return consommation;
    }

    public List<Appareil> obtenirAppareilsParPiece(String nomPiece) {
        List<Appareil> appareilsPiece = new ArrayList<>();

        if (nomPiece == null) {
            return appareilsPiece; // Retourne une liste vide si nomPiece est null
        }

        for (Appareil appareil : appareils.values()) {
            String pieceAppareil = String.valueOf(appareil.getPiece());
            if (pieceAppareil != null && pieceAppareil.equalsIgnoreCase(nomPiece)) {
                appareilsPiece.add(appareil);
            }
        }
        return appareilsPiece;
    }
/*
    public List<Appareil> obtenirAppareilsParPiece(String nomPiece) {
        List<Appareil> appareilsPiece = new ArrayList<>();
        for (Appareil appareil : appareils.values()) {
            if (appareil.getPiece() != null && appareil.getPiece().equalsIgnoreCase(nomPiece))
        }
        return appareilsPiece;
    }*/

    public void allumerAppareil(String nomAppareil) throws AppareilException {
        Appareil appareil = obtenirAppareil(nomAppareil);
        if (!appareil.estActif()) {
            appareil.activer();
            mettreAJourAppareil(appareil);
        }
    }

    public void eteindreAppareil(String nomAppareil) throws AppareilException {
        Appareil appareil = obtenirAppareil(nomAppareil);
        if (appareil.estActif()) {
            appareil.desactiver();
            mettreAJourAppareil(appareil);
        }
    }

    public void basculerAppareil(String nomAppareil) throws AppareilException {
        Appareil appareil = obtenirAppareil(nomAppareil);
        if (appareil.estActif()) {
            eteindreAppareil(nomAppareil);
        } else {
            allumerAppareil(nomAppareil);
        }
    }

    public void viderCollection() {
        appareils.clear();
        historiqueActions.clear();
        System.out.println("🧹 [CollectionAppareils] Collection vidée");
    }

    public boolean contientAppareil(String nom) {
        return appareils.containsKey(nom);
    }
}
