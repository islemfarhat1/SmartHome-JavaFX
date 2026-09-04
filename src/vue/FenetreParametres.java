package vue;

import controleur.MaisonControleur;
import modele.Maison;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class FenetreParametres {
    private final Maison maison;
    private final MaisonControleur maisonControleur;
    private Stage stage;

    // Variables CSS
    private final String primaryColor = "#6366f1";
    private final String primaryDark = "#4f46e5";
    private final String whiteColor = "#ffffff";
    private final String darkColor = "#0f172a";
    private final String gray600 = "#475569";
    private final String gray400 = "#94a3b8";
    private final String gray200 = "#e2e8f0";
    private final String gray50 = "#f8fafc";
    private final String borderMedium = "#e2e8f0";
    private final String successColor = "#22c55e";
    private final String warningColor = "#f59e0b";
    private final String dangerColor = "#ef4444";

    // Variables pour les factures
    private boolean factureSonedePayee = false;
    private boolean factureSTEGPayee = false;
    private LocalDate derniereFactureSonede = LocalDate.now().minusMonths(3);
    private LocalDate derniereFactureSTEG = LocalDate.now().minusMonths(3);

    // Données statiques de la famille Lassoued
    private static class MembreFamille {
        String nom;
        String prenom;
        String telephone;
        String email;
        String role;
        int age;

        public MembreFamille(String nom, String prenom, String telephone, String email, String role, int age) {
            this.nom = nom;
            this.prenom = prenom;
            this.telephone = telephone;
            this.email = email;
            this.role = role;
            this.age = age;
        }

        @Override
        public String toString() {
            return prenom + " " + nom + " - " + role + " (" + age + " ans)";
        }
    }

    private List<MembreFamille> membresFamille;

    // Adresse de la maison
    private final String adresseMaison = "Rue Abdelaziz Thaalbi,\nCité Ennaser,\nTunis, Tunisie";

    // Coordonnées du propriétaire principal
    private String proprietairePrincipalNom = "Ahmed Lassoued";
    private String proprietairePrincipalEmail = "ahmed.lassoued@example.com";
    private String proprietairePrincipalTelephone = "+216 12 345 678";

    public FenetreParametres(Maison maison, MaisonControleur maisonControleur) {
        this.maison = maison;
        this.maisonControleur = maisonControleur;
        initialiserDonneesFamille();
    }

    private void initialiserDonneesFamille() {
        membresFamille = new ArrayList<>();

        // Parents
        membresFamille.add(new MembreFamille(
                "Lassoued", "Ahmed", "+216 12 345 678",
                "ahmed.lassoued@example.com", "Père / Propriétaire", 45
        ));

        membresFamille.add(new MembreFamille(
                "Lassoued", "Asma", "+216 98 765 432",
                "asma.lassoued@example.com", "Mère", 42
        ));

        // Enfants
        membresFamille.add(new MembreFamille(
                "Lassoued", "Sami", "+216 23 456 789",
                "sami.lassoued@example.com", "Fils", 18
        ));

        membresFamille.add(new MembreFamille(
                "Lassoued", "Emna", "+216 34 567 890",
                "emna.lassoued@example.com", "Fille", 15
        ));
    }

    public void afficher() {
        stage = new Stage();
        stage.setTitle("Paramètres - Smart Home Lassoued");
        stage.setWidth(900);
        stage.setHeight(700);

        BorderPane root = new BorderPane();
        appliquerStyle(root);

        creerHeader(root);
        creerContenuPrincipal(root);
        creerFooter(root);

        var scene = new javafx.scene.Scene(root);
        stage.setScene(scene);
        stage.show();
    }

    private void appliquerStyle(BorderPane root) {
        root.setStyle("-fx-background-color: linear-gradient(135deg, #667eea 0%, #764ba2 100%); " +
                "-fx-font-family: 'Segoe UI', system-ui, sans-serif;");
    }

    private void creerHeader(BorderPane root) {
        HBox header = new HBox(15);
        header.setStyle("-fx-background-color: rgba(255, 255, 255, 0.98); " +
                "-fx-backdrop-filter: blur(20px); " +
                "-fx-effect: dropshadow(gaussian, rgba(0, 0, 0, 0.1), 25, 0, 0, 8); " +
                "-fx-border-color: rgba(255, 255, 255, 0.15); " +
                "-fx-border-width: 0 0 1px 0; " +
                "-fx-padding: 20px 30px;");
        header.setAlignment(Pos.CENTER_LEFT);

        Label icon = new Label("⚙️");
        icon.setStyle("-fx-font-size: 32px; -fx-text-fill: " + primaryColor + "; " +
                "-fx-effect: dropshadow(gaussian, " + primaryColor + "80, 10, 0, 0, 2);");

        VBox titles = new VBox(5);
        Label mainTitle = new Label("PARAMÈTRES FAMILLE LASSOUED");
        mainTitle.setStyle("-fx-font-size: 24px; -fx-font-weight: 800; -fx-text-fill: " + darkColor + "; " +
                "-fx-letter-spacing: -0.5px;");

        Label subTitle = new Label("Maison intelligente - " + adresseMaison.split("\n")[0]);
        subTitle.setStyle("-fx-font-size: 14px; -fx-text-fill: " + gray600 + "; " +
                "-fx-font-weight: 500; -fx-letter-spacing: 0.3px;");

        titles.getChildren().addAll(mainTitle, subTitle);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        // Bouton d'information de la famille
        Button btnInfoFamille = new Button("👨‍👩‍👧‍👦 Afficher la famille");
        styliserBoutonSecondaire(btnInfoFamille);
        btnInfoFamille.setOnAction(e -> afficherDetailsFamille());

        header.getChildren().addAll(icon, titles, spacer, btnInfoFamille);
        root.setTop(header);
    }

    private void styliserBoutonSecondaire(Button bouton) {
        bouton.setStyle("-fx-background-color: " + gray200 + "; " +
                "-fx-text-fill: " + gray600 + "; " +
                "-fx-background-radius: 12px; " +
                "-fx-border-radius: 12px; " +
                "-fx-padding: 10px 20px; " +
                "-fx-font-weight: 600; " +
                "-fx-font-size: 14px; " +
                "-fx-cursor: hand;");

        bouton.setOnMouseEntered(e -> {
            bouton.setStyle("-fx-background-color: " + gray400 + "; " +
                    "-fx-text-fill: white; " +
                    "-fx-background-radius: 12px; " +
                    "-fx-border-radius: 12px; " +
                    "-fx-padding: 10px 20px; " +
                    "-fx-font-weight: 600; " +
                    "-fx-font-size: 14px; " +
                    "-fx-cursor: hand;");
        });

        bouton.setOnMouseExited(e -> {
            bouton.setStyle("-fx-background-color: " + gray200 + "; " +
                    "-fx-text-fill: " + gray600 + "; " +
                    "-fx-background-radius: 12px; " +
                    "-fx-border-radius: 12px; " +
                    "-fx-padding: 10px 20px; " +
                    "-fx-font-weight: 600; " +
                    "-fx-font-size: 14px; " +
                    "-fx-cursor: hand;");
        });
    }

    private void creerContenuPrincipal(BorderPane root) {
        VBox content = new VBox(20);
        content.setPadding(new Insets(25));
        content.setStyle("-fx-background-color: transparent;");
        content.setAlignment(Pos.TOP_CENTER);

        // Section 1 : Coordonnées utilisateur principal
        VBox userSection = creerSection("👤 COORDONNÉES DU PROPRIÉTAIRE",
                "Informations de contact du propriétaire principal");

        Button btnUserInfo = new Button("📱 Voir/Mettre à jour mes coordonnées");
        styliserBoutonPrincipal(btnUserInfo);
        btnUserInfo.setOnAction(e -> ouvrirCoordonneesUtilisateur());

        userSection.getChildren().add(btnUserInfo);

        // Section 2 : Coordonnées de la maison et factures
        VBox houseSection = creerSection("🏠 MAISON & FACTURES",
                "Adresse et gestion des factures SONEDE/STEG");

        Button btnHouseInfo = new Button("💰 Gérer maison & factures");
        styliserBoutonPrincipal(btnHouseInfo);
        btnHouseInfo.setOnAction(e -> ouvrirCoordonneesMaison());

        houseSection.getChildren().add(btnHouseInfo);

        // Section 3 : Gestion des membres de la famille
        VBox familleSection = creerSection("👨‍👩‍👧‍👦 GESTION DES MEMBRES",
                "Gérer les membres de la famille et leurs accès");

        Button btnGestionFamille = new Button("👥 Gérer les membres de la famille");
        styliserBoutonPrincipal(btnGestionFamille);
        btnGestionFamille.setOnAction(e -> ouvrirGestionFamille());

        familleSection.getChildren().add(btnGestionFamille);

        content.getChildren().addAll(userSection, houseSection, familleSection);
        root.setCenter(content);
    }

    private VBox creerSection(String titre, String description) {
        VBox section = new VBox(15);
        section.setStyle("-fx-background-color: rgba(255, 255, 255, 0.95); " +
                "-fx-backdrop-filter: blur(20px); " +
                "-fx-background-radius: 20px; " +
                "-fx-effect: dropshadow(gaussian, rgba(0, 0, 0, 0.15), 25, 0, 0, 8); " +
                "-fx-border-color: rgba(255, 255, 255, 0.2); " +
                "-fx-border-width: 1px; " +
                "-fx-padding: 25px; " +
                "-fx-min-width: 400px; " +
                "-fx-alignment: center;");

        Label titleLabel = new Label(titre);
        titleLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; " +
                "-fx-text-fill: " + darkColor + "; -fx-alignment: center;");

        Label descLabel = new Label(description);
        descLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: " + gray600 + "; " +
                "-fx-alignment: center; -fx-text-alignment: center; -fx-wrap-text: true;");

        section.getChildren().addAll(titleLabel, descLabel);
        return section;
    }

    private void styliserBoutonPrincipal(Button bouton) {
        bouton.setStyle("-fx-background-color: linear-gradient(to right, " + primaryColor + ", " + primaryDark + "); " +
                "-fx-text-fill: white; " +
                "-fx-background-radius: 12px; " +
                "-fx-border-radius: 12px; " +
                "-fx-padding: 15px 30px; " +
                "-fx-font-weight: 700; " +
                "-fx-font-size: 16px; " +
                "-fx-cursor: hand; " +
                "-fx-effect: dropshadow(gaussian, rgba(99, 102, 241, 0.4), 15, 0, 2, 4); " +
                "-fx-min-width: 250px;");

        bouton.setOnMouseEntered(e -> {
            bouton.setStyle("-fx-background-color: linear-gradient(to right, " + primaryDark + ", " + primaryColor + "); " +
                    "-fx-text-fill: white; " +
                    "-fx-background-radius: 12px; " +
                    "-fx-border-radius: 12px; " +
                    "-fx-padding: 15px 30px; " +
                    "-fx-font-weight: 700; " +
                    "-fx-font-size: 16px; " +
                    "-fx-cursor: hand; " +
                    "-fx-effect: dropshadow(gaussian, rgba(99, 102, 241, 0.6), 20, 0, 4, 8); " +
                    "-fx-min-width: 250px;");
        });

        bouton.setOnMouseExited(e -> {
            bouton.setStyle("-fx-background-color: linear-gradient(to right, " + primaryColor + ", " + primaryDark + "); " +
                    "-fx-text-fill: white; " +
                    "-fx-background-radius: 12px; " +
                    "-fx-border-radius: 12px; " +
                    "-fx-padding: 15px 30px; " +
                    "-fx-font-weight: 700; " +
                    "-fx-font-size: 16px; " +
                    "-fx-cursor: hand; " +
                    "-fx-effect: dropshadow(gaussian, rgba(99, 102, 241, 0.4), 15, 0, 2, 4); " +
                    "-fx-min-width: 250px;");
        });
    }

    private void ouvrirCoordonneesUtilisateur() {
        Stage dialog = new Stage();
        dialog.setTitle("Coordonnées du Propriétaire");
        dialog.setWidth(500);
        dialog.setHeight(550);

        VBox content = new VBox(20);
        content.setPadding(new Insets(25));
        content.setStyle("-fx-background-color: rgba(255, 255, 255, 0.98); " +
                "-fx-backdrop-filter: blur(20px); " +
                "-fx-background-radius: 20px;");

        Label title = new Label("👤 Coordonnées de Ahmed Lassoued");
        title.setStyle("-fx-font-size: 24px; -fx-font-weight: 800; " +
                "-fx-text-fill: " + darkColor + ";");

        GridPane form = new GridPane();
        form.setHgap(15);
        form.setVgap(15);
        form.setPadding(new Insets(20, 0, 0, 0));

        // Champs de formulaire avec données statiques
        TextField tfNom = new TextField("Lassoued");
        tfNom.setPromptText("Nom de famille");
        tfNom.setStyle(styleChampTexte());

        TextField tfPrenom = new TextField("Ahmed");
        tfPrenom.setPromptText("Prénom");
        tfPrenom.setStyle(styleChampTexte());

        TextField tfEmail = new TextField(proprietairePrincipalEmail);
        tfEmail.setPromptText("Email");
        tfEmail.setStyle(styleChampTexte());

        TextField tfTelephone = new TextField(proprietairePrincipalTelephone);
        tfTelephone.setPromptText("Téléphone");
        tfTelephone.setStyle(styleChampTexte());

        form.add(new Label("Nom:"), 0, 0);
        form.add(tfNom, 1, 0);
        form.add(new Label("Prénom:"), 0, 1);
        form.add(tfPrenom, 1, 1);
        form.add(new Label("Email:"), 0, 2);
        form.add(tfEmail, 1, 2);
        form.add(new Label("Téléphone:"), 0, 3);
        form.add(tfTelephone, 1, 3);

        // Informations existantes
        Label infoLabel = new Label("Informations actuelles:");
        infoLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: " + primaryColor + ";");

        Label currentInfo = new Label(
                "Propriétaire: Ahmed Lassoued\n" +
                        "Téléphone: " + proprietairePrincipalTelephone + "\n" +
                        "Email: " + proprietairePrincipalEmail
        );
        currentInfo.setStyle("-fx-text-fill: " + gray600 + "; -fx-padding: 10px 0;");

        HBox buttonBox = new HBox(15);
        buttonBox.setAlignment(Pos.CENTER);

        Button btnSauvegarder = new Button("💾 Sauvegarder les modifications");
        btnSauvegarder.setStyle("-fx-background-color: " + successColor + "; " +
                "-fx-text-fill: white; -fx-background-radius: 12px; " +
                "-fx-padding: 12px 24px; -fx-font-weight: 700;");
        btnSauvegarder.setOnAction(e -> {
            sauvegarderCoordonneesProprietaire(tfNom.getText(), tfPrenom.getText(),
                    tfEmail.getText(), tfTelephone.getText());
            dialog.close();
        });

        Button btnAnnuler = new Button("❌ Annuler");
        btnAnnuler.setStyle("-fx-background-color: " + gray200 + "; " +
                "-fx-text-fill: " + gray600 + "; -fx-background-radius: 12px; " +
                "-fx-padding: 12px 24px; -fx-font-weight: 600;");
        btnAnnuler.setOnAction(e -> dialog.close());

        buttonBox.getChildren().addAll(btnAnnuler, btnSauvegarder);
        content.getChildren().addAll(title, infoLabel, currentInfo, form, buttonBox);

        dialog.setScene(new javafx.scene.Scene(content));
        dialog.show();
    }

    private String styleChampTexte() {
        return "-fx-background-color: " + gray50 + "; " +
                "-fx-border-color: " + borderMedium + "; " +
                "-fx-border-radius: 8px; " +
                "-fx-background-radius: 8px; " +
                "-fx-padding: 12px; " +
                "-fx-font-size: 14px;";
    }

    private void sauvegarderCoordonneesProprietaire(String nom, String prenom,
                                                    String email, String telephone) {
        // Mettre à jour les variables locales
        this.proprietairePrincipalNom = prenom + " " + nom;
        this.proprietairePrincipalEmail = email;
        this.proprietairePrincipalTelephone = telephone;

        // Mettre à jour le membre dans la liste
        for (MembreFamille membre : membresFamille) {
            if (membre.role.contains("Propriétaire")) {
                membre.nom = nom;
                membre.prenom = prenom;
                membre.email = email;
                membre.telephone = telephone;
                break;
            }
        }

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Succès");
        alert.setHeaderText(null);
        alert.setContentText("Les coordonnées du propriétaire ont été mises à jour !\n\n" +
                "Nom: " + prenom + " " + nom + "\n" +
                "Téléphone: " + telephone + "\n" +
                "Email: " + email);
        alert.showAndWait();
    }

    private void ouvrirCoordonneesMaison() {
        Stage dialog = new Stage();
        dialog.setTitle("Coordonnées Maison & Factures");
        dialog.setWidth(600);
        dialog.setHeight(700);

        VBox content = new VBox(20);
        content.setPadding(new Insets(25));
        content.setStyle("-fx-background-color: rgba(255, 255, 255, 0.98); " +
                "-fx-backdrop-filter: blur(20px); " +
                "-fx-background-radius: 20px;");

        Label title = new Label("🏠 Coordonnées de la Maison");
        title.setStyle("-fx-font-size: 24px; -fx-font-weight: 800; " +
                "-fx-text-fill: " + darkColor + ";");

        // Section adresse maison (statique)
        VBox adresseSection = new VBox(10);
        Label adresseTitle = new Label("Adresse de la maison:");
        adresseTitle.setStyle("-fx-font-weight: bold; -fx-font-size: 16px;");

        // Adresse statique
        Label adresseLabel = new Label(adresseMaison);
        adresseLabel.setStyle("-fx-text-fill: " + gray600 + "; " +
                "-fx-background-color: " + gray50 + "; " +
                "-fx-padding: 15px; " +
                "-fx-background-radius: 12px; " +
                "-fx-border-color: " + borderMedium + "; " +
                "-fx-border-radius: 12px;");

        adresseSection.getChildren().addAll(adresseTitle, adresseLabel);

        // Section factures - CODE EXACTEMENT COMME VOUS L'AVEZ FOURNI
        VBox facturesSection = new VBox(15);
        Label facturesTitle = new Label("📋 Gestion des Factures");
        facturesTitle.setStyle("-fx-font-weight: bold; -fx-font-size: 16px; " +
                "-fx-padding: 10px 0 0 0;");

        // Facture SONEDE
        HBox factureSonedeBox = creerFactureBox("💧 Facture SONEDE (Eau)",
                factureSonedePayee, derniereFactureSonede);

        Button btnPayerSonede = new Button("💰 Payer maintenant");
        btnPayerSonede.setStyle("-fx-background-color: " + successColor + "; " +
                "-fx-text-fill: white; -fx-background-radius: 8px; " +
                "-fx-padding: 8px 16px; -fx-font-weight: 600;");
        btnPayerSonede.setOnAction(e -> {
            payerFactureSonede();
            dialog.close();
            ouvrirCoordonneesMaison(); // Recharger la fenêtre
        });

        // Facture STEG
        HBox factureSTEGBox = creerFactureBox("⚡ Facture STEG (Électricité)",
                factureSTEGPayee, derniereFactureSTEG);

        Button btnPayerSTEG = new Button("💰 Payer maintenant");
        btnPayerSTEG.setStyle("-fx-background-color: " + successColor + "; " +
                "-fx-text-fill: white; -fx-background-radius: 8px; " +
                "-fx-padding: 8px 16px; -fx-font-weight: 600;");
        btnPayerSTEG.setOnAction(e -> {
            payerFactureSTEG();
            dialog.close();
            ouvrirCoordonneesMaison(); // Recharger la fenêtre
        });

        // Bouton pour générer nouvelle facture (test)
        Button btnNouvelleFacture = new Button("🔄 Générer nouvelle facture (test)");
        btnNouvelleFacture.setStyle("-fx-background-color: " + warningColor + "; " +
                "-fx-text-fill: white; -fx-background-radius: 8px; " +
                "-fx-padding: 8px 16px; -fx-font-weight: 600;");
        btnNouvelleFacture.setOnAction(e -> {
            genererNouvelleFacture();
            dialog.close();
            ouvrirCoordonneesMaison();
        });

        // Informations sur le cycle de facturation
        Label infoCycle = new Label("⏰ Cycle de facturation: Tous les 3 mois\n" +
                "Prochain cycle: " + LocalDate.now().plusMonths(3).format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
        infoCycle.setStyle("-fx-text-fill: " + primaryColor + "; " +
                "-fx-font-weight: 600; -fx-font-size: 13px; " +
                "-fx-padding: 10px 0 0 0;");

        facturesSection.getChildren().addAll(facturesTitle, factureSonedeBox,
                btnPayerSonede, factureSTEGBox, btnPayerSTEG, btnNouvelleFacture, infoCycle);

        // Boutons d'action
        HBox buttonBox = new HBox(15);
        buttonBox.setAlignment(Pos.CENTER);

        Button btnFermer = new Button("❌ Fermer");
        btnFermer.setStyle("-fx-background-color: " + gray200 + "; " +
                "-fx-text-fill: " + gray600 + "; -fx-background-radius: 12px; " +
                "-fx-padding: 12px 24px; -fx-font-weight: 600;");
        btnFermer.setOnAction(e -> dialog.close());

        buttonBox.getChildren().addAll(btnFermer);
        content.getChildren().addAll(title, adresseSection, facturesSection, buttonBox);

        dialog.setScene(new javafx.scene.Scene(content));
        dialog.show();
    }

    private HBox creerFactureBox(String titre, boolean payee, LocalDate derniereDate) {
        HBox box = new HBox(15);
        box.setStyle("-fx-background-color: " + gray50 + "; " +
                "-fx-background-radius: 12px; " +
                "-fx-padding: 15px; " +
                "-fx-border-color: " + borderMedium + "; " +
                "-fx-border-radius: 12px; " +
                "-fx-border-width: 1px;");

        VBox infoBox = new VBox(5);
        Label titreLabel = new Label(titre);
        titreLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");

        Label statutLabel = new Label(payee ? "✅ PAYÉE" : "❌ NON PAYÉE");
        statutLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 12px; " +
                "-fx-text-fill: " + (payee ? successColor : dangerColor) + ";");

        Label dateLabel = new Label("Dernière facture: " +
                derniereDate.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
        dateLabel.setStyle("-fx-font-size: 11px; -fx-text-fill: " + gray600 + ";");

        LocalDate prochaineFacture = derniereDate.plusMonths(3);
        LocalDate aujourdhui = LocalDate.now();

        Label prochaineLabel = new Label("Prochaine facture: " +
                prochaineFacture.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));

        if (aujourdhui.isAfter(prochaineFacture)) {
            prochaineLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: " + dangerColor + ";");
            prochaineLabel.setText(prochaineLabel.getText() + " (EN RETARD!)");
        } else {
            prochaineLabel.setStyle("-fx-font-size: 11px; -fx-text-fill: " + gray600 + ";");
        }

        infoBox.getChildren().addAll(titreLabel, statutLabel, dateLabel, prochaineLabel);
        box.getChildren().add(infoBox);

        return box;
    }

    private void payerFactureSonede() {
        factureSonedePayee = true;
        derniereFactureSonede = LocalDate.now();
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Paiement effectué");
        alert.setHeaderText(null);
        alert.setContentText("✅ Facture SONEDE payée avec succès !\n" +
                "Prochaine facture dans 3 mois.");
        alert.showAndWait();
    }

    private void payerFactureSTEG() {
        factureSTEGPayee = true;
        derniereFactureSTEG = LocalDate.now();
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Paiement effectué");
        alert.setHeaderText(null);
        alert.setContentText("✅ Facture STEG payée avec succès !\n" +
                "Prochaine facture dans 3 mois.");
        alert.showAndWait();
    }

    private void genererNouvelleFacture() {
        // Simuler une nouvelle facture non payée
        if (LocalDate.now().isAfter(derniereFactureSonede.plusMonths(3))) {
            factureSonedePayee = false;
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Nouvelle facture générée");
            alert.setHeaderText(null);
            alert.setContentText("🔄 Nouvelle facture SONEDE générée !\n" +
                    "Statut: NON PAYÉE\n" +
                    "Veuillez effectuer le paiement.");
            alert.showAndWait();
        }

        if (LocalDate.now().isAfter(derniereFactureSTEG.plusMonths(3))) {
            factureSTEGPayee = false;
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Nouvelle facture générée");
            alert.setHeaderText(null);
            alert.setContentText("🔄 Nouvelle facture STEG générée !\n" +
                    "Statut: NON PAYÉE\n" +
                    "Veuillez effectuer le paiement.");
            alert.showAndWait();
        }
    }

    private void ouvrirGestionFamille() {
        Stage dialog = new Stage();
        dialog.setTitle("Gestion des Membres de la Famille");
        dialog.setWidth(600);
        dialog.setHeight(500);

        VBox content = new VBox(20);
        content.setPadding(new Insets(25));
        content.setStyle("-fx-background-color: rgba(255, 255, 255, 0.98); " +
                "-fx-backdrop-filter: blur(20px); " +
                "-fx-background-radius: 20px;");

        Label title = new Label("👨‍👩‍👧‍👦 Membres de la Famille Lassoued");
        title.setStyle("-fx-font-size: 24px; -fx-font-weight: 800; " +
                "-fx-text-fill: " + darkColor + ";");

        // Liste des membres
        VBox listeMembres = new VBox(10);
        for (MembreFamille membre : membresFamille) {
            listeMembres.getChildren().add(creerCarteMembre(membre));
        }

        // Statistiques
        HBox statsBox = new HBox(20);
        statsBox.setAlignment(Pos.CENTER);

        VBox statParents = creerStatBox("Parents", "2", "👨‍👩‍👧‍👦");
        VBox statEnfants = creerStatBox("Enfants", "2", "👦👧");
        VBox statTotal = creerStatBox("Total", "4", "👨‍👩‍👧‍👦");

        statsBox.getChildren().addAll(statParents, statEnfants, statTotal);

        // Boutons d'action
        HBox buttonBox = new HBox(15);
        buttonBox.setAlignment(Pos.CENTER);

        Button btnAjouterMembre = new Button("➕ Ajouter un membre");
        styliserBoutonSecondaire(btnAjouterMembre);
        btnAjouterMembre.setOnAction(e -> ajouterMembre());

        Button btnFermer = new Button("✅ Fermer");
        btnFermer.setStyle("-fx-background-color: " + successColor + "; " +
                "-fx-text-fill: white; -fx-background-radius: 12px; " +
                "-fx-padding: 12px 24px; -fx-font-weight: 600;");
        btnFermer.setOnAction(e -> dialog.close());

        buttonBox.getChildren().addAll(btnAjouterMembre, btnFermer);
        content.getChildren().addAll(title, statsBox, listeMembres, buttonBox);

        dialog.setScene(new javafx.scene.Scene(content));
        dialog.show();
    }

    private VBox creerStatBox(String titre, String valeur, String emoji) {
        VBox box = new VBox(5);
        box.setAlignment(Pos.CENTER);
        box.setStyle("-fx-background-color: " + primaryColor + "20; " +
                "-fx-background-radius: 12px; " +
                "-fx-padding: 15px; " +
                "-fx-min-width: 100px;");

        Label emojiLabel = new Label(emoji);
        emojiLabel.setStyle("-fx-font-size: 24px;");

        Label valeurLabel = new Label(valeur);
        valeurLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; " +
                "-fx-text-fill: " + primaryColor + ";");

        Label titreLabel = new Label(titre);
        titreLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: " + gray600 + ";");

        box.getChildren().addAll(emojiLabel, valeurLabel, titreLabel);
        return box;
    }

    private HBox creerCarteMembre(MembreFamille membre) {
        HBox carte = new HBox(15);
        carte.setStyle("-fx-background-color: " + gray50 + "; " +
                "-fx-background-radius: 12px; " +
                "-fx-padding: 15px; " +
                "-fx-border-color: " + borderMedium + "; " +
                "-fx-border-radius: 12px; " +
                "-fx-border-width: 1px;");

        // Emoji selon le rôle
        String emoji = membre.role.contains("Père") || membre.role.contains("Mère") ? "👨‍🦰" :
                membre.role.contains("Fils") ? "👦" : "👧";

        Label emojiLabel = new Label(emoji);
        emojiLabel.setStyle("-fx-font-size: 24px;");

        VBox infoBox = new VBox(5);
        Label nomLabel = new Label(membre.prenom + " " + membre.nom);
        nomLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 16px;");

        Label roleLabel = new Label(membre.role);
        roleLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: " + primaryColor + ";");

        Label contactLabel = new Label(membre.telephone + " • " + membre.email);
        contactLabel.setStyle("-fx-font-size: 11px; -fx-text-fill: " + gray600 + ";");

        Label ageLabel = new Label(membre.age + " ans");
        ageLabel.setStyle("-fx-font-size: 11px; -fx-text-fill: " + gray600 + ";");

        infoBox.getChildren().addAll(nomLabel, roleLabel, contactLabel, ageLabel);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button btnModifier = new Button("✏️");
        btnModifier.setStyle("-fx-background-color: transparent; -fx-text-fill: " + gray400 + ";");
        btnModifier.setOnAction(e -> modifierMembre(membre));

        Button btnSupprimer = new Button("🗑️");
        btnSupprimer.setStyle("-fx-background-color: transparent; -fx-text-fill: " + dangerColor + ";");
        btnSupprimer.setOnAction(e -> supprimerMembre(membre));

        carte.getChildren().addAll(emojiLabel, infoBox, spacer, btnModifier, btnSupprimer);
        return carte;
    }

    private void afficherDetailsFamille() {
        Stage dialog = new Stage();
        dialog.setTitle("La Famille Lassoued");
        dialog.setWidth(400);
        dialog.setHeight(300);

        VBox content = new VBox(20);
        content.setPadding(new Insets(25));
        content.setStyle("-fx-background-color: rgba(255, 255, 255, 0.98); " +
                "-fx-backdrop-filter: blur(20px); " +
                "-fx-background-radius: 20px;");

        Label title = new Label("👨‍👩‍👧‍👦 La Famille Lassoued");
        title.setStyle("-fx-font-size: 20px; -fx-font-weight: 800; " +
                "-fx-text-fill: " + darkColor + ";");

        VBox liste = new VBox(10);
        for (MembreFamille membre : membresFamille) {
            HBox ligne = new HBox(10);
            ligne.setAlignment(Pos.CENTER_LEFT);

            Label nomLabel = new Label("• " + membre.prenom + " " + membre.nom);
            nomLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: " + darkColor + ";");

            Label roleLabel = new Label("(" + membre.role + ")");
            roleLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: " + gray600 + ";");

            ligne.getChildren().addAll(nomLabel, roleLabel);
            liste.getChildren().add(ligne);
        }

        Button btnFermer = new Button("✅ Compris");
        btnFermer.setStyle("-fx-background-color: " + successColor + "; " +
                "-fx-text-fill: white; -fx-background-radius: 12px; " +
                "-fx-padding: 12px 24px; -fx-font-weight: 600;");
        btnFermer.setOnAction(e -> dialog.close());

        content.getChildren().addAll(title, liste, btnFermer);
        dialog.setScene(new javafx.scene.Scene(content));
        dialog.show();
    }

    private void ajouterMembre() {
        // Implémentation simplifiée pour ajouter un membre
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Ajout de membre");
        alert.setHeaderText("Fonctionnalité à venir");
        alert.setContentText("La fonctionnalité d'ajout de membre sera implémentée dans la prochaine version.");
        alert.showAndWait();
    }

    private void modifierMembre(MembreFamille membre) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Modification de membre");
        alert.setHeaderText("Modifier " + membre.prenom + " " + membre.nom);
        alert.setContentText("La fonctionnalité de modification sera implémentée dans la prochaine version.");
        alert.showAndWait();
    }

    private void supprimerMembre(MembreFamille membre) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Supprimer un membre");
        alert.setHeaderText("Confirmer la suppression");
        alert.setContentText("Voulez-vous vraiment supprimer " + membre.prenom + " " + membre.nom + " ?");

        if (alert.showAndWait().get() == ButtonType.OK) {
            membresFamille.remove(membre);
            Alert info = new Alert(Alert.AlertType.INFORMATION);
            info.setTitle("Succès");
            info.setHeaderText(null);
            info.setContentText(membre.prenom + " a été supprimé de la famille.");
            info.showAndWait();
        }
    }

    private void copierDansPressePapier(String texte) {
        javafx.scene.input.Clipboard clipboard = javafx.scene.input.Clipboard.getSystemClipboard();
        javafx.scene.input.ClipboardContent content = new javafx.scene.input.ClipboardContent();
        content.putString(texte);
        clipboard.setContent(content);
    }

    private void creerFooter(BorderPane root) {
        HBox footer = new HBox(15);
        footer.setStyle("-fx-background-color: rgba(255, 255, 255, 0.95); " +
                "-fx-backdrop-filter: blur(20px); " +
                "-fx-border-color: rgba(255, 255, 255, 0.15); " +
                "-fx-border-width: 1px 0 0 0; " +
                "-fx-padding: 20px 30px; " +
                "-fx-effect: dropshadow(gaussian, rgba(0, 0, 0, 0.1), 20, 0, 0, -5);");
        footer.setAlignment(Pos.CENTER_RIGHT);

        Label infoLabel = new Label("🏠 Maison Lassoued • " + adresseMaison.split(",")[0]);
        infoLabel.setStyle("-fx-text-fill: " + gray600 + "; -fx-font-size: 12px;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button btnFermer = new Button("❌ Fermer");
        btnFermer.setStyle("-fx-background-color: " + gray200 + "; " +
                "-fx-text-fill: " + gray600 + "; -fx-background-radius: 12px; " +
                "-fx-padding: 12px 24px; -fx-font-weight: 600;");
        btnFermer.setOnAction(e -> stage.close());

        footer.getChildren().addAll(infoLabel, spacer, btnFermer);
        root.setBottom(footer);
    }
}
