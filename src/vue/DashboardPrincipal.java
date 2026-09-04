package vue;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.animation.Animation;
import javafx.animation.ScaleTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Separator;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.stage.Stage;
import javafx.scene.Scene;
import javafx.util.Duration;
import modele.appareils.*;
import vue.composants.WidgetMeteo;
import modele.Maison;

import controleur.MaisonControleur;
import controleur.IAController;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class DashboardPrincipal extends BorderPane {

    // CONSTANTES
    private static final double CARD_WIDTH = 280.0;
    private static final double CARD_HEIGHT = 180.0;

    // COULEURS - RETOUR AU THÈME CLAIR D'ORIGINE
    private static final String COULEUR_PRINCIPALE = "#4F46E5";
    private static final String COULEUR_SECONDAIRE = "#10B981";
    private static final String COULEUR_ACCENT = "#F59E0B";
    private static final String COULEUR_WARNING = "#EF4444";
    private static final String COULEUR_FOND = "#F8FAFC";
    private static final String COULEUR_CARTE = "#FFFFFF";
    private static final String COULEUR_TEXTE = "#1F2937";
    private static final String COULEUR_TEXTE_SECONDAIRE = "#6B7280";

    // RÉFÉRENCES
    private final Maison maison;
    private final MaisonControleur maisonControleur;
    private final IAController iaController;
    private WidgetMeteo widgetMeteo;

    // COMPOSANTS UI
    private VBox centerContent;
    private Label timeLabel;
    private Label labelMessageIA;
    private Label meteoIconLabel;
    private Label meteoTempLabel;
    private Label meteoCondLabel;

    // NAVIGATION
    private int carteFocusIndex = 0;
    private List<VBox> cartesStatistiques = new ArrayList<>();
    private static final String STYLE_CARTE_FOCUS = "-fx-border-color: #4F46E5; -fx-border-width: 3px; " +
            "-fx-effect: dropshadow(gaussian, rgba(79, 70, 229, 0.4), 20, 0, 0, 8);";
    private static final String STYLE_CARTE_NORMAL = "-fx-border-color: rgba(0,0,0,0.05); -fx-border-width: 1px; " +
            "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.08), 15, 0, 0, 4);";

    // FENÊTRE CHATBOT COMPLET
    private Timeline conseilsRefreshTimeline;
    private Timeline meteoHeaderUpdater;

    public DashboardPrincipal(Maison maison, MaisonControleur maisonControleur) {
        this.maison = Objects.requireNonNull(maison);
        this.maisonControleur = Objects.requireNonNull(maisonControleur);
        this.iaController = new IAController(maison);

        // Initialiser le widget météo
        this.widgetMeteo = new WidgetMeteo();

        initialiserInterface();
        configurerRafraichissementAutomatique();
        configurerHorloge();
        configurerNavigationClavier();
        demarrerMiseAJourMeteoHeader();
    }

    private void initialiserInterface() {
        setStyle("-fx-background-color: " + COULEUR_FOND + ";");

        creerEnTete();
        creerBarreLaterale();
        creerZoneCentrale();
        creerPiedDePage();

        setPrefSize(1400, 900);
    }

    // ===== EN-TÊTE =====
    private void creerEnTete() {
        VBox conteneurEnTete = new VBox();
        conteneurEnTete.setStyle("-fx-background-color: " + COULEUR_CARTE + "; " +
                "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.08), 10, 0, 0, 2);");

        // Première ligne
        HBox ligne1 = new HBox(20);
        ligne1.setPadding(new Insets(20, 30, 15, 30));
        ligne1.setAlignment(Pos.CENTER_LEFT);

        // Logo
        Circle cercleLogo = new Circle(22);
        cercleLogo.setFill(Color.web(COULEUR_PRINCIPALE));
        Label iconeLogo = new Label("🏠");
        iconeLogo.setStyle("-fx-font-size: 18px;");
        StackPane logo = new StackPane(cercleLogo, iconeLogo);

        // Titre
        VBox titres = new VBox(2);
        Label titrePrincipal = new Label("Smart Home Dashboard");
        titrePrincipal.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: " + COULEUR_TEXTE + ";");
        Label sousTitre = new Label("Contrôle intelligent avec IA Gemini");
        sousTitre.setStyle("-fx-font-size: 13px; -fx-text-fill: " + COULEUR_TEXTE_SECONDAIRE + ";");
        titres.getChildren().addAll(titrePrincipal, sousTitre);

        Region espaceur = new Region();
        HBox.setHgrow(espaceur, Priority.ALWAYS);

        // Section météo dans l'en-tête
        HBox meteoHeader = creerMeteoHeader();

        // Heure
        HBox infoBox = new HBox(15);
        infoBox.setAlignment(Pos.CENTER_RIGHT);
        timeLabel = new Label();
        timeLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: " + COULEUR_TEXTE + ";");

        infoBox.getChildren().addAll(meteoHeader, timeLabel);
        ligne1.getChildren().addAll(logo, titres, espaceur, infoBox);

        // Deuxième ligne: Message IA
        HBox ligne2 = creerLigneMessageIA();

        conteneurEnTete.getChildren().addAll(ligne1, ligne2);
        setTop(conteneurEnTete);
    }

    private HBox creerMeteoHeader() {
        HBox meteoBox = new HBox(8);
        meteoBox.setAlignment(Pos.CENTER_RIGHT);
        meteoBox.setStyle(
                "-fx-background-color: rgba(56, 189, 248, 0.1); " +
                        "-fx-background-radius: 20px; " +
                        "-fx-padding: 8 16; " +
                        "-fx-border-color: rgba(56, 189, 248, 0.3); " +
                        "-fx-border-radius: 20px; " +
                        "-fx-border-width: 1px;"
        );

        // Icône météo
        meteoIconLabel = new Label("🌤️");
        meteoIconLabel.setStyle("-fx-font-size: 20px;");

        // Température
        meteoTempLabel = new Label("--°C");
        meteoTempLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #0EA5E9;");

        // Condition
        meteoCondLabel = new Label("Chargement...");
        meteoCondLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: " + COULEUR_TEXTE_SECONDAIRE + ";");

        meteoBox.getChildren().addAll(meteoIconLabel, meteoTempLabel, meteoCondLabel);

        // Tooltip avec plus de détails
        Tooltip meteoTooltip = new Tooltip();
        meteoTooltip.setStyle("-fx-font-size: 12px;");
        meteoTooltip.setText("Météo actuelle\nCliquez pour rafraîchir");
        Tooltip.install(meteoBox, meteoTooltip);

        // Rafraîchir au clic
        meteoBox.setOnMouseClicked(e -> {
            if (widgetMeteo != null) {
                widgetMeteo.chargerMeteo();
                // Animation de rafraîchissement
                ScaleTransition scale = new ScaleTransition(Duration.millis(300), meteoBox);
                scale.setToX(1.1);
                scale.setToY(1.1);
                scale.setAutoReverse(true);
                scale.setCycleCount(2);
                scale.play();
            }
        });

        // Effet hover
        meteoBox.setOnMouseEntered(e -> {
            meteoBox.setStyle(
                    "-fx-background-color: rgba(56, 189, 248, 0.2); " +
                            "-fx-background-radius: 20px; " +
                            "-fx-padding: 8 16; " +
                            "-fx-border-color: rgba(56, 189, 248, 0.5); " +
                            "-fx-border-radius: 20px; " +
                            "-fx-border-width: 1px; " +
                            "-fx-cursor: hand;"
            );
        });

        meteoBox.setOnMouseExited(e -> {
            meteoBox.setStyle(
                    "-fx-background-color: rgba(56, 189, 248, 0.1); " +
                            "-fx-background-radius: 20px; " +
                            "-fx-padding: 8 16; " +
                            "-fx-border-color: rgba(56, 189, 248, 0.3); " +
                            "-fx-border-radius: 20px; " +
                            "-fx-border-width: 1px;"
            );
        });

        return meteoBox;
    }

    private HBox creerLigneMessageIA() {
        HBox ligne2 = new HBox(15);
        ligne2.setPadding(new Insets(0, 30, 20, 30));
        ligne2.setAlignment(Pos.CENTER_LEFT);
        ligne2.setStyle("-fx-background-color: " + COULEUR_PRINCIPALE + "10; " +
                "-fx-background-radius: 12px; " +
                "-fx-padding: 12 20;");

        Label iconeIA = new Label("🤖");
        iconeIA.setStyle("-fx-font-size: 20px;");

        labelMessageIA = new Label("Système actif • " +
                compterAppareilsActifs() + "/" +
                maison.getAppareils().obtenirTousLesAppareils().size() +
                " appareils actifs • Score IA: " + iaController.getScoreConfort() + "%");
        labelMessageIA.setStyle("-fx-font-size: 14px; -fx-text-fill: " + COULEUR_TEXTE + "; -fx-font-weight: 500;");
        labelMessageIA.setWrapText(true);
        HBox.setHgrow(labelMessageIA, Priority.ALWAYS);

        Button boutonRafraichir = new Button("🔄");
        boutonRafraichir.setStyle("-fx-background-color: " + COULEUR_PRINCIPALE + "; " +
                "-fx-text-fill: white; " +
                "-fx-font-weight: bold; " +
                "-fx-background-radius: 6px; " +
                "-fx-padding: 6 12; " +
                "-fx-cursor: hand;");
        boutonRafraichir.setTooltip(new Tooltip("Rafraîchir toutes les données"));
        boutonRafraichir.setOnAction(e -> rafraichirToutesDonnees());

        ligne2.getChildren().addAll(iconeIA, labelMessageIA, boutonRafraichir);

        return ligne2;
    }

    private void demarrerMiseAJourMeteoHeader() {
        meteoHeaderUpdater = new Timeline(
                new KeyFrame(Duration.seconds(3), e -> {
                    if (widgetMeteo != null && meteoTempLabel != null && meteoCondLabel != null && meteoIconLabel != null) {
                        // Mettre à jour les labels
                        meteoTempLabel.setText(String.format("%.1f°C", widgetMeteo.getTemperature()));
                        meteoCondLabel.setText(widgetMeteo.getCondition());

                        // Déterminer l'icône en fonction de la condition
                        String condition = widgetMeteo.getCondition().toLowerCase();
                        if (condition.contains("soleil") || condition.contains("ensoleillé")) {
                            meteoIconLabel.setText("☀️");
                        } else if (condition.contains("nuage") || condition.contains("couvert")) {
                            meteoIconLabel.setText("☁️");
                        } else if (condition.contains("pluie") || condition.contains("pluvieux")) {
                            meteoIconLabel.setText("🌧️");
                        } else if (condition.contains("neige") || condition.contains("neigeux")) {
                            meteoIconLabel.setText("❄️");
                        } else if (condition.contains("orage")) {
                            meteoIconLabel.setText("⛈️");
                        } else if (condition.contains("brume") || condition.contains("brouillard")) {
                            meteoIconLabel.setText("🌫️");
                        } else {
                            // Par défaut selon l'heure
                            int heure = LocalDateTime.now().getHour();
                            meteoIconLabel.setText((heure >= 6 && heure < 18) ? "🌤️" : "🌙");
                        }
                    }
                })
        );
        meteoHeaderUpdater.setCycleCount(Animation.INDEFINITE);
        meteoHeaderUpdater.play();
    }

    private void rafraichirToutesDonnees() {
        // Rafraîchir la météo
        if (widgetMeteo != null) {
            widgetMeteo.chargerMeteo();
        }

        // Mettre à jour le message IA
        if (labelMessageIA != null) {
            labelMessageIA.setText("Système actif • " +
                    compterAppareilsActifs() + "/" +
                    maison.getAppareils().obtenirTousLesAppareils().size() +
                    " appareils actifs • Score IA: " + iaController.getScoreConfort() + "%");
        }

        rafraichirAffichage();

        Alert alert = new Alert(AlertType.INFORMATION);
        alert.setTitle("Actualisation");
        alert.setHeaderText("Données actualisées");
        alert.setContentText("Toutes les données ont été mises à jour.");
        alert.show();
    }

    // ===== BARRE LATÉRALE =====
    private void creerBarreLaterale() {
        VBox barreLaterale = new VBox(25);
        barreLaterale.setStyle("-fx-background-color: " + COULEUR_CARTE + "; " +
                "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.08), 10, 0, 0, 2);");
        barreLaterale.setPrefWidth(250);
        barreLaterale.setPadding(new Insets(25));

        VBox sectionNavigation = creerSectionNavigation();

        barreLaterale.getChildren().addAll(sectionNavigation);
        setLeft(barreLaterale);
    }

    private VBox creerSectionNavigation() {
        VBox section = new VBox(8);
        Label label = new Label("📋 NAVIGATION");
        label.setStyle("-fx-font-size: 12px; -fx-text-fill: " + COULEUR_TEXTE_SECONDAIRE + "; " +
                "-fx-font-weight: bold;");

        String[][] navItems = {
                {"💡", "Appareils Intelligents"},
                {"🏠", "Gestion des Pièces"},
                {"🤖", "Mode Demo IA"},
                {"⚙️", "Paramètres Système"}
        };

        for (String[] item : navItems) {
            Button bouton = creerBoutonNavigation(item[0], item[1]);
            section.getChildren().add(bouton);
        }

        Button boutonAssistantComplet = new Button("🤖 Ouvrir Assistant IA");
        boutonAssistantComplet.setStyle("-fx-background-color: linear-gradient(to right, " + COULEUR_PRINCIPALE + ", " + COULEUR_SECONDAIRE + "); " +
                "-fx-text-fill: white; " +
                "-fx-font-weight: bold; " +
                "-fx-background-radius: 8px; " +
                "-fx-padding: 12 16; " +
                "-fx-cursor: hand; " +
                "-fx-margin-top: 10; " +
                "-fx-effect: dropshadow(gaussian, rgba(79, 70, 229, 0.3), 10, 0, 2, 3);");
        boutonAssistantComplet.setMaxWidth(Double.MAX_VALUE);
        boutonAssistantComplet.setOnAction(e -> ouvrirAssistantComplet());

        section.getChildren().add(boutonAssistantComplet);

        return section;
    }

    private Button creerBoutonNavigation(String icone, String texte) {
        Button bouton = new Button(texte);
        bouton.setGraphic(new Label(icone));
        bouton.setStyle("-fx-background-color: transparent; " +
                "-fx-text-fill: " + COULEUR_TEXTE + "; " +
                "-fx-font-size: 14px; " +
                "-fx-font-weight: 500; " +
                "-fx-alignment: center-left; " +
                "-fx-padding: 12 16 12 16; " +
                "-fx-background-radius: 8px; " +
                "-fx-cursor: hand;");
        bouton.setMaxWidth(Double.MAX_VALUE);

        bouton.setOnMouseEntered(e -> bouton.setStyle("-fx-background-color: " + COULEUR_PRINCIPALE + "10; " +
                "-fx-text-fill: " + COULEUR_TEXTE + "; " +
                "-fx-font-size: 14px; " +
                "-fx-font-weight: 500; " +
                "-fx-alignment: center-left; " +
                "-fx-padding: 12 16 12 16; " +
                "-fx-background-radius: 8px; " +
                "-fx-cursor: hand;"));

        bouton.setOnMouseExited(e -> bouton.setStyle("-fx-background-color: transparent; " +
                "-fx-text-fill: " + COULEUR_TEXTE + "; " +
                "-fx-font-size: 14px; " +
                "-fx-font-weight: 500; " +
                "-fx-alignment: center-left; " +
                "-fx-padding: 12 16 12 16; " +
                "-fx-background-radius: 8px; " +
                "-fx-cursor: hand;"));

        bouton.setOnAction(event -> {
            switch (texte) {
                case "Appareils Intelligents": ouvrirFenetreAppareils(); break;
                case "Gestion des Pièces": ouvrirFenetrePieces(); break;
                case "Mode Demo IA": ouvrirFenetreModeDemoIA(); break;

                case "Paramètres Système": ouvrirFenetreParametres(); break;
            }
        });

        return bouton;
    }

    // ===== ZONE CENTRALE =====
    private void creerZoneCentrale() {
        centerContent = new VBox(30);
        centerContent.setPadding(new Insets(30));
        centerContent.setStyle("-fx-background-color: transparent;");

        // Titre
        VBox enTete = new VBox(10);
        Label titre = new Label("TABLEAU DE BORD PRINCIPAL");
        titre.setStyle("-fx-font-size: 28px; -fx-font-weight: bold; -fx-text-fill: " + COULEUR_TEXTE + ";");

        Label sousTitre = new Label("Statistiques en temps réel");
        sousTitre.setStyle("-fx-font-size: 16px; -fx-text-fill: " + COULEUR_TEXTE_SECONDAIRE + ";");

        enTete.getChildren().addAll(titre, sousTitre);

        // Cartes statistiques (SANS la météo)
        HBox cartesContainer = creerCartesStatistiques();

        // Bouton d'actualisation
        Button boutonActualiser = new Button("🔄 Actualiser les données");
        boutonActualiser.setStyle("-fx-background-color: linear-gradient(to right, " + COULEUR_PRINCIPALE + ", " + COULEUR_SECONDAIRE + "); " +
                "-fx-text-fill: white; " +
                "-fx-font-weight: bold; " +
                "-fx-background-radius: 10px; " +
                "-fx-padding: 15 40; " +
                "-fx-font-size: 16px; " +
                "-fx-cursor: hand; " +
                "-fx-effect: dropshadow(gaussian, rgba(79, 70, 229, 0.4), 15, 0, 4, 6);");
        boutonActualiser.setOnAction(e -> actualiserDonnees());

        centerContent.getChildren().addAll(enTete, cartesContainer, boutonActualiser);
        centerContent.setAlignment(Pos.TOP_CENTER);

        ScrollPane scrollPane = new ScrollPane(centerContent);
        scrollPane.setStyle("-fx-background-color: transparent; -fx-border-color: transparent;");
        scrollPane.setFitToWidth(true);

        setCenter(scrollPane);
    }

    private HBox creerCartesStatistiques() {
        HBox container = new HBox(20);
        container.setAlignment(Pos.CENTER);
        container.setPadding(new Insets(20, 0, 40, 0));
        cartesStatistiques.clear();

        double consommation = calculerConsommationReelle();
        int economies = calculerEconomiesReelles();
        int appareilsActifs = compterAppareilsActifs();
        int totalAppareils = maison.getAppareils().obtenirTousLesAppareils().size();
        int scoreIA = iaController.getScoreConfort();

        // Cartes statistiques (4 cartes seulement, sans météo)
        VBox[] cartes = {
                creerCarte("🔋", "CONSOMMATION", String.format("%.3f kWh", consommation),
                        consommation > 2.5 ? COULEUR_WARNING : COULEUR_SECONDAIRE,
                        "Énergie utilisée actuellement"),

                creerCarte("💰", "ÉCONOMIES", economies + "%",
                        COULEUR_ACCENT, "Réduction ce mois"),

                creerCarte("📱", "APPAREILS", appareilsActifs + "/" + totalAppareils,
                        "#8B5CF6", "Actifs sur total"),

                creerCarte("🤖", "SCORE IA", scoreIA + "%",
                        obtenirCouleurConfort(scoreIA), "Niveau d'optimisation")
        };

        for (VBox carte : cartes) {
            cartesStatistiques.add(carte);
            container.getChildren().add(carte);
        }

        if (!cartesStatistiques.isEmpty()) {
            cartesStatistiques.get(0).setStyle(cartesStatistiques.get(0).getStyle() + STYLE_CARTE_FOCUS);
        }

        return container;
    }

    private VBox creerCarte(String icone, String titre, String valeur, String couleur, String description) {
        VBox carte = new VBox(15);
        carte.setStyle("-fx-background-color: " + COULEUR_CARTE + "; " +
                "-fx-background-radius: 16px; " +
                STYLE_CARTE_NORMAL +
                "-fx-border-color: " + couleur + "20; " +
                "-fx-border-width: 2px; " +
                "-fx-border-radius: 16px; " +
                "-fx-alignment: center; " +
                "-fx-padding: 25;");
        carte.setPrefSize(CARD_WIDTH, CARD_HEIGHT);

        Label labelIcone = new Label(icone);
        labelIcone.setStyle("-fx-font-size: 36px;");

        Label labelTitre = new Label(titre);
        labelTitre.setStyle("-fx-font-size: 16px; -fx-text-fill: " + COULEUR_TEXTE_SECONDAIRE + "; " +
                "-fx-font-weight: 600;");

        Label labelValeur = new Label(valeur);
        labelValeur.setStyle("-fx-font-size: 32px; -fx-font-weight: bold; -fx-text-fill: " + couleur + ";");

        Label labelDesc = new Label(description);
        labelDesc.setStyle("-fx-font-size: 13px; -fx-text-fill: " + COULEUR_TEXTE_SECONDAIRE + "; " +
                "-fx-text-alignment: center;");
        labelDesc.setMaxWidth(200);
        labelDesc.setWrapText(true);

        carte.getChildren().addAll(labelIcone, labelTitre, labelValeur, labelDesc);

        carte.setOnMouseEntered(e -> {
            if (cartesStatistiques.indexOf(carte) != carteFocusIndex) {
                carte.setStyle(carte.getStyle().replace(STYLE_CARTE_NORMAL,
                        "-fx-border-color: " + couleur + "40; -fx-border-width: 3px; " +
                                "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.15), 20, 0, 0, 6);"));
            }
        });

        carte.setOnMouseExited(e -> {
            if (cartesStatistiques.indexOf(carte) != carteFocusIndex) {
                carte.setStyle(carte.getStyle().replace(
                        "-fx-border-color: " + couleur + "40; -fx-border-width: 3px; " +
                                "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.15), 20, 0, 0, 6);",
                        STYLE_CARTE_NORMAL));
            }
        });

        carte.setOnMouseClicked(e -> setCarteFocus(cartesStatistiques.indexOf(carte)));

        return carte;
    }

    // ===== ASSISTANT IA COMPLET =====
    private void ouvrirAssistantComplet() {
        try {
            FenetreConseilsIA fenetre = new FenetreConseilsIA(iaController);
            fenetre.afficher();
        } catch (Exception e) {
            System.err.println("Erreur ouverture assistant complet: " + e.getMessage());
            afficherErreur("Impossible d'ouvrir l'assistant IA.");
        }
    }

    // ===== NAVIGATION CLAVIER =====
    private void configurerNavigationClavier() {
        setOnKeyPressed(event -> {

            switch (event.getCode()) {
                case SPACE -> afficherDetailsCarteFocus();
                case ENTER -> ouvrirAssistantComplet();
                case F -> ouvrirFenetreAppareils(); // F pour Fenêtre Appareils
                case P -> ouvrirFenetrePieces();    // P pour Pièces
                case D -> ouvrirFenetreModeDemoIA(); // D pour Demo IA
                case S -> ouvrirFenetreParametres(); // S pour Settings/Paramètres
                case C -> ouvrirAssistantComplet();  // C toujours pour Assistant Complet
                case R -> rafraichirToutesDonnees();
                case M -> { // M pour Météo
                    if (widgetMeteo != null) {
                        widgetMeteo.chargerMeteo();
                    }
                }
            }
        });
        setFocusTraversable(true);
        requestFocus();
    }

    private void naviguerCarteGauche() {
        if (cartesStatistiques.isEmpty()) return;
        int nouvelIndex = (carteFocusIndex - 1 + cartesStatistiques.size()) % cartesStatistiques.size();
        setCarteFocus(nouvelIndex);
    }

    private void naviguerCarteDroite() {
        if (cartesStatistiques.isEmpty()) return;
        int nouvelIndex = (carteFocusIndex + 1) % cartesStatistiques.size();
        setCarteFocus(nouvelIndex);
    }

    private void setCarteFocus(int index) {
        if (cartesStatistiques.isEmpty() || index < 0 || index >= cartesStatistiques.size()) return;

        if (carteFocusIndex >= 0 && carteFocusIndex < cartesStatistiques.size()) {
            VBox ancienne = cartesStatistiques.get(carteFocusIndex);
            String style = ancienne.getStyle();
            style = style.replace(STYLE_CARTE_FOCUS, STYLE_CARTE_NORMAL);
            ancienne.setStyle(style);
        }

        carteFocusIndex = index;
        VBox nouvelle = cartesStatistiques.get(carteFocusIndex);
        String style = nouvelle.getStyle();
        if (!style.contains(STYLE_CARTE_FOCUS)) {
            style = style.replace(STYLE_CARTE_NORMAL, STYLE_CARTE_FOCUS);
            nouvelle.setStyle(style);
        }

        jouerAnimationFocus(nouvelle);
    }

    private void jouerAnimationFocus(VBox carte) {
        try {
            ScaleTransition scale = new ScaleTransition(Duration.millis(200), carte);
            scale.setToX(1.03);
            scale.setToY(1.03);
            scale.setAutoReverse(true);
            scale.setCycleCount(2);
            scale.play();
        } catch (Exception e) {
            // Ignorer les erreurs d'animation
        }
    }

    private void afficherDetailsCarteFocus() {
        String[] details = {
                "Votre consommation énergétique actuelle en kilowattheures.",
                "Pourcentage d'économies réalisées ce mois-ci grâce aux optimisations IA.",
                "Nombre d'appareils actifs sur le total de votre installation domotique.",
                "Score d'optimisation calculé par l'IA basé sur votre usage."
        };

        if (carteFocusIndex >= 0 && carteFocusIndex < details.length) {
            Alert alert = new Alert(AlertType.INFORMATION);
            alert.setTitle("Détails de la statistique");
            alert.setHeaderText("Carte " + (carteFocusIndex + 1));
            alert.setContentText(details[carteFocusIndex]);
            alert.show();
        }
    }

    // ===== ACTUALISATION DES DONNÉES =====
    private void actualiserDonnees() {
        // Rafraîchir la météo
        if (widgetMeteo != null) {
            widgetMeteo.chargerMeteo();
        }

        Alert alert = new Alert(AlertType.INFORMATION);
        alert.setTitle("Actualisation");
        alert.setHeaderText("Actualisation des données en cours...");
        alert.setContentText("Mise à jour des statistiques et de la météo.");
        alert.show();

        new Thread(() -> {
            try {
                Thread.sleep(1000);

                javafx.application.Platform.runLater(() -> {
                    Alert success = new Alert(AlertType.INFORMATION);
                    success.setTitle("Actualisation terminée");
                    success.setHeaderText("✅ Données actualisées");
                    success.setContentText("Les données et la météo ont été mises à jour avec succès.");
                    success.show();

                    rafraichirAffichage();
                });
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }).start();
    }

    // ===== MÉTHODES UTILITAIRES =====
    private double calculerConsommationReelle() {
        double consommation = 0.0;
        for (Appareil appareil : maison.getAppareils().obtenirTousLesAppareils()) {
            if (appareil.estActif()) {
                consommation += appareil.getConsommation();
            }
        }
        return consommation;
    }

    private int calculerEconomiesReelles() {
        double consommationActuelle = calculerConsommationReelle();
        // Changez la référence selon votre consommation réelle
        double consommationReference = 0.35;  // Au lieu de 3.5
        int economie = (int) ((1 - (consommationActuelle / consommationReference)) * 100);
        return Math.max(0, Math.min(100, economie));
    }

    private int compterAppareilsActifs() {
        return (int) maison.getAppareils().obtenirTousLesAppareils().stream()
                .filter(Appareil::estActif)
                .count();
    }

    private String obtenirCouleurConfort(int score) {
        if (score >= 80) return COULEUR_SECONDAIRE;
        if (score >= 60) return COULEUR_ACCENT;
        return COULEUR_WARNING;
    }

    // ===== GESTION TEMPS =====
    private void configurerHorloge() {
        Timeline horloge = new Timeline(
                new KeyFrame(Duration.ZERO, e -> {
                    timeLabel.setText(LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm")));
                }),
                new KeyFrame(Duration.seconds(1))
        );
        horloge.setCycleCount(Animation.INDEFINITE);
        horloge.play();
    }

    private void configurerRafraichissementAutomatique() {
        conseilsRefreshTimeline = new Timeline(
                new KeyFrame(Duration.minutes(5), e -> {
                    rafraichirAffichage();
                    // Rafraîchir automatiquement la météo toutes les 5 minutes
                    if (widgetMeteo != null) {
                        widgetMeteo.chargerMeteo();
                    }
                })
        );
        conseilsRefreshTimeline.setCycleCount(Animation.INDEFINITE);
        conseilsRefreshTimeline.play();
    }

    private void rafraichirAffichage() {
        if (centerContent != null) {
            HBox nouvellesCartes = creerCartesStatistiques();
            centerContent.getChildren().set(1, nouvellesCartes);
        }
    }

    // ===== FENÊTRES =====
    private void ouvrirFenetreAppareils() {
        try {
            FenetreAppareils fenetre = new FenetreAppareils(maison);
            fenetre.afficher();
        } catch (Exception e) {
            System.err.println("Erreur ouverture fenêtre appareils: " + e.getMessage());
            afficherErreur("Impossible d'ouvrir la fenêtre des appareils");
        }
    }

    private void ouvrirFenetrePieces() {
        try {
            FenetrePieces fenetre = new FenetrePieces(maison);
            fenetre.afficher();
        } catch (Exception e) {
            System.err.println("Erreur ouverture fenêtre pièces: " + e.getMessage());
            afficherErreur("Impossible d'ouvrir la fenêtre des pièces");
        }
    }

    private void ouvrirFenetreModeDemoIA() {
       try {
            FenetreModeDemoIA fenetre = new FenetreModeDemoIA(maisonControleur);
            fenetre.afficher();
        } catch (Exception e) {
            System.err.println("Erreur ouverture fenêtre mode demo: " + e.getMessage());
            afficherErreur("Impossible d'ouvrir la fenêtre mode demo");
        }
    }


    private void ouvrirFenetreParametres() {
        try {
            FenetreParametres fenetre = new FenetreParametres(maison, maisonControleur);
            fenetre.afficher();
        } catch (Exception e) {
            System.err.println("Erreur ouverture fenêtre paramètres: " + e.getMessage());
            fenetreParametresSimple();
        }
    }

    private void fenetreParametresSimple() {
        Stage stage = new Stage();
        stage.setTitle("⚙️ Paramètres Système");

        VBox content = new VBox(20);
        content.setPadding(new Insets(30));
        content.setAlignment(Pos.CENTER);

        Label titre = new Label("Paramètres Système");
        titre.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");

        Label message = new Label("Les paramètres avancés seront disponibles dans la version 2.0.");
        message.setStyle("-fx-font-size: 14px; -fx-text-fill: #64748b;");

        Button btnFermer = new Button("Fermer");
        btnFermer.setOnAction(e -> stage.close());

        content.getChildren().addAll(titre, message, btnFermer);

        Scene scene = new Scene(content, 400, 200);
        stage.setScene(scene);
        stage.show();
    }

    private void afficherErreur(String message) {
        Alert alert = new Alert(AlertType.ERROR);
        alert.setTitle("Erreur");
        alert.setHeaderText("Fonctionnalité temporairement indisponible");
        alert.setContentText(message + "\n\nVeuillez réessayer plus tard.");
        alert.show();
    }

    // ===== PIED DE PAGE =====
    private void creerPiedDePage() {
        HBox pied = new HBox();
        pied.setPadding(new Insets(15));
        pied.setAlignment(Pos.CENTER);
        pied.setStyle("-fx-background-color: " + COULEUR_CARTE + "; " +
                "-fx-border-color: #E5E7EB; -fx-border-width: 1 0 0 0;");

        Label label = new Label("© 2024 Smart Home System • " +
                LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")));
        label.setStyle("-fx-font-size: 13px; -fx-text-fill: " + COULEUR_TEXTE_SECONDAIRE + ";");

        pied.getChildren().add(label);
        setBottom(pied);
    }

    // ===== GETTERS =====
    public void stopAutoRefresh() {
        if (conseilsRefreshTimeline != null) {
            conseilsRefreshTimeline.stop();
        }
        if (meteoHeaderUpdater != null) {
            meteoHeaderUpdater.stop();
        }
    }

    public IAController getIaController() {
        return iaController;
    }
}