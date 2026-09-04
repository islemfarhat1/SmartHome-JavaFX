package vue;

import javafx.geometry.*;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import javafx.stage.Modality;
import javafx.scene.input.KeyCode;
import javafx.scene.paint.Color;
import modele.utilisateurs.SessionUtilisateur;
import modele.utilisateurs.UtilisateurAuth; // Import ajouté
import controleur.IAController;
import dao.HistoriqueDAO;

public class FenetreConseilsIA {
    private final IAController iaController;
    private TextArea chatArea;
    private TextField inputField;
    private ScrollPane scrollPane;

    public FenetreConseilsIA(IAController iaController) {
        this.iaController = iaController;
    }

    public void afficher() {
        Stage stage = new Stage();
        stage.initModality(Modality.APPLICATION_MODAL);
        stage.setTitle("🤖 Assistant IA Domotique");

        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: linear-gradient(to bottom, #f8fafc, #e0f2fe);");

        VBox header = createHeader();
        root.setTop(header);

        VBox chatContainer = createChatArea();
        root.setCenter(chatContainer);

        VBox quickQuestionsSection = createQuickQuestionsSection();
        root.setRight(quickQuestionsSection);

        HBox inputContainer = createInputArea(stage);
        root.setBottom(inputContainer);

        Scene scene = new Scene(root, 800, 700);
        stage.setScene(scene);
        stage.show();

        afficherMessageBienvenue();
    }

    private VBox createHeader() {
        VBox header = new VBox(10);
        header.setPadding(new Insets(20));
        header.setStyle("-fx-background-color: linear-gradient(to right, #6366f1, #8b5cf6);");

        HBox titleBox = new HBox(15);
        titleBox.setAlignment(Pos.CENTER_LEFT);

        Label icon = new Label("🤖");
        icon.setStyle("-fx-font-size: 32px;");

        VBox titleText = new VBox(5);
        Label mainTitle = new Label("Assistant IA Domotique");
        mainTitle.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: white;");

        Label subtitle = new Label("Posez vos questions sur votre maison intelligente");
        subtitle.setStyle("-fx-font-size: 14px; -fx-text-fill: #e0e7ff;");

        titleText.getChildren().addAll(mainTitle, subtitle);
        titleBox.getChildren().addAll(icon, titleText);

        HBox statusBox = new HBox(10);
        statusBox.setAlignment(Pos.CENTER_LEFT);
        statusBox.setPadding(new Insets(10, 0, 0, 0));

        Circle statusDot = new Circle(6);
        statusDot.setFill(Color.LIMEGREEN);

        Label statusText = new Label("Connecté à Gemini AI • Mode: " +
                iaController.getModeMaison());
        statusText.setStyle("-fx-text-fill: #e0e7ff; -fx-font-size: 12px;");

        statusBox.getChildren().addAll(statusDot, statusText);

        header.getChildren().addAll(titleBox, statusBox);
        return header;
    }

    private VBox createChatArea() {
        VBox chatContainer = new VBox();
        chatContainer.setPadding(new Insets(10));

        chatArea = new TextArea();
        chatArea.setEditable(false);
        chatArea.setWrapText(true);
        chatArea.setStyle("-fx-control-inner-background: white; -fx-font-size: 14px; -fx-font-family: 'Segoe UI';");
        chatArea.setPrefHeight(500);

        scrollPane = new ScrollPane(chatArea);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: transparent; -fx-border-color: #cbd5e1; -fx-border-radius: 10;");

        chatContainer.getChildren().add(scrollPane);
        return chatContainer;
    }

    private VBox createQuickQuestionsSection() {
        VBox section = new VBox(15);
        section.setPadding(new Insets(20, 15, 20, 15));
        section.setPrefWidth(200);
        section.setStyle("-fx-background-color: white; -fx-border-color: #e2e8f0; -fx-border-width: 0 0 0 1;");

        Label title = new Label("💡 Questions Rapides");
        title.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #4f46e5;");

        VBox buttonsContainer = new VBox(10);

        Button btnEconomie = createQuickQuestionButton("💰 Économiser",
                "Comment puis-je économiser de l'énergie ?");

        Button btnTemperature = createQuickQuestionButton("🌡️ Température",
                "Quelle est la température optimale ?");

        Button btnModeNuit = createQuickQuestionButton("🌙 Mode Nuit",
                "Active le mode nuit");

        Button btnHistorique = createQuickQuestionButton("📜 Historique",
                "Voir mon historique");

        buttonsContainer.getChildren().addAll(
                btnEconomie, btnTemperature, btnModeNuit, btnHistorique
        );

        section.getChildren().addAll(title, buttonsContainer);
        return section;
    }

    private Button createQuickQuestionButton(String text, String question) {
        Button btn = new Button(text);
        btn.setStyle("-fx-background-color: #6366f1; " +
                "-fx-text-fill: white; " +
                "-fx-font-weight: bold; " +
                "-fx-padding: 12 15; " +
                "-fx-background-radius: 10; " +
                "-fx-cursor: hand;");
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.setAlignment(Pos.CENTER_LEFT);

        if (text.equals("📜 Historique")) {
            btn.setOnAction(e -> afficherHistorique());
        } else {
            btn.setOnAction(e -> {
                inputField.setText(question);
                envoyerQuestion();
            });
        }

        btn.setOnMouseEntered(e ->
                btn.setStyle("-fx-background-color: #4f46e5; " +
                        "-fx-text-fill: white; " +
                        "-fx-font-weight: bold; " +
                        "-fx-padding: 12 15; " +
                        "-fx-background-radius: 10; " +
                        "-fx-cursor: hand;"));

        btn.setOnMouseExited(e ->
                btn.setStyle("-fx-background-color: #6366f1; " +
                        "-fx-text-fill: white; " +
                        "-fx-font-weight: bold; " +
                        "-fx-padding: 12 15; " +
                        "-fx-background-radius: 10; " +
                        "-fx-cursor: hand;"));

        return btn;
    }

    private HBox createInputArea(Stage stage) {
        HBox inputContainer = new HBox(10);
        inputContainer.setPadding(new Insets(15));
        inputContainer.setStyle("-fx-background-color: white; -fx-border-color: #e2e8f0; -fx-border-width: 1 0 0 0;");

        inputField = new TextField();
        inputField.setPromptText("Posez votre question sur la maison intelligente...");
        inputField.setStyle("-fx-font-size: 14px; -fx-padding: 12; -fx-background-radius: 25; -fx-border-radius: 25;");
        inputField.setPrefHeight(50);
        HBox.setHgrow(inputField, Priority.ALWAYS);

        inputField.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ENTER) {
                envoyerQuestion();
            }
        });

        Button sendBtn = new Button("Envoyer");
        sendBtn.setStyle("-fx-background-color: #6366f1; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 12 25; -fx-background-radius: 25;");
        sendBtn.setOnAction(e -> envoyerQuestion());

        Button fermerBtn = new Button("Fermer");
        fermerBtn.setStyle("-fx-background-color: #6b7280; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 12 25; -fx-background-radius: 25;");
        fermerBtn.setOnAction(e -> stage.close());

        inputContainer.getChildren().addAll(inputField, sendBtn, fermerBtn);
        return inputContainer;
    }

    private void afficherMessageBienvenue() {
        String bienvenue = "🤖 **Bonjour ! Je suis votre assistant IA domotique.**\n\n" +
                "**À votre droite :**\n" +
                "→ Questions rapides pré-définies\n" +
                "→ Accès à l'historique\n\n" +
                "**Ou tapez directement vos questions :**\n" +
                "- 'Quel est l'état de la lumière du salon ?'\n" +
                "- 'Combien consomme-t-on en ce moment ?'\n" +
                "- 'Que contient la cuisine ?'\n" +
                "- 'Donne-moi des conseils pour économiser'";

        afficherMessage("assistant", bienvenue);
    }

    private void envoyerQuestion() {
        String question = inputField.getText().trim();
        if (question.isEmpty()) return;

        afficherMessage("utilisateur", question);
        inputField.clear();

        String reponse = "";

        if (question.contains("Comment puis-je économiser de l'énergie ?") ||
                question.equalsIgnoreCase("économiser")) {
            reponse = obtenirReponseEconomie();
        }
        else if (question.contains("Quelle est la température optimale ?") ||
                question.equalsIgnoreCase("température")) {
            reponse = obtenirReponseTemperature();
        }
        else if (question.contains("Active le mode nuit") ||
                question.equalsIgnoreCase("mode nuit")) {
            reponse = obtenirReponseModeNuit();
        }
        else {
            reponse = iaController.traiterQuestionChatbot(question);
        }

        afficherMessage("assistant", reponse);

        // CORRECTION ICI : Utiliser getUsername() au lieu de getNom()
        if (SessionUtilisateur.getInstance().getUtilisateurCourant() != null) {
            String nomUtilisateur = SessionUtilisateur.getInstance().getUtilisateurCourant().getUsername();
            Integer utilisateurId = HistoriqueDAO.getIdUtilisateur(nomUtilisateur);

            if (utilisateurId != null) {
                HistoriqueDAO.sauvegarderConversation(utilisateurId, question, reponse);
            } else {
                System.err.println("Erreur: ID utilisateur non trouvé pour: " + nomUtilisateur);
            }
        }
    }

    private String obtenirReponseEconomie() {
        return "💰 **Conseils pour économiser l'énergie :**\n\n" +
                "• Passez en mode ÉCONOMIE\n" +
                "• Éteignez les lumières dans les pièces vides\n" +
                "• Réglez la climatisation entre 21-22°C\n" +
                "• Utilisez le mode Nuit après 22h\n" +
                "• Désactivez les appareils en veille\n\n" +
                "**Analyse actuelle :**\n" +
                iaController.getAnalyseConsommation() + "\n\n" +
                "**Économies potentielles :** " + iaController.getScoreConfort() + "%";
    }

    private String obtenirReponseTemperature() {
        return "🌡️ **Gestion de la température :**\n\n" +
                "**Températures recommandées :**\n" +
                "• Confort : 21-22°C en hiver\n" +
                "• Économie : 19-20°C en hiver\n" +
                "• Climatisation : 24-25°C en été\n\n" +
                "**Votre score de confort actuel :** " +
                iaController.getScoreConfort() + "%\n\n" +
                "**Conseil :** " +
                (iaController.getScoreConfort() >= 80 ?
                        "Parfait ! Continuez comme ça." :
                        "Essayez d'ajuster la température de 1-2°C.");
    }

    private String obtenirReponseModeNuit() {
        return "🌙 **Mode Nuit activé !**\n\n" +
                "**Actions effectuées :**\n" +
                "✓ Baisse automatique des lumières\n" +
                "✓ Réduction de la climatisation\n" +
                "✓ Activation des détecteurs de mouvement\n" +
                "✓ Mode veille pour les appareils non essentiels\n\n" +
                "**Économies attendues :** 30-40% d'énergie\n" +
                "**Heure de désactivation :** 06h00\n\n" +
                "✅ Mode Nuit sera automatiquement désactivé demain matin.";
    }

    private void afficherHistorique() {
        // CORRECTION ICI : Utiliser getUsername() au lieu de getNom()
        if (SessionUtilisateur.getInstance().getUtilisateurCourant() != null) {
            String nomUtilisateur = SessionUtilisateur.getInstance().getUtilisateurCourant().getUsername();
            Integer utilisateurId = HistoriqueDAO.getIdUtilisateur(nomUtilisateur);

            if (utilisateurId != null) {
                java.util.List<String> conversations = HistoriqueDAO.getDernieresConversations(utilisateurId, 10);

                StringBuilder historique = new StringBuilder();
                historique.append("📜 **Historique des conversations (10 dernières) :**\n\n");

                if (conversations.isEmpty()) {
                    historique.append("Aucune conversation enregistrée.");
                } else {
                    int count = 1;
                    for (String conv : conversations) {
                        historique.append(count++).append(". ").append(conv).append("\n");
                    }
                }

                afficherMessage("assistant", historique.toString());
            } else {
                afficherMessage("assistant", "❌ Utilisateur non trouvé dans la base de données.");
            }
        } else {
            afficherMessage("assistant", "🔒 Veuillez vous connecter pour voir l'historique.");
        }
    }

    private void afficherMessage(String sender, String message) {
        String formattedMessage;

        if (sender.equals("utilisateur")) {
            formattedMessage = "\n👤 VOUS:\n" + message + "\n";
            chatArea.appendText(formattedMessage);
            chatArea.setStyle(chatArea.getStyle() + "-fx-text-fill: #1e40af;");
        } else {
            formattedMessage = "\n🤖 ASSISTANT IA:\n" + message + "\n" +
                    "─".repeat(50) + "\n";
            chatArea.appendText(formattedMessage);
            chatArea.setStyle(chatArea.getStyle() + "-fx-text-fill: #374151;");
        }

        chatArea.positionCaret(chatArea.getLength());
    }

    private static class Circle extends javafx.scene.shape.Circle {
        public Circle(double radius) {
            super(radius);
        }
    }
}