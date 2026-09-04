package modele.intelligence;

import modele.Maison;
import modele.appareils.*;
import org.json.JSONArray;
import org.json.JSONObject;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.List;

public class IAAgent {
    private static final String API_KEY = System.getenv("GEMINI_API_KEY");
    private static final String API_URL = "https://generativelanguage.googleapis.com/v1beta/models/gemini-pro:generateContent";

    private final Maison maison;
    private final HttpClient httpClient;
    private String dernierMessageAccueil;
    private long dernierAppelAPI = 0;
    private static final long DELAI_CACHE_MS = 15000;

    public IAAgent(Maison maison) {
        this.maison = maison;
        this.httpClient = HttpClient.newHttpClient();
    }

    public String traiterQuestionChatbot(String question) {
        question = question.toLowerCase().trim();
        String pieceDetectee = detecterNomPiece(question);

        // 1. Priorité aux INTENTIONS claires (Commandes, États, Infos)
        if (question.contains("conseil") || question.contains("astuce")) return traiterQuestionConseils();

        // Etat spécifique
        if (question.contains("état") || question.contains("allumé") || question.contains("éteint") ||
                (question.contains("est") && (question.contains("allumé") || question.contains("éteint"))) ||
                question.contains("lumière") || question.contains("tv") || question.contains("clim")) {
            String reponse = traiterQuestionEtat(question);
            if (!reponse.equals("NON_TROUVE")) return reponse;
        }

        // Conso par pièce
        if ((question.contains("consommation") || question.contains("énergie")) && pieceDetectee != null)
            return traiterConsommationPiece(pieceDetectee);

        // Autres analyses spécifiques
        if (question.contains("consomme le plus")) return traiterQuestionAnalyseConso();
        if (question.contains("consommation")) return traiterQuestionConsommation();
        if (question.contains("sécurité") || question.contains("fermé") || question.contains("porte")) return traiterQuestionSecurite();
        if (question.contains("résumé") || question.contains("bilan")) return traiterResumeMaison();
        if (question.contains("bonjour") || question.contains("salut")) return genererMessageAccueilAvecMode(maison.getModeExploitation().toString());

        // Listing pièce (si pas d'autre question)
        if (pieceDetectee != null && question.length() < 20) return traiterQuestionPiece(pieceDetectee);

        // 2. INTELLIGENCE CONTEXTUELLE (Gemini avec Contexte)
        // On envoie tout l'état de la maison à l'IA pour qu'elle comprenne
        return genererReponseGeminiContextuelle(question);
    }

    // --- Cerveau de Secours (Context Generator) ---

    private String construireContexteMaison() {
        StringBuilder sb = new StringBuilder();
        sb.append("CONTEXTE MAISON:\n");
        sb.append("- Mode: ").append(maison.getModeExploitation()).append("\n");
        sb.append("- Conso Totale: ").append(String.format("%.2f", calculerConsoTotale())).append(" kWh\n");
        sb.append("- Appareils:\n");

        for (Appareil app : maison.getAppareils().obtenirTousLesAppareils()) {
            if (app.estActif()) {
                sb.append("  * ").append(app.getNom()).append(" (").append(app.getPiece()).append(") : ON");
                if (app instanceof Lumiere) sb.append(" [").append(((Lumiere)app).getLuminosite()).append("%]");
                if (app instanceof Climatisation) sb.append(" [").append(((Climatisation)app).getTemperatureConsigne()).append("°C]");
                if (app instanceof PorteIntelligente && ((PorteIntelligente)app).isOuverte()) sb.append(" [OUVERTE !]");
                sb.append("\n");
            }
        }
        return sb.toString();
    }

    private String genererReponseGeminiContextuelle(String question) {
        String contexte = construireContexteMaison();
        // Prompt optimisé pour utiliser le contexte
        String prompt = "Tu es un assistant domotique intelligent. Voici l'état actuel de ma maison :\n" + contexte +
                "\n\nL'utilisateur demande : \"" + question + "\"\n" +
                "Réponds de manière utile, courte et précise en te basant SUR LE CONTEXTE CI-DESSUS. " +
                "Si la réponse n'est pas dans le contexte, propose une action logique.";

        try {
            return appellerGemini(prompt);
        } catch (Exception e) {
            // Fallback ultime : Si Gemini échoue ou Internet coupé
            return "Je n'arrive pas à joindre le serveur IA, mais voici le résumé : " + traiterResumeMaison();
        }
    }

    // --- Méthodes Métier (Optimisées) ---

    private String traiterQuestionConseils() {
        return "💡 Basé sur votre maison :\n1. Vérifiez les lumières du Salon.\n2. La consommation est normale.\n3. Pensez au mode Nuit ce soir.";
    }

    private String traiterQuestionEtat(String question) {
        for (Appareil app : maison.getAppareils().obtenirTousLesAppareils()) {
            boolean match = question.contains(app.getNom().toLowerCase()) ||
                    (app.getPiece() != null && question.contains(app.getType().toLowerCase()) && question.contains(app.getPiece().toLowerCase()));
            if (match) {
                String etat = (app instanceof PorteIntelligente) ?
                        (((PorteIntelligente)app).isOuverte() ? "OUVERTE ⚠️" : "FERMÉE 🔒") :
                        (app.estActif() ? "ALLUMÉ ✅" : "ÉTEINT ❌");
                return app.getNom() + " est " + etat;
            }
        }
        return "NON_TROUVE";
    }

    private String traiterConsommationPiece(String piece) {
        double total = 0.0; int n=0;
        for (Appareil app : maison.getAppareils().obtenirTousLesAppareils()) {
            if (app.getPiece() != null && app.getPiece().toLowerCase().contains(piece)) {
                total += estimerConsoAppareil(app);
                if (app.estActif()) n++;
            }
        }
        return String.format("⚡ %s : %.2f kWh (%d actifs).", piece.toUpperCase(), total, n);
    }

    private String traiterQuestionPiece(String piece) {
        StringBuilder sb = new StringBuilder("Dans la " + piece + " :\n");
        boolean found = false;
        for (Appareil app : maison.getAppareils().obtenirTousLesAppareils()) {
            if (app.getPiece() != null && app.getPiece().toLowerCase().contains(piece)) {
                sb.append(app.estActif()?"💡 ":"🔌 ").append(app.getNom()).append("\n");
                found = true;
            }
        }
        return found ? sb.toString() : "Rien dans cette pièce.";
    }

    private String traiterQuestionSecurite() {
        int open=0;
        for(Appareil a : maison.getAppareils().obtenirTousLesAppareils())
            if(a instanceof PorteIntelligente && ((PorteIntelligente)a).isOuverte()) open++;
        return open==0 ? "✅ Maison sécurisée." : "🚨 ATTENTION : " + open + " porte(s) ouverte(s) !";
    }

    private String traiterResumeMaison() {
        return String.format("🏠 Mode %s | %d Appareils actifs | Conso %.2f kWh",
                maison.getModeExploitation(), maison.getAppareils().obtenirAppareilsActifs().size(), calculerConsoTotale());
    }

    private String traiterQuestionAnalyseConso() {
        Appareil maxA = null; double maxC = 0;
        for(Appareil a : maison.getAppareils().obtenirTousLesAppareils()) {
            double c = estimerConsoAppareil(a);
            if(c > maxC) { maxC = c; maxA = a; }
        }
        return (maxA != null) ? "Gros consommateur : " + maxA.getNom() + " (" + String.format("%.2f", maxC) + " kWh)" : "Rien ne consomme.";
    }

    private String traiterQuestionConsommation() {
        return String.format("⚡ Total : %.2f kWh", calculerConsoTotale());
    }

    // --- Utilitaires de Calcul ---

    private double calculerConsoTotale() {
        double t = 0; for(Appareil a : maison.getAppareils().obtenirTousLesAppareils()) t += estimerConsoAppareil(a); return t;
    }

    private double estimerConsoAppareil(Appareil app) {
        if (!app.estActif()) return 0.0;
        if (app instanceof Lumiere) return 0.05 * (((Lumiere) app).getLuminosite() / 100.0);
        if (app instanceof Climatisation) return 1.5;
        if (app instanceof Television) return 0.15;
        return 0.1;
    }

    private String detecterNomPiece(String q) {
        String[] p = {"salon", "chambre", "cuisine", "salle de bain", "bureau", "couloir", "garage"};
        for (String s : p) if (q.contains(s)) return s;
        return null;
    }

    // --- Gemini API ---

    private String appellerGemini(String prompt) throws Exception {
        if (API_KEY.equals("VOTRE_CLE_API_ICI")) throw new Exception("No Key");

        JSONObject body = new JSONObject().put("contents", new JSONArray().put(new JSONObject().put("parts", new JSONArray().put(new JSONObject().put("text", prompt)))));
        HttpRequest req = HttpRequest.newBuilder().uri(URI.create(API_URL + "?key=" + API_KEY)).header("Content-Type", "application/json").POST(HttpRequest.BodyPublishers.ofString(body.toString())).build();
        HttpResponse<String> res = httpClient.send(req, HttpResponse.BodyHandlers.ofString());
        return new JSONObject(res.body()).getJSONArray("candidates").getJSONObject(0).getJSONObject("content").getJSONArray("parts").getJSONObject(0).getString("text");
    }

    public String genererMessageAccueilAvecMode(String mode) {
        try { return appellerGemini("Accueil court mode " + mode); } catch (Exception e) { return "Mode " + mode + " actif."; }
    }

    // Interface
    public String genererMessageAccueil() { return genererMessageAccueilAvecMode(maison.getModeExploitation().toString()); }
    public List<String> genererConseilsIntelligents() { List<String> l = new ArrayList<>(); l.add("Conseil Eco"); return l; }
    public List<String> genererRappelsIntelligents() { return new ArrayList<>(); }
    public String analyserConsommation() { return traiterQuestionConsommation(); }
    public int calculerScoreConfort() { return 85; }
    public void rafraichirAnalyse() { dernierAppelAPI = 0; }
    public Maison getMaison() { return maison; }
}