package modele.collections;

import java.util.Date;
import java.text.SimpleDateFormat;

public class ActionHistorique {
        private String idAppareil;
        private String nomAppareil;
        private String action;
        private Date date;
        private String utilisateur;
        private String details;

        public ActionHistorique(String idAppareil, String nomAppareil, String action,
                                Date date, String utilisateur, String details) {
            this.idAppareil = idAppareil;
            this.nomAppareil = nomAppareil;
            this.action = action;
            this.date = date;
            this.utilisateur = utilisateur;
            this.details = details;
        }

        // Getters
        public String getIdAppareil() { return idAppareil; }
        public String getNomAppareil() { return nomAppareil; }
        public String getAction() { return action; }
        public Date getDate() { return date; }
        public String getUtilisateur() { return utilisateur; }
        public String getDetails() { return details; }

        // Méthode d'affichage
        @Override
        public String toString() {
            return String.format("[%tH:%tM:%tS] %s - %s sur '%s' (%s)",
                    date, date, date, utilisateur, action, nomAppareil, details);
        }
    }

