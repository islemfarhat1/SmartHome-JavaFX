package controleur;

import dao.DatabaseManager;
import modele.Maison;
import modele.intelligence.IAAgent;
import java.util.List;
import java.util.ArrayList;
import service.SmartHomeChatbot;
/**
 * Contrôleur pour l'intelligence artificielle
 * Fait le lien entre la vue et l'agent IA
 */
public class IAController {
    private final IAAgent iaAgent;
    private final Maison maison;
    private final SmartHomeChatbot chatbot; // REMPLACEZ IAChatbotService

    public IAController(Maison maison) {
        this.maison = maison;
        this.iaAgent = new IAAgent(maison);
        this.chatbot = new SmartHomeChatbot(maison); // NOUVEAU
        DatabaseManager.peuplerDonneesTest();
    }

    public String getMessageAccueil() {
        String modeActuel = maison.getModeExploitation().toString();
        return iaAgent.genererMessageAccueilAvecMode(modeActuel);
    }


    public String traiterQuestionChatbot(String question) {
        sauvegarderInteraction(question);
        return iaAgent.traiterQuestionChatbot(question);
    }

    /**
     * Obtient l'analyse de consommation
     */
    public String getAnalyseConsommation() {
        return iaAgent.analyserConsommation();
    }

    /**
     * Obtient le score de confort (0-100)
     */
    public int getScoreConfort() {
        return iaAgent.calculerScoreConfort();
    }



    public List<String> getConseils() {
        return iaAgent.genererConseilsIntelligents();
    }


    public String getConseilsTextuel() {
        List<String> conseils = getConseils();
        StringBuilder sb = new StringBuilder("💡 **Conseils personnalisés :**\n\n");
        for (int i = 0; i < conseils.size(); i++) {
            sb.append(i + 1).append(". ").append(conseils.get(i)).append("\n");
        }
        return sb.toString();
    }
    private void sauvegarderInteraction(String question) {
        try {
            // Sauvegarder dans un fichier log ou base de données
            System.out.println("💾 Interaction sauvegardée : " + question.substring(0, Math.min(50, question.length())) + "...");
            // Ici vous pourriez sauvegarder dans votre base de données
            // Exemple : DatabaseManager.sauvegarderHistorique(question, reponse);
        } catch (Exception e) {
            System.err.println("❌ Erreur sauvegarde interaction: " + e.getMessage());
        }
    }


    public List<String> getRappels() {
        return iaAgent.genererRappelsIntelligents();
    }


    public List<String> getConseilsEconomie() {
        try {
            // Utilise les conseils intelligents de l'IA
            List<String> conseils = iaAgent.genererConseilsIntelligents();

            // Si l'IA retourne des conseils, les utiliser
            if (conseils != null && !conseils.isEmpty()) {
                return conseils;
            }

            // Fallback : conseils par défaut
            return genererConseilsEconomieParDefaut();

        } catch (Exception e) {
            System.err.println("Erreur getConseilsEconomie: " + e.getMessage());
            return genererConseilsEconomieParDefaut();
        }
    }

    /**
     * Force un rafraîchissement de toutes les analyses IA
     */
    public void rafraichirAnalyse() {
        iaAgent.rafraichirAnalyse();
    }

    /**
     * Obtient le mode actuel de la maison
     */
    public String getModeActuel() {
        return maison.getModeExploitation().toString();
    }

    /**
     * ⭐ NOUVELLE MÉTHODE : Obtenir le mode de la maison (alias pour la vue)
     */
    public String getModeMaison() {
        return getModeActuel();
    }

    /**
     * Getter pour l'agent IA (optionnel)
     */
    public IAAgent getIaAgent() {
        return iaAgent;
    }

    /**
     * Méthode pour obtenir une réponse avec sauvegarde historique
     */
    public String getReponseAvecHistorique(String question, String username) {
        // 1. Générer la réponse normalement
        String reponse = traiterQuestionChatbot(question);

        // 2. Sauvegarder dans SQLite (si tu as DatabaseAuthAdapter)
        if (username != null && !username.isEmpty()) {
            try {
                // Utilise HistoriqueDAO directement
                dao.HistoriqueDAO.sauvegarderConversation(
                        getUserIdFromUsername(username), // Tu dois créer cette méthode
                        question,
                        reponse
                );
            } catch (Exception e) {
                System.err.println("Erreur sauvegarde historique: " + e.getMessage());
            }
        }

        return reponse;
    }


    public String getReponseSimple(String question) {
        return traiterQuestionChatbot(question);
    }


    private List<String> genererConseilsEconomieParDefaut() {
        List<String> conseils = new ArrayList<>();
        String mode = maison.getModeExploitation().toString();

        // Conseils basés sur le mode actuel
        switch (mode) {
            case "NUIT":
                conseils.add("🌙 Éteignez les lumières dans les chambres vides");
                conseils.add("❄️ Réduisez la climatisation de 2°C pour économiser");
                conseils.add("📺 Pensez à éteindre la TV avant de dormir");
                break;

            case "ECONOMIE":
                conseils.add("💰 Excellent choix ! Continuez avec le mode Économie");
                conseils.add("💡 Baissez la luminosité des pièces peu utilisées");
                conseils.add("⚡ Débranchez les appareils en veille");
                break;

            case "TRAVAIL":
                conseils.add("💼 Optimisez l'éclairage de votre bureau");
                conseils.add("🖥️ Désactivez les notifications pour rester concentré");
                conseils.add("❄️ Maintenez une température confortable à 21°C");
                break;

            case "VACANCES":
                conseils.add("🏖️ La simulation de présence est active");
                conseils.add("🔒 Vérifiez que toutes les portes sont verrouillées");
                conseils.add("❄️ Climatisation en mode minimal pour économiser");
                break;

            default: // NORMAL
                conseils.add("💡 Vérifiez les lumières dans les pièces vides");
                conseils.add("❄️ Optimisez la température de la climatisation");
                conseils.add("⚡ Mode " + mode + " activé - Bonne gestion !");
                break;
        }

        return conseils;
    }


    private int getUserIdFromUsername(String username) {
        try {
            // Exemple simple - à adapter selon ta base de données
            java.sql.Connection conn = java.sql.DriverManager.getConnection("jdbc:sqlite:smarthome.db");
            java.sql.PreparedStatement stmt = conn.prepareStatement(
                    "SELECT id FROM utilisateurs WHERE username = ?"
            );
            stmt.setString(1, username);
            java.sql.ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return rs.getInt("id");
            }
            conn.close();
        } catch (Exception e) {
            System.err.println("Erreur récupération ID utilisateur: " + e.getMessage());
        }
        return 1; // ID par défaut (admin)
    }
}