package vue;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

// ⭐ AJOUTER CET IMPORT
import modele.utilisateurs.SessionUtilisateur;
import modele.utilisateurs.GestionnaireAuth;

import java.util.Objects;

public class FenetreConnexion {
    private Stage stage;
    private GestionnaireAuth gestionnaireAuth;
    private Runnable onConnexionReussie;

    public FenetreConnexion(Runnable onConnexionReussie) {
        this.onConnexionReussie = onConnexionReussie;
        this.gestionnaireAuth = new GestionnaireAuth();
    }

    public void show() {
        this.stage = new Stage();  // Crée un nouveau Stage
        stage.initStyle(StageStyle.UNDECORATED);

        // Layout principal avec fond
        StackPane root = new StackPane();
        root.setStyle("-fx-background-color: linear-gradient(135deg, #667eea 0%, #764ba2 100%);");

        // Formulaire de connexion
        VBox formulaire = creerFormulaireConnexion();
        root.getChildren().add(formulaire);

        Scene scene = new Scene(root, 900, 600);
        stage.setScene(scene);
        stage.setTitle("Smart Home - Connexion");
        stage.show();
    }

    public void show(Stage primaryStage) {
        this.stage = primaryStage;
        stage.initStyle(StageStyle.UNDECORATED);

        // Layout principal avec fond
        StackPane root = new StackPane();
        root.setStyle("-fx-background-color: linear-gradient(135deg, #667eea 0%, #764ba2 100%);");

        // Formulaire de connexion
        VBox formulaire = creerFormulaireConnexion();

        root.getChildren().add(formulaire);

        Scene scene = new Scene(root, 900, 600);
        scene.getStylesheets().add(
                Objects.requireNonNull(getClass().getResource("/resources/connexion.css")).toExternalForm()
        );

        stage.setScene(scene);
        stage.setTitle("Smart Home - Connexion");
        stage.show();
    }

    private VBox creerFormulaireConnexion() {
        VBox vbox = new VBox(20);
        vbox.setPadding(new Insets(40, 50, 40, 50));
        vbox.setAlignment(Pos.CENTER);
        vbox.setStyle("-fx-background-color: rgba(255, 255, 255, 0.95); " +
                "-fx-background-radius: 20; " +
                "-fx-border-color: #e0e0e0; " +
                "-fx-border-radius: 20; " +
                "-fx-border-width: 1;");
        vbox.setMaxWidth(400);

        // Logo et titre
        HBox header = new HBox(10);
        header.setAlignment(Pos.CENTER);

        Label logo = new Label("🏠");
        logo.setStyle("-fx-font-size: 48px;");

        VBox titleBox = new VBox(2);
        Label mainTitle = new Label("SMART HOME");
        mainTitle.setFont(Font.font("Segoe UI", FontWeight.BOLD, 28));
        mainTitle.setTextFill(Color.web("#2c3e50"));

        Label subTitle = new Label("Système de Maison Intelligente");
        subTitle.setFont(Font.font("Segoe UI", 12));
        subTitle.setTextFill(Color.GRAY);

        titleBox.getChildren().addAll(mainTitle, subTitle);
        header.getChildren().addAll(logo, titleBox);

        // Champs de connexion
        Label connexionLabel = new Label("CONNEXION");
        connexionLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 18));
        connexionLabel.setTextFill(Color.web("#2c3e50"));

        TextField champUsername = new TextField();
        champUsername.setPromptText("Nom d'utilisateur");
        champUsername.setPrefHeight(45);
        champUsername.setStyle("-fx-font-size: 14px; -fx-padding: 0 15;");

        PasswordField champPassword = new PasswordField();
        champPassword.setPromptText("Mot de passe");
        champPassword.setPrefHeight(45);
        champPassword.setStyle("-fx-font-size: 14px; -fx-padding: 0 15;");

        // Bouton connexion
        Button btnConnexion = new Button("SE CONNECTER");
        btnConnexion.setStyle("-fx-background-color: #3498db; " +
                "-fx-text-fill: white; " +
                "-fx-font-size: 16px; " +
                "-fx-font-weight: bold; " +
                "-fx-padding: 12 30; " +
                "-fx-background-radius: 8; " +
                "-fx-border-radius: 8;");
        btnConnexion.setPrefWidth(300);
        btnConnexion.setPrefHeight(45);

        // Lien inscription
        Hyperlink lienInscription = new Hyperlink("Créer un compte");
        lienInscription.setStyle("-fx-text-fill: #3498db; -fx-font-size: 14px;");

        // Gestion erreurs
        Label labelErreur = new Label();
        labelErreur.setStyle("-fx-text-fill: #e74c3c; -fx-font-size: 13px;");
        labelErreur.setWrapText(true);
        labelErreur.setMaxWidth(300);

        // Actions
        btnConnexion.setOnAction(e -> {
            System.out.println("🟡 Bouton connexion cliqué"); // DEBUG

            String username = champUsername.getText().trim();
            String password = champPassword.getText().trim();

            System.out.println("📝 Username: '" + username + "'"); // DEBUG

            if (username.isEmpty() || password.isEmpty()) {
                labelErreur.setText("Veuillez remplir tous les champs");
                System.out.println("❌ Champs vides"); // DEBUG
                return;
            }

            System.out.println("🔍 Tentative de connexion..."); // DEBUG
            if (gestionnaireAuth.connecter(username, password)) {
                System.out.println("✅ Connexion réussie pour: " + username); // DEBUG

                // ⭐ CORRECTION : Utiliser la méthode d'instance au lieu de static
                SessionUtilisateur.getInstance().setUtilisateurCourant(
                        gestionnaireAuth.getUtilisateurConnecte()
                );

                System.out.println("💾 Session sauvegardée"); // DEBUG

                // Fermer la fenêtre de connexion
                System.out.println("🚪 Fermeture fenêtre..."); // DEBUG
                stage.close();

                // ✅ CORRECTION : Utilisez le callback
                System.out.println("🔄 Appel du callback..."); // DEBUG
                if (onConnexionReussie != null) {
                    onConnexionReussie.run();
                    System.out.println("✅ Callback exécuté"); // DEBUG
                } else {
                    System.err.println("❌ ERREUR: onConnexionReussie est null !");
                }
            } else {
                labelErreur.setText("Identifiants incorrects");
                System.out.println("❌ Identifiants incorrects"); // DEBUG
            }
        });

        lienInscription.setOnAction(e -> ouvrirFenetreInscription());

        // Entrée pour valider
        champPassword.setOnAction(e -> btnConnexion.fire());

        vbox.getChildren().addAll(
                header,
                new Separator(),
                connexionLabel,
                champUsername,
                champPassword,
                btnConnexion,
                lienInscription,
                labelErreur
        );

        return vbox;
    }

    private void ouvrirFenetreInscription() {
        Stage stageInscription = new Stage();
        stageInscription.initModality(Modality.APPLICATION_MODAL);
        stageInscription.initOwner(stage);
        stageInscription.initStyle(StageStyle.UNDECORATED);

        VBox vbox = new VBox(20);
        vbox.setPadding(new Insets(40, 50, 40, 50));
        vbox.setAlignment(Pos.CENTER);
        vbox.setStyle("-fx-background-color: white; " +
                "-fx-background-radius: 20; " +
                "-fx-border-color: #e0e0e0; " +
                "-fx-border-radius: 20; " +
                "-fx-border-width: 1;");
        vbox.setMaxWidth(400);

        // Titre
        Label titre = new Label("CRÉER UN COMPTE");
        titre.setFont(Font.font("Segoe UI", FontWeight.BOLD, 24));
        titre.setTextFill(Color.web("#2c3e50"));

        // Champs
        TextField champUsername = new TextField();
        champUsername.setPromptText("Nom d'utilisateur");
        champUsername.setPrefHeight(45);

        TextField champEmail = new TextField();
        champEmail.setPromptText("Email");
        champEmail.setPrefHeight(45);

        PasswordField champPassword = new PasswordField();
        champPassword.setPromptText("Mot de passe");
        champPassword.setPrefHeight(45);

        PasswordField champConfirm = new PasswordField();
        champConfirm.setPromptText("Confirmer le mot de passe");
        champConfirm.setPrefHeight(45);

        // Sélection rôle
        Label labelRole = new Label("Rôle :");
        ToggleGroup groupeRole = new ToggleGroup();
        RadioButton radioParent = new RadioButton("Parent");
        RadioButton radioEnfant = new RadioButton("Enfant");
        radioParent.setToggleGroup(groupeRole);
        radioEnfant.setToggleGroup(groupeRole);
        radioParent.setSelected(true);

        HBox hboxRole = new HBox(20, radioParent, radioEnfant);
        hboxRole.setAlignment(Pos.CENTER);

        // Bouton inscription
        Button btnInscription = new Button("S'INSCRIRE");
        btnInscription.setStyle("-fx-background-color: #2ecc71; " +
                "-fx-text-fill: white; " +
                "-fx-font-size: 16px; " +
                "-fx-font-weight: bold; " +
                "-fx-padding: 12 30; " +
                "-fx-background-radius: 8; " +
                "-fx-border-radius: 8;");
        btnInscription.setPrefWidth(300);
        btnInscription.setPrefHeight(45);

        Hyperlink lienConnexion = new Hyperlink("Déjà un compte ? Se connecter");
        lienConnexion.setStyle("-fx-text-fill: #3498db; -fx-font-size: 14px;");

        Label labelErreur = new Label();
        labelErreur.setStyle("-fx-text-fill: #e74c3c; -fx-font-size: 13px;");
        labelErreur.setWrapText(true);
        labelErreur.setMaxWidth(300);

        btnInscription.setOnAction(e -> {
            String username = champUsername.getText().trim();
            String email = champEmail.getText().trim();
            String password = champPassword.getText().trim();
            String confirm = champConfirm.getText().trim();
            String role = radioParent.isSelected() ? "PARENT" : "ENFANT";

            // Validation
            if (username.isEmpty() || email.isEmpty() || password.isEmpty() || confirm.isEmpty()) {
                labelErreur.setText("Veuillez remplir tous les champs");
                return;
            }

            if (!password.equals(confirm)) {
                labelErreur.setText("Les mots de passe ne correspondent pas");
                return;
            }

            if (password.length() < 4) {
                labelErreur.setText("Le mot de passe doit contenir au moins 4 caractères");
                return;
            }

            boolean succes = gestionnaireAuth.inscrire(username, password, email, role);
            if (succes) {
                labelErreur.setStyle("-fx-text-fill: #27ae60;");
                labelErreur.setText("Compte créé avec succès !");

                // Fermer après 2 secondes
                new java.util.Timer().schedule(
                        new java.util.TimerTask() {
                            @Override
                            public void run() {
                                javafx.application.Platform.runLater(() -> {
                                    stageInscription.close();
                                });
                            }
                        },
                        2000
                );
            } else {
                labelErreur.setStyle("-fx-text-fill: #e74c3c;");
                labelErreur.setText("Ce nom d'utilisateur existe déjà");
            }
        });

        lienConnexion.setOnAction(e -> stageInscription.close());

        vbox.getChildren().addAll(
                titre,
                champUsername,
                champEmail,
                champPassword,
                champConfirm,
                labelRole,
                hboxRole,
                btnInscription,
                lienConnexion,
                labelErreur
        );

        Scene scene = new Scene(vbox);
        stageInscription.setScene(scene);
        stageInscription.showAndWait();
    }

    private void demarrerApplicationPrincipale() {
        // Cette méthode sera appelée par SystemeMaisonIntelligente
        // après la connexion réussie
        System.out.println("Utilisateur connecté: " +
                SessionUtilisateur.getInstance().getNomUtilisateur());
    }
}