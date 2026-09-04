package service;

import dao.DatabaseManager;
import modele.Maison;
import java.sql.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * 🤖 SMART HOME CHATBOT PROFESSIONNEL - VERSION COMPLÈTE AMÉLIORÉE
 * Version corrigée avec meilleure détection de contexte et sans bugs d'affichage
 */
public class SmartHomeChatbot {
    private final Maison maison;
    private Connection conn;
    private final Map<String, Integer> connaissanceAppareils;
    private final Map<String, String> historiqueConversations;

    // Constantes d'affichage
    private static final String SEPARATOR = "══════════════════════════════";

    // Patterns de reconnaissance améliorés
    private static final Map<String, Pattern> PATTERNS = new HashMap<>();

    static {
        // Patterns simplifiés pour une détection plus fiable
        PATTERNS.put("salutation", Pattern.compile(
                "^(bonjour|salut|coucou|hello|hi|hey|bonsoir|yo|slt|cc|good morning|good evening)$",
                Pattern.CASE_INSENSITIVE
        ));

        PATTERNS.put("lumiere", Pattern.compile(
                ".*(lumière|lumiere|lampe|éclairage|eclairage|light|lumières|lampes|éclairages).*",
                Pattern.CASE_INSENSITIVE
        ));

        PATTERNS.put("consommation", Pattern.compile(
                ".*(consommation|énergie|energie|électricité|electricite|kwh|watt|conso|consomme|énergie).*",
                Pattern.CASE_INSENSITIVE
        ));

        PATTERNS.put("piece", Pattern.compile(
                ".*(pièce|piece|pieces|pièces|salon|cuisine|chambre|salle de bain|couloir|bureau|garage).*",
                Pattern.CASE_INSENSITIVE
        ));

        PATTERNS.put("conseil", Pattern.compile(
                ".*(conseil|conseils|astuce|astuces|économie|economie|économiser|economiser|optimiser|aide|recommandation).*",
                Pattern.CASE_INSENSITIVE
        ));

        PATTERNS.put("etat", Pattern.compile(
                ".*(état|etat|status|statut|situation|info|informations|global|maison).*",
                Pattern.CASE_INSENSITIVE
        ));

        PATTERNS.put("mode", Pattern.compile(
                ".*(mode|modes|configuration|réglage|reglage|paramètre|parametre|fonctionnement).*",
                Pattern.CASE_INSENSITIVE
        ));

        PATTERNS.put("maintenance", Pattern.compile(
                ".*(durée de vie|duree de vie|vie|remplacer|usure|maintenance|vétuste|ancien|âge).*",
                Pattern.CASE_INSENSITIVE
        ));

        PATTERNS.put("securite", Pattern.compile(
                ".*(caméra|camera|sécurité|securite|surveillance|porte|portes|verrou|alarme).*",
                Pattern.CASE_INSENSITIVE
        ));

        PATTERNS.put("climatisation", Pattern.compile(
                ".*(climatisation|clim|température|temperature|chaud|froid|chauffage|thermostat).*",
                Pattern.CASE_INSENSITIVE
        ));

        PATTERNS.put("tv", Pattern.compile(
                ".*(tv|télévision|television|télé|tele|écran|ecran|téléviseur).*",
                Pattern.CASE_INSENSITIVE
        ));
    }

    public SmartHomeChatbot(Maison maison) {
        this.maison = maison;
        this.connaissanceAppareils = new HashMap<>();
        this.historiqueConversations = new LinkedHashMap<>();

        try {
            this.conn = DatabaseManager.getConnection();
            initialiserIntelligence();
            System.out.println("✅ Chatbot Pro initialisé avec succès");
        } catch (SQLException e) {
            System.err.println("❌ Erreur initialisation chatbot: " + e.getMessage());
        }
    }

    private void initialiserIntelligence() {
        try {
            // Créer la table d'intelligence si elle n'existe pas
            Statement stmt = conn.createStatement();
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS chatbot_intelligence (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    pattern_question TEXT NOT NULL,
                    type_reponse TEXT NOT NULL,
                    template_reponse TEXT NOT NULL,
                    priorite INTEGER DEFAULT 1,
                    contexte TEXT,
                    date_apprentissage TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                )
            """);

            // Vérifier si la table est vide
            ResultSet rs = stmt.executeQuery("SELECT COUNT(*) as count FROM chatbot_intelligence");
            if (rs.next() && rs.getInt("count") == 0) {
                peuplerIntelligenceDeBase();
            }

            // Charger les connaissances sur les appareils
            chargerConnaissanceAppareils();

            stmt.close();

        } catch (SQLException e) {
            System.err.println("⚠️ Erreur initialisation intelligence: " + e.getMessage());
        }
    }

    private void peuplerIntelligenceDeBase() {
        String[][] intelligence = {
                {"bonjour|salut|coucou|hello|hi", "salutation", "👋 {salutation} ! Je suis votre assistant domotique.\n\n🏠 **Votre maison en un coup d'œil**\n• Mode : {mode}\n• Pièces : {nb_pieces}\n• Appareils : {appareils_actifs}/{appareils_total} actifs\n• Consommation : {consommation}kWh\n\n💡 Que puis-je faire pour vous ?", "1", "general"},
                {"consommation|énergie|électricité|kwh", "energie", "⚡ **ANALYSE ÉNERGÉTIQUE**\n{separator}\n{details_consommation}\n\n💡 **Recommandations** :\n{recommandations_energie}", "1", "energie"},
                {"lumière|lumières|lampe|éclairage", "lumiere", "💡 **LUMIÈRES INTELLIGENTES**\n{separator}\n{details_lumieres}\n\n📊 **Statistiques** : {stats_lumieres}\n💡 **Conseils** :\n{conseils_lumieres}", "1", "lumiere"},
                {"conseil|astuce|économie|économiser", "conseil", "💡 **CONSEILS PERSONNALISÉS**\n{separator}\n{situation}\n\n🎯 **Conseils prioritaires** :\n{liste_conseils}\n\n📈 **Impact estimé** :\n{impact}", "1", "conseil"},
                {"pièce|salon|cuisine|chambre", "piece", "🏠 **PIÈCES DE LA MAISON**\n{separator}\n{liste_pieces}", "1", "piece"},
                {"état|etat|status|situation", "etat", "📊 **ÉTAT GÉNÉRAL**\n{separator}\n{mode_actuel}\n{statistiques}\n{alertes}\n\n💡 **Recommandations** :\n{recommandations}", "1", "etat"}
        };

        try (PreparedStatement pstmt = conn.prepareStatement(
                "INSERT INTO chatbot_intelligence (pattern_question, type_reponse, template_reponse, priorite, contexte) VALUES (?, ?, ?, ?, ?)")) {

            for (String[] ligne : intelligence) {
                pstmt.setString(1, ligne[0]);
                pstmt.setString(2, ligne[1]);
                pstmt.setString(3, ligne[2]);
                pstmt.setInt(4, Integer.parseInt(ligne[3]));
                pstmt.setString(5, ligne[4]);
                pstmt.addBatch();
            }
            pstmt.executeBatch();
            System.out.println("✅ Intelligence de base chargée");

        } catch (SQLException e) {
            System.err.println("❌ Erreur chargement intelligence: " + e.getMessage());
        }
    }

    private void chargerConnaissanceAppareils() {
        try {
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("""
                SELECT nom, type, piece, 
                       CASE WHEN etat LIKE '%ALLUM%' OR etat LIKE '%ON%' THEN 1 ELSE 0 END as actif,
                       consommation
                FROM appareils
            """);

            while (rs.next()) {
                String nom = rs.getString("nom");
                int score = rs.getInt("actif") * 10 + 5;
                connaissanceAppareils.put(nom.toLowerCase(), score);
            }

            System.out.println("📱 Connaissance de " + connaissanceAppareils.size() + " appareils chargée");

            stmt.close();

        } catch (SQLException e) {
            System.err.println("⚠️ Erreur chargement appareils: " + e.getMessage());
        }
    }

    /**
     * ✅ MÉTHODE PRINCIPALE AMÉLIORÉE
     */
    public String repondre(String question) {
        if (question == null || question.trim().isEmpty()) {
            return "🤖 Je n'ai pas entendu votre question. Pouvez-vous répéter ?";
        }

        String questionLower = question.toLowerCase().trim();
        System.out.println("🧠 Question: \"" + question + "\"");

        // Ignorer les réponses numéricules simples
        if (questionLower.matches("^\\d+$")) {
            return genererReponsePourNombre(questionLower);
        }

        // Analyser le contexte de manière fiable
        String contexte = analyserContexteFiable(questionLower);
        System.out.println("🔍 Contexte détecté: " + contexte);

        // Générer la réponse intelligente
        Map<String, String> donnees = collecterDonneesFiables();
        String reponse = genererReponseIntelligente(questionLower, contexte, donnees);

        // Mémoriser l'interaction (limité à 50)
        if (historiqueConversations.size() > 50) {
            String oldestKey = historiqueConversations.keySet().iterator().next();
            historiqueConversations.remove(oldestKey);
        }
        historiqueConversations.put(question, reponse);

        return reponse;
    }

    private String genererReponsePourNombre(String nombre) {
        return "🤖 **ASSISTANT DOMOTIQUE**\n" + SEPARATOR + "\n\n" +
                "Je vois que vous avez tapé un nombre (" + nombre + ").\n\n" +
                "💡 **Pour interagir avec votre maison, posez une question comme :**\n" +
                "• \"Bonjour, quel est l'état de la maison ?\"\n" +
                "• \"Consommation actuelle\"\n" +
                "• \"Lumières allumées\"\n" +
                "• \"Conseils pour économiser\"";
    }

    /**
     * ✅ ANALYSE DE CONTEXTE FIABLE
     */
    private String analyserContexteFiable(String question) {
        // 1. Vérifier les patterns simples d'abord
        for (Map.Entry<String, Pattern> entry : PATTERNS.entrySet()) {
            if (entry.getValue().matcher(question).matches()) {
                return entry.getKey();
            }
        }

        // 2. Vérifier les appareils spécifiques
        for (String nomAppareil : connaissanceAppareils.keySet()) {
            if (question.contains(nomAppareil)) {
                return "appareil:" + nomAppareil;
            }
        }

        // 3. Vérifier les pièces spécifiques
        String[] pieces = {"salon", "cuisine", "chambre", "salle de bain", "salle de bains", "couloir", "bureau", "garage"};
        for (String piece : pieces) {
            if (question.contains(piece)) {
                return "piece_specifique:" + piece;
            }
        }

        // 4. Vérifier dans la base de données d'intelligence
        try {
            String sql = "SELECT type_reponse FROM chatbot_intelligence WHERE ? LIKE '%' || pattern_question || '%' ORDER BY priorite DESC LIMIT 1";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, question);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getString("type_reponse");
            }

            pstmt.close();
        } catch (SQLException e) {
            // Ignorer, on utilise le contexte par défaut
        }

        return "general";
    }

    /**
     * ✅ COLLECTE DE DONNÉES FIABLES
     */
    private Map<String, String> collecterDonneesFiables() {
        Map<String, String> donnees = new HashMap<>();

        try {
            LocalDateTime now = LocalDateTime.now();
            donnees.put("heure", now.format(DateTimeFormatter.ofPattern("HH:mm")));
            donnees.put("date", now.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
            donnees.put("moment", getMomentJournee(now.getHour()));

            // Mode maison
            donnees.put("mode", maison.getModeExploitation().toString());

            // Statistiques globales
            String sqlStats = """
                SELECT 
                    COUNT(*) as total_appareils,
                    SUM(CASE 
                        WHEN etat IS NOT NULL 
                        AND (etat LIKE '%ALLUM%' OR etat LIKE '%ACTIF%' OR etat = 'ON' OR etat LIKE '%OUVERT%') 
                        THEN 1 ELSE 0 END) as actifs,
                    COALESCE(SUM(
                        CASE WHEN etat IS NOT NULL 
                             AND (etat LIKE '%ALLUM%' OR etat LIKE '%ACTIF%' OR etat = 'ON') 
                             THEN consommation ELSE 0 END
                    ), 0) as conso_w,
                    COUNT(DISTINCT piece) as nb_pieces
                FROM appareils
            """;

            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sqlStats);

            if (rs.next()) {
                int total = rs.getInt("total_appareils");
                int actifs = rs.getInt("actifs");
                double consoW = rs.getDouble("conso_w");
                double consoKwh = consoW / 1000.0;
                int nbPieces = rs.getInt("nb_pieces");

                donnees.put("appareils_total", String.valueOf(total));
                donnees.put("appareils_actifs", String.valueOf(actifs));
                donnees.put("consommation", String.format("%.2f", consoKwh));
                donnees.put("nb_pieces", String.valueOf(Math.max(1, nbPieces)));

                double pourcentage = total > 0 ? (actifs * 100.0 / total) : 0;
                donnees.put("pourcentage_actifs", String.format("%.0f%%", pourcentage));
                donnees.put("niveau_conso", getNiveauConsommation(consoW));
            }

            rs.close();
            stmt.close();

            // Données spécifiques par type
            collecterDonneesParType(donnees);

            // Alertes
            collecterAlertes(donnees);

        } catch (SQLException e) {
            System.err.println("❌ Erreur collecte données: " + e.getMessage());
            setValeursParDefaut(donnees);
        }

        // Ajouter le séparateur pour les templates
        donnees.put("separator", SEPARATOR);

        return donnees;
    }

    private void setValeursParDefaut(Map<String, String> donnees) {
        donnees.put("appareils_total", "0");
        donnees.put("appareils_actifs", "0");
        donnees.put("consommation", "0.00");
        donnees.put("nb_pieces", "0");
        donnees.put("pourcentage_actifs", "0%");
        donnees.put("niveau_conso", "⚠️ Inconnu");
        donnees.put("mode", "NORMAL");
    }

    private void collecterDonneesParType(Map<String, String> donnees) throws SQLException {
        Statement stmt = conn.createStatement();

        // Lumières
        String sqlLumieres = """
            SELECT 
                COUNT(*) as total,
                SUM(CASE WHEN etat LIKE '%ALLUM%' OR etat LIKE '%ON%' THEN 1 ELSE 0 END) as actives,
                COALESCE(SUM(
                    CASE WHEN etat LIKE '%ALLUM%' OR etat LIKE '%ON%' 
                    THEN consommation ELSE 0 END
                ), 0) as conso
            FROM appareils 
            WHERE type LIKE '%LUMIERE%' OR type LIKE '%LUMIÈRE%' OR type LIKE '%LIGHT%'
        """;

        ResultSet rs = stmt.executeQuery(sqlLumieres);
        if (rs.next()) {
            int total = rs.getInt("total");
            int actives = rs.getInt("actives");
            double conso = rs.getDouble("conso");

            donnees.put("lumieres_total", String.valueOf(total));
            donnees.put("lumieres_actives", String.valueOf(actives));
            donnees.put("conso_lumieres", String.format("%.0fW", conso));

            if (total > 0) {
                double pourcentage = (actives * 100.0) / total;
                donnees.put("lumieres_pourcentage", String.format("%.0f%%", pourcentage));
            }
        }

        // Climatisations
        String sqlClim = """
            SELECT 
                COUNT(*) as total,
                SUM(CASE WHEN etat LIKE '%ALLUM%' OR etat LIKE '%ON%' THEN 1 ELSE 0 END) as actives
            FROM appareils 
            WHERE type LIKE '%CLIM%' OR type LIKE '%CHAUFFAGE%'
        """;

        rs = stmt.executeQuery(sqlClim);
        if (rs.next()) {
            donnees.put("clim_total", String.valueOf(rs.getInt("total")));
            donnees.put("clim_actives", String.valueOf(rs.getInt("actives")));
        }

        rs.close();
        stmt.close();
    }

    private void collecterAlertes(Map<String, String> donnees) throws SQLException {
        List<String> alertes = new ArrayList<>();

        // Vérifier les portes ouvertes
        String sqlPortes = """
            SELECT COUNT(*) as portes_ouvertes
            FROM appareils 
            WHERE type LIKE '%PORTE%' 
              AND (etat LIKE '%OUVERT%' OR etat = 'OPEN')
        """;

        Statement stmt = conn.createStatement();
        ResultSet rs = stmt.executeQuery(sqlPortes);
        if (rs.next() && rs.getInt("portes_ouvertes") > 0) {
            alertes.add("Porte(s) ouverte(s) détectée(s)");
        }

        // Vérifier consommation élevée
        double conso = Double.parseDouble(donnees.getOrDefault("consommation", "0"));
        if (conso > 2.0) {
            alertes.add("Consommation élevée (>2kWh)");
        }

        donnees.put("alertes", alertes.isEmpty() ? "Aucune alerte" : String.join(", ", alertes));

        stmt.close();
    }

    /**
     * ✅ GÉNÉRATION DE RÉPONSE INTELLIGENTE
     */
    private String genererReponseIntelligente(String question, String contexte, Map<String, String> donnees) {
        switch (contexte) {
            case "salutation":
                return genererSalutationPersonnalisee(donnees);

            case "lumiere":
                return genererReponseLumieres(donnees);

            case "consommation":
                return genererReponseEnergie(donnees);

            case "conseil":
                return genererReponseConseils(donnees);

            case "piece":
                return genererReponsePieces(donnees);

            case "etat":
                return genererReponseEtatGlobal(donnees);

            case "securite":
                return genererReponseSecurite(donnees);

            case "climatisation":
                return genererReponseClimatisation(donnees);

            case "tv":
                return genererReponseTV(donnees);

            case "mode":
                return genererReponseModes(donnees);

            case "maintenance":
                return genererReponseMaintenance(donnees);

            default:
                if (contexte.startsWith("appareil:")) {
                    String nomAppareil = contexte.split(":")[1];
                    return genererReponseAppareilSpecifique(nomAppareil, donnees);
                } else if (contexte.startsWith("piece_specifique:")) {
                    String piece = contexte.split(":")[1];
                    return genererReponsePieceSpecifique(piece, donnees);
                } else {
                    return genererReponseGenerale(question, donnees);
                }
        }
    }

    /**
     * ✅ SALUTATION PERSONNALISÉE (CORRIGÉE)
     */
    private String genererSalutationPersonnalisee(Map<String, String> donnees) {
        String moment = donnees.get("moment");
        String salutation = switch (moment) {
            case "matin" -> "🌅 Bonjour";
            case "après-midi" -> "🌤️ Bon après-midi";
            case "soir" -> "🌙 Bonsoir";
            case "nuit" -> "🌌 Bonsoir";
            default -> "👋 Bonjour";
        };

        return String.format(
                "%s ! Je suis votre assistant domotique intelligent.\n\n" +
                        "🏠 **Votre maison en un coup d'œil**\n" +
                        "• Mode : %s\n" +
                        "• Pièces : %s équipées\n" +
                        "• Appareils : %s/%s actifs\n" +
                        "• Consommation : %s kWh (%s)\n\n" +
                        "💡 **Je peux vous aider avec :**\n" +
                        "• L'état des appareils par pièce\n" +
                        "• La consommation énergétique\n" +
                        "• Les conseils d'économie\n" +
                        "• La sécurité de votre maison\n\n" +
                        "📝 Posez-moi une question spécifique !",
                salutation,
                donnees.get("mode"),
                donnees.get("nb_pieces"),
                donnees.get("appareils_actifs"),
                donnees.get("appareils_total"),
                donnees.get("consommation"),
                donnees.get("niveau_conso")
        );
    }

    /**
     * ✅ RÉPONSE LUMIÈRES (CORRIGÉE - sans bug d'affichage)
     */
    private String genererReponseLumieres(Map<String, String> donnees) {
        int total = Integer.parseInt(donnees.getOrDefault("lumieres_total", "0"));
        int actives = Integer.parseInt(donnees.getOrDefault("lumieres_actives", "0"));

        if (total == 0) {
            return "💡 **LUMIÈRES**\n" + SEPARATOR + "\n\n" +
                    "Aucune lumière configurée dans votre maison.\n\n" +
                    "💡 Pour ajouter des lumières, utilisez le menu 'Ajouter un appareil'.";
        }

        StringBuilder details = new StringBuilder();

        try {
            String sql = """
                SELECT nom, piece, etat, consommation
                FROM appareils 
                WHERE type LIKE '%LUMIERE%' OR type LIKE '%LUMIÈRE%' OR type LIKE '%LIGHT%'
                ORDER BY 
                    CASE WHEN etat LIKE '%ALLUM%' OR etat LIKE '%ON%' THEN 0 ELSE 1 END,
                    piece, nom
            """;

            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);

            int i = 1;
            while (rs.next()) {
                String etat = rs.getString("etat");
                boolean active = etat != null && (etat.contains("ALLUM") || etat.contains("ON"));

                details.append(active ? "💡 " : "🔴 ")
                        .append(i).append(". ").append(rs.getString("nom"))
                        .append(" (").append(rs.getString("piece")).append(")\n")
                        .append("   ⚡ ").append(rs.getDouble("consommation")).append("W\n\n");
                i++;
            }

            stmt.close();

        } catch (SQLException e) {
            details.append("❌ Impossible de charger les détails.\n");
        }

        String stats = String.format("%d/%d allumées", actives, total);
        if (total > 0) {
            double pourcentage = (actives * 100.0) / total;
            stats += String.format(" (%.0f%%)", pourcentage);
        }

        return String.format(
                "💡 **LUMIÈRES INTELLIGENTES**\n" + SEPARATOR + "\n\n" +
                        "%s" +
                        "📊 **Statistiques** : %s • %s\n\n" +
                        "💡 **Conseils d'optimisation** :\n" +
                        "• Utilisez la lumière naturelle en journée\n" +
                        "• Baissez la luminosité à 70% pour économiser\n" +
                        "• Activez la détection de présence\n" +
                        "• Programmez l'extinction automatique",
                details.toString(), stats, donnees.getOrDefault("conso_lumieres", "0W")
        );
    }

    /**
     * ✅ RÉPONSE CONSOMMATION (CORRIGÉE)
     */
    private String genererReponseEnergie(Map<String, String> donnees) {
        double consoKwh = Double.parseDouble(donnees.getOrDefault("consommation", "0"));
        int total = Integer.parseInt(donnees.getOrDefault("appareils_total", "0"));
        int actifs = Integer.parseInt(donnees.getOrDefault("appareils_actifs", "0"));

        // Calculer la consommation par type
        StringBuilder consoParType = new StringBuilder();

        try {
            String sql = """
                SELECT 
                    CASE 
                        WHEN type LIKE '%LUMIERE%' OR type LIKE '%LUMIÈRE%' THEN 'Lumières'
                        WHEN type LIKE '%CLIM%' OR type LIKE '%CHAUFFAGE%' THEN 'Climatisation'
                        WHEN type LIKE '%TV%' OR type LIKE '%TÉLÉ%' THEN 'TV'
                        WHEN type LIKE '%CAMERA%' THEN 'Sécurité'
                        ELSE 'Autres'
                    END as categorie,
                    SUM(CASE WHEN etat LIKE '%ALLUM%' OR etat LIKE '%ON%' THEN consommation ELSE 0 END) as conso
                FROM appareils 
                GROUP BY categorie
                HAVING conso > 0
                ORDER BY conso DESC
            """;

            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);

            while (rs.next()) {
                double conso = rs.getDouble("conso");
                consoParType.append("• ")
                        .append(rs.getString("categorie"))
                        .append(" : ")
                        .append(String.format("%.0fW", conso))
                        .append("\n");
            }

            stmt.close();

        } catch (SQLException e) {
            consoParType.append("• Données temporairement indisponibles\n");
        }

        String niveau = donnees.get("niveau_conso");
        String analyse = "";

        if (consoKwh > 2.0) {
            analyse = "⚠️ **Élevée** : Activez le mode Économie";
        } else if (consoKwh > 1.0) {
            analyse = "✅ **Modérée** : Bonne gestion";
        } else {
            analyse = "🌟 **Optimale** : Excellente gestion !";
        }

        // Calcul des économies potentielles
        double economiePotentielle = consoKwh * 0.25; // 25% d'économie potentielle
        double coutMensuel = consoKwh * 24 * 30 * 0.15 / 1000; // Estimation coût

        return String.format(
                "⚡ **ANALYSE ÉNERGÉTIQUE**\n" + SEPARATOR + "\n\n" +
                        "📊 **Consommation actuelle**\n" +
                        "• Instantanée : %.2f kWh\n" +
                        "• Appareils : %d/%d actifs (%.0f%%)\n" +
                        "• Niveau : %s\n\n" +
                        "📈 **Répartition par catégorie**\n%s\n" +
                        "💰 **Impact financier**\n" +
                        "• Coût estimé : %.2f€/mois\n" +
                        "• Économie potentielle : %.2f€/mois\n\n" +
                        "💡 **Stratégies d'économie**\n" +
                        "1. Activez le mode Économie (-25%%)\n" +
                        "2. Programmez l'extinction nocturne\n" +
                        "3. Utilisez des programmations intelligentes\n" +
                        "4. Vérifiez les appareils en veille",
                consoKwh, actifs, total, total > 0 ? (actifs * 100.0 / total) : 0,
                analyse, consoParType.toString(),
                coutMensuel, economiePotentielle * 24 * 30 * 0.15 / 1000
        );
    }

    /**
     * ✅ RÉPONSE CONSEILS (CORRIGÉE)
     */
    private String genererReponseConseils(Map<String, String> donnees) {
        int heure = LocalDateTime.now().getHour();
        double conso = Double.parseDouble(donnees.getOrDefault("consommation", "0"));
        String mode = donnees.get("mode");

        List<String> conseils = new ArrayList<>();

        // Conseils basés sur l'heure
        if (heure >= 22 || heure <= 6) {
            conseils.add("🌙 **Mode Nuit** : Activez-le pour économiser pendant le sommeil");
            conseils.add("💡 **Extinction auto** : Programmez l'extinction des lumières");
        } else if (heure >= 9 && heure <= 17) {
            conseils.add("☀️ **Lumière naturelle** : Éteignez les lampes en journée");
            conseils.add("💰 **Mode Économie** : Idéal pendant les heures creuses");
        }

        // Conseils basés sur la consommation
        if (conso > 1.5) {
            conseils.add("⚡ **Consommation élevée** : Vérifiez les gros appareils");
        }

        // Conseils basés sur le mode
        if (!mode.equals("ECONOMIE") && conso > 1.0) {
            conseils.add("🎛️ **Mode Économie** : Activez-le pour réduire de 25%");
        }

        // Conseils généraux
        conseils.add("📱 **Programmation** : Utilisez les programmations automatiques");
        conseils.add("🔋 **Maintenance** : Surveillez la durée de vie des appareils");

        // Limiter à 6 conseils
        List<String> conseilsSelectionnes = conseils.stream().limit(6).collect(Collectors.toList());

        StringBuilder listeConseils = new StringBuilder();
        for (int i = 0; i < conseilsSelectionnes.size(); i++) {
            listeConseils.append(i + 1).append(". ").append(conseilsSelectionnes.get(i)).append("\n");
        }

        double economiePotentielle = conso * 0.20; // 20% d'économie

        return String.format(
                "💡 **CONSEILS PERSONNALISÉS**\n" + SEPARATOR + "\n\n" +
                        "📊 **Votre situation** : Mode %s • %dh • %s kWh\n\n" +
                        "🎯 **CONSEILS PRIORITAIRES**\n%s\n" +
                        "📈 **IMPACT ESTIMÉ**\n" +
                        "• Économie potentielle : %.2f kWh/jour\n" +
                        "• Économies annuelles : ~%.0f€\n\n" +
                        "🚀 **ACTION IMMÉDIATE**\n" +
                        "Activez le mode Économie dès maintenant !",
                mode, heure, donnees.get("consommation"),
                listeConseils.toString(),
                economiePotentielle, economiePotentielle * 365 * 0.15
        );
    }

    /**
     * ✅ RÉPONSE PIÈCES (CORRIGÉE)
     */
    private String genererReponsePieces(Map<String, String> donnees) {
        StringBuilder liste = new StringBuilder();

        try {
            String sql = """
                SELECT piece, 
                       COUNT(*) as nb_appareils,
                       SUM(CASE WHEN etat LIKE '%ALLUM%' OR etat LIKE '%ON%' THEN 1 ELSE 0 END) as actifs
                FROM appareils 
                GROUP BY piece
                ORDER BY piece
            """;

            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);

            while (rs.next()) {
                String piece = rs.getString("piece");
                int nbApp = rs.getInt("nb_appareils");
                int actifs = rs.getInt("actifs");

                liste.append("🏠 **").append(capitalize(piece)).append("**\n")
                        .append("   • Appareils : ").append(nbApp).append(" (").append(actifs).append(" actifs)\n\n");            }

            stmt.close();

            if (liste.length() == 0) {
                return "🏠 **PIÈCES**\n" + SEPARATOR + "\n\n" +
                        "Aucune pièce avec appareils configurés.\n";
            }

        } catch (SQLException e) {
            return "❌ Impossible de charger les pièces.";
        }

        return "🏠 **PIÈCES DE LA MAISON**\n" + SEPARATOR + "\n\n" + liste.toString();
    }

    /**
     * ✅ RÉPONSE GÉNÉRALE (CORRIGÉE)
     */
    private String genererReponseGenerale(String question, Map<String, String> donnees) {
        return "🤖 **ASSISTANT DOMOTIQUE**\n" + SEPARATOR + "\n\n" +
                "Je ne comprends pas exactement votre demande : \"" + question + "\"\n\n" +
                "💡 **Pour votre maison actuelle :**\n" +
                "• Mode : " + donnees.get("mode") + "\n" +
                "• Appareils : " + donnees.get("appareils_actifs") + "/" + donnees.get("appareils_total") + " actifs\n" +
                "• Consommation : " + donnees.get("consommation") + " kWh\n" +
                "• Alertes : " + donnees.getOrDefault("alertes", "Aucune") + "\n\n" +
                "🎯 **Essayez plutôt :**\n" +
                "• \"Bonjour\" - Pour démarrer\n" +
                "• \"Lumières\" - État des éclairages\n" +
                "• \"Consommation\" - Analyse énergétique\n" +
                "• \"Pièces\" - Appareils par pièce\n" +
                "• \"Conseils\" - Recommandations personnalisées";
    }

    // ========== MÉTHODES COMPLÉMENTAIRES ==========

    private String genererReponseEtatGlobal(Map<String, String> donnees) {
        String mode = donnees.get("mode");
        int total = Integer.parseInt(donnees.getOrDefault("appareils_total", "0"));
        int actifs = Integer.parseInt(donnees.getOrDefault("appareils_actifs", "0"));
        double conso = Double.parseDouble(donnees.getOrDefault("consommation", "0"));
        String alertes = donnees.getOrDefault("alertes", "Aucune");

        // Calculer un score de santé
        double score = 100;
        if (conso > 2.0) score -= 20;
        if (alertes.contains("Porte")) score -= 15;

        String sante = score >= 80 ? "✅ Excellente" : score >= 60 ? "⚠️ Bonne" : "🔴 À améliorer";

        return String.format(
                "🏠 **ÉTAT GÉNÉRAL DE LA MAISON**\n" + SEPARATOR + "\n\n" +
                        "📊 **SANTÉ GLOBALE** : %s (%.0f/100)\n\n" +
                        "📈 **INDICATEURS CLÉS**\n" +
                        "• Mode : %s\n" +
                        "• Appareils : %d/%d actifs (%.0f%%)\n" +
                        "• Consommation : %.2f kWh\n" +
                        "• Alertes : %s\n\n" +
                        "🎯 **RECOMMANDATION PRIORITAIRE**\n%s",
                sante, score,
                mode, actifs, total, total > 0 ? (actifs * 100.0 / total) : 0,
                conso, alertes,
                getRecommendationPrioritaire(conso, actifs, total, mode)
        );
    }

    private String genererReponseSecurite(Map<String, String> donnees) {
        return "🔒 **SÉCURITÉ**\n" + SEPARATOR + "\n\n" +
                "Fonctionnalité sécurité en cours de développement...\n\n" +
                "💡 Pour l'instant, vérifiez vos portes et caméras manuellement.";
    }

    private String genererReponseClimatisation(Map<String, String> donnees) {
        return "❄️ **CLIMATISATION**\n" + SEPARATOR + "\n\n" +
                "Fonctionnalité climatisation en cours de développement...\n\n" +
                "💡 Conseil : Réglez à 21°C pour un confort optimal.";
    }

    private String genererReponseTV(Map<String, String> donnees) {
        return "📺 **TÉLÉVISIONS**\n" + SEPARATOR + "\n\n" +
                "Fonctionnalité TV en cours de développement...\n\n" +
                "💡 Conseil : Éteignez complètement les TV la nuit.";
    }

    private String genererReponseModes(Map<String, String> donnees) {
        return "🎛️ **MODES**\n" + SEPARATOR + "\n\n" +
                "Mode actuel : " + donnees.get("mode") + "\n\n" +
                "💡 Pour changer de mode, utilisez le tableau de bord.";
    }

    private String genererReponseMaintenance(Map<String, String> donnees) {
        return "🔧 **MAINTENANCE**\n" + SEPARATOR + "\n\n" +
                "Fonctionnalité maintenance en cours de développement...\n\n" +
                "💡 Vérifiez régulièrement vos appareils.";
    }

    private String genererReponseAppareilSpecifique(String nomAppareil, Map<String, String> donnees) {
        try {
            String sql = """
                SELECT nom, type, piece, etat, consommation
                FROM appareils 
                WHERE LOWER(nom) LIKE ?
                LIMIT 1
            """;

            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, "%" + nomAppareil + "%");
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                String nom = rs.getString("nom");
                String type = rs.getString("type");
                String piece = rs.getString("piece");
                String etat = rs.getString("etat");
                boolean actif = etat != null && (etat.contains("ALLUM") || etat.contains("ON") || etat.contains("ACTIF"));
                double conso = rs.getDouble("consommation");

                return String.format(
                        "⚙️ **%s**\n" + SEPARATOR + "\n\n" +
                                "📍 Pièce : %s\n" +
                                "🔌 Type : %s\n" +
                                "⚡ État : %s\n" +
                                "💡 Consommation : %.0fW\n\n" +
                                "💡 **Recommandations** :\n%s",
                        nom.toUpperCase(), piece, type,
                        actif ? "✅ Actif" : "🔴 Inactif",
                        conso,
                        getConseilsAppareil(type, actif, conso)
                );
            }

            pstmt.close();

        } catch (SQLException e) {
            // Ignorer
        }

        return "❌ Appareil \"" + nomAppareil + "\" non trouvé.";
    }

    private String genererReponsePieceSpecifique(String piece, Map<String, String> donnees) {
        try {
            String sql = """
                SELECT nom, type, etat, consommation
                FROM appareils 
                WHERE LOWER(piece) LIKE ?
                ORDER BY type, nom
            """;

            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, "%" + piece + "%");
            ResultSet rs = pstmt.executeQuery();

            StringBuilder details = new StringBuilder();
            int total = 0, actifs = 0;
            double consoTotale = 0;

            while (rs.next()) {
                total++;
                String etat = rs.getString("etat");
                boolean actif = etat != null && (etat.contains("ALLUM") || etat.contains("ON") || etat.contains("ACTIF"));
                if (actif) {
                    actifs++;
                    consoTotale += rs.getDouble("consommation");
                }

                details.append(actif ? "✅ " : "🔴 ")
                        .append(getEmoji(rs.getString("type")))
                        .append(" ").append(rs.getString("nom"))
                        .append(" (").append(rs.getString("type")).append(")\n")
                        .append("   ⚡ ").append(rs.getDouble("consommation")).append("W\n\n");
            }

            if (total == 0) {
                return "🏠 **" + capitalize(piece) + "**\n" + SEPARATOR + "\n\n" +
                        "Aucun appareil dans cette pièce.";
            }

            return String.format(
                    "🏠 **%s**\n" + SEPARATOR + "\n\n" +
                            "%s" +
                            "📊 **Statistiques** : %d appareils • %d actifs • %.0fW",
                    capitalize(piece), details.toString(), total, actifs, consoTotale
            );

        } catch (SQLException e) {
            return "❌ Impossible d'accéder aux informations de la pièce.";
        }
    }

    // ========== MÉTHODES UTILITAIRES ==========

    private String getMomentJournee(int heure) {
        if (heure >= 5 && heure < 12) return "matin";
        if (heure >= 12 && heure < 18) return "après-midi";
        if (heure >= 18 && heure < 22) return "soir";
        return "nuit";
    }

    private String getNiveauConsommation(double consoW) {
        if (consoW < 500) return "✅ Faible";
        if (consoW < 1500) return "⚠️ Modérée";
        return "🔴 Élevée";
    }

    private String getEmoji(String type) {
        if (type == null) return "⚙️";
        String t = type.toUpperCase();
        if (t.contains("LUMIERE") || t.contains("LUMIÈRE")) return "💡";
        if (t.contains("CLIM") || t.contains("CHAUFFAGE")) return "❄️";
        if (t.contains("TV") || t.contains("TÉLÉ")) return "📺";
        if (t.contains("CAMERA") || t.contains("CAMÉRA")) return "📷";
        if (t.contains("PORTE")) return "🚪";
        if (t.contains("PRISE")) return "🔌";
        return "⚙️";
    }

    private String capitalize(String str) {
        if (str == null || str.isEmpty()) return str;
        return str.substring(0, 1).toUpperCase() + str.substring(1).toLowerCase();
    }

    private String getRecommendationPrioritaire(double conso, int actifs, int total, String mode) {
        if (conso > 2.0) {
            return "🔴 **Priorité 1** : Réduire la consommation. Activez le mode ÉCONOMIE.";
        } else if (actifs > total * 0.7) {
            return "⚠️ **Priorité 2** : Trop d'appareils actifs. Éteignez les non essentiels.";
        } else if (!mode.equals("ECONOMIE") && conso > 1.0) {
            return "💰 **Priorité 3** : Passez en mode ÉCONOMIE pour optimiser.";
        } else {
            return "✅ **Maintenance** : Tout va bien. Continuez ainsi !";
        }
    }

    private String getConseilsAppareil(String type, boolean actif, double conso) {
        List<String> conseils = new ArrayList<>();

        if (type.contains("LUMIERE")) {
            conseils.add("• Utilisez la lumière naturelle en journée");
            if (actif && conso > 50) {
                conseils.add("• Cette lampe consomme beaucoup, baissez la luminosité");
            }
        } else if (type.contains("CLIM")) {
            conseils.add("• Réglez à 21-22°C pour un confort optimal");
            conseils.add("• Baissez de 1°C la nuit pour économiser 7%");
        }

        if (!actif && conso > 10) {
            conseils.add("• Appareil éteint mais consommant, débranchez-le");
        }

        return conseils.isEmpty() ? "Aucun conseil spécifique." : String.join("\n", conseils);
    }

    // ========== MÉTHODES D'APPRENTISSAGE ==========

    public void apprendreNouvelleReponse(String question, String reponse, String type) {
        try {
            PreparedStatement pstmt = conn.prepareStatement(
                    "INSERT INTO chatbot_intelligence (pattern_question, type_reponse, template_reponse) VALUES (?, ?, ?)"
            );
            pstmt.setString(1, question.toLowerCase());
            pstmt.setString(2, type);
            pstmt.setString(3, reponse);
            pstmt.executeUpdate();

            System.out.println("🧠 Nouvelle connaissance apprise : " + question);

        } catch (SQLException e) {
            System.err.println("❌ Erreur apprentissage: " + e.getMessage());
        }
    }

    public List<String> getHistoriqueConversations() {
        return new ArrayList<>(historiqueConversations.keySet());
    }

    public void evaluerSatisfaction(String question, boolean satisfait) {
        System.out.println("📊 Satisfaction pour \"" + question + "\" : " +
                (satisfait ? "✅ Satisfait" : "❌ Insatisfait"));
    }
}