package controleur;

import modele.appareils.*;
import modele.collections.CollectionAppareils;
import modele.exceptions.AppareilException;
import modele.exceptions.AccesRefuseException;
import modele.utilisateurs.Utilisateur;

public class AppareilControleur {
    private final CollectionAppareils appareils;
    private final Utilisateur utilisateurActif;

    public AppareilControleur(CollectionAppareils appareils, Utilisateur utilisateurActif) {
        this.appareils = appareils;
        this.utilisateurActif = utilisateurActif;
    }

    public void activerAppareil(String idAppareil) throws AppareilException, AccesRefuseException {
        if (!utilisateurActif.peutContrôlerAppareils()) {
            throw new AccesRefuseException("Vous n'avez pas les permissions pour contrôler les appareils");
        }
        Appareil app = appareils.obtenirAppareil(idAppareil);
        String ancienEtat = app.estActif() ? "ACTIF" : "INACTIF";
        app.activer();
        // CORRECTION: Utilisez enregistrerActionHistorique avec 5 paramètres
        appareils.enregistrerActionHistorique(idAppareil, app.getNom(), "ACTIVATION", ancienEtat, "ACTIF");
    }

    public void desactiverAppareil(String idAppareil) throws AppareilException, AccesRefuseException {
        if (!utilisateurActif.peutContrôlerAppareils()) {
            throw new AccesRefuseException("Vous n'avez pas les permissions pour contrôler les appareils");
        }
        Appareil app = appareils.obtenirAppareil(idAppareil);
        String ancienEtat = app.estActif() ? "ACTIF" : "INACTIF";
        app.desactiver();
        // CORRECTION: Utilisez enregistrerActionHistorique avec 5 paramètres
        appareils.enregistrerActionHistorique(idAppareil, app.getNom(), "DESACTIVATION", ancienEtat, "INACTIF");
    }

    public void reglezTemperature(String idAppareil, double temperature)
            throws AppareilException, AccesRefuseException {
        if (!utilisateurActif.peutContrôlerAppareils()) {
            throw new AccesRefuseException("Vous n'avez pas les permissions pour contrôler les appareils");
        }
        Appareil app = appareils.obtenirAppareil(idAppareil);
        if (app instanceof Climatisation clim) {
            double ancienneTemp = clim.getTemperatureConsigne();
            clim.setTemperatureConsigne(temperature);
            // CORRECTION: Utilisez enregistrerActionHistorique
            appareils.enregistrerActionHistorique(idAppareil, app.getNom(),
                    "TEMPERATURE_CHANGEE",
                    "Temp:" + ancienneTemp,
                    "Temp:" + temperature);
        } else {
            throw new AppareilException("L'appareil n'est pas une climatisation");
        }
    }

    public void changerModeClimatisation(String idAppareil, Climatisation.Mode mode)
            throws AppareilException, AccesRefuseException {
        if (!utilisateurActif.peutContrôlerAppareils()) {
            throw new AccesRefuseException("Vous n'avez pas les permissions pour contrôler les appareils");
        }
        Appareil app = appareils.obtenirAppareil(idAppareil);
        if (app instanceof Climatisation clim) {
            Climatisation.Mode ancienMode = clim.getMode();
            clim.setMode(mode);
            // CORRECTION: Utilisez enregistrerActionHistorique
            appareils.enregistrerActionHistorique(idAppareil, app.getNom(),
                    "MODE_CLIM_CHANGÉ",
                    "Mode:" + ancienMode,
                    "Mode:" + mode);
        } else {
            throw new AppareilException("L'appareil n'est pas une climatisation");
        }
    }

    public void reglezVolumeTV(String idAppareil, int volume)
            throws AppareilException, AccesRefuseException {
        if (!utilisateurActif.peutContrôlerAppareils()) {
            throw new AccesRefuseException("Vous n'avez pas les permissions pour contrôler les appareils");
        }
        Appareil app = appareils.obtenirAppareil(idAppareil);
        if (app instanceof Television tv) {
            int ancienVolume = tv.getVolume();
            tv.setVolume(volume);
            // CORRECTION: Utilisez enregistrerActionHistorique
            appareils.enregistrerActionHistorique(idAppareil, app.getNom(),
                    "VOLUME_CHANGÉ",
                    "Vol:" + ancienVolume,
                    "Vol:" + volume);
        } else {
            throw new AppareilException("L'appareil n'est pas une télévision");
        }
    }

    public void changerChaineTV(String idAppareil, int channel)
            throws AppareilException, AccesRefuseException {
        if (!utilisateurActif.peutContrôlerAppareils()) {
            throw new AccesRefuseException("Vous n'avez pas les permissions pour contrôler les appareils");
        }
        Appareil app = appareils.obtenirAppareil(idAppareil);
        if (app instanceof Television tv) {
            int ancienChannel = tv.getChannel();
            tv.setChannel(channel);
            // CORRECTION: Utilisez enregistrerActionHistorique
            appareils.enregistrerActionHistorique(idAppareil, app.getNom(),
                    "CHAINÉ_CHANGÉE",
                    "Ch:" + ancienChannel,
                    "Ch:" + channel);
        } else {
            throw new AppareilException("L'appareil n'est pas une télévision");
        }
    }

    public void demarrerEnregistrementCamera(String idAppareil)
            throws AppareilException, AccesRefuseException {
        if (!utilisateurActif.peutAccederSecurite()) {
            throw new AccesRefuseException("Vous n'avez pas les permissions pour accéder aux caméras");
        }
        Appareil app = appareils.obtenirAppareil(idAppareil);
        if (app instanceof Camera camera) {
            camera.demarrerEnregistrement();
            // CORRECTION: Utilisez enregistrerActionHistorique
            appareils.enregistrerActionHistorique(idAppareil, app.getNom(),
                    "ENREGISTREMENT_DEMARRÉ",
                    "Arrêté",
                    "En cours");
        } else {
            throw new AppareilException("L'appareil n'est pas une caméra");
        }
    }

    public void arreterEnregistrementCamera(String idAppareil)
            throws AppareilException, AccesRefuseException {
        if (!utilisateurActif.peutAccederSecurite()) {
            throw new AccesRefuseException("Vous n'avez pas les permissions pour accéder aux caméras");
        }
        Appareil app = appareils.obtenirAppareil(idAppareil);
        if (app instanceof Camera camera) {
            camera.arreterEnregistrement();
            // CORRECTION: Utilisez enregistrerActionHistorique
            appareils.enregistrerActionHistorique(idAppareil, app.getNom(),
                    "ENREGISTREMENT_ARRÊTÉ",
                    "En cours",
                    "Arrêté");
        } else {
            throw new AppareilException("L'appareil n'est pas une caméra");
        }
    }

    public String obtenirEtatAppareil(String idAppareil) throws AppareilException {
        Appareil app = appareils.obtenirAppareil(idAppareil);
        return app.getEtat();
    }
}