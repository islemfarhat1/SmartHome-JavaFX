package modele.collections;

import modele.exceptions.AccesRefuseException;
import modele.utilisateurs.Utilisateur;

import java.io.Serializable;
import java.util.*;
import java.util.stream.Collectors;

public class CollectionUtilisateurs  implements Serializable {
    private final Map<String, Utilisateur> utilisateurs;
    private Utilisateur utilisateurActif;

    public CollectionUtilisateurs() {
        this.utilisateurs = new HashMap<>();
        this.utilisateurActif = null;
    }

    public void ajouterUtilisateur(Utilisateur utilisateur) throws AccesRefuseException {
        if (utilisateurs.containsKey(utilisateur.getId())) {
            throw new AccesRefuseException("Utilisateur avec l'ID " + utilisateur.getId() + " existe déjà");
        }
        utilisateurs.put(utilisateur.getId(), utilisateur);
    }

    public void supprimerUtilisateur(String idUtilisateur) throws AccesRefuseException {
        if (!utilisateurs.containsKey(idUtilisateur)) {
            throw new AccesRefuseException("Utilisateur avec l'ID " + idUtilisateur + " introuvable");
        }
        if (utilisateurActif != null && utilisateurActif.getId().equals(idUtilisateur)) {
            utilisateurActif = null;
        }
        utilisateurs.remove(idUtilisateur);
    }

    public Utilisateur obtenirUtilisateur(String idUtilisateur) throws AccesRefuseException {
        Utilisateur user = utilisateurs.get(idUtilisateur);
        if (user == null) {
            throw new AccesRefuseException("Utilisateur avec l'ID " + idUtilisateur + " introuvable");
        }
        return user;
    }

    public List<Utilisateur> obtenirTousLesUtilisateurs() {
        return new ArrayList<>(utilisateurs.values());
    }

    public List<Utilisateur> obtenirUtilisateursByProfil(Utilisateur.Profil profil) {
        return utilisateurs.values().stream()
                .filter(u -> u.getProfil() == profil)
                .collect(Collectors.toList());
    }

    public void definirUtilisateurActif(String idUtilisateur) throws AccesRefuseException {
        this.utilisateurActif = obtenirUtilisateur(idUtilisateur);
    }

    public Utilisateur obtenirUtilisateurActif() {
        return utilisateurActif;
    }

    public void verifierAccesSecurite() throws AccesRefuseException {
        if (utilisateurActif == null || !utilisateurActif.peutAccederSecurite()) {
            throw new AccesRefuseException("Accès à la sécurité refusé pour cet utilisateur");
        }
    }

    public void verifierAccesHistorique() throws AccesRefuseException {
        if (utilisateurActif == null || !utilisateurActif.peutAccederHistorique()) {
            throw new AccesRefuseException("Accès à l'historique refusé pour cet utilisateur");
        }
    }
}
