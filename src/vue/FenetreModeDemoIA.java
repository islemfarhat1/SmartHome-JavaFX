package vue;
import java.io.Serializable;
import java.time.LocalDateTime;



import controleur.MaisonControleur;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.chart.*;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import javafx.util.Duration;
import modele.Maison;
import javafx.scene.text.Font;

import java.util.*;

public class FenetreModeDemoIA {
    private final MaisonControleur maisonControleur;
    private Stage stage;
    private Timeline timelineDemo;
    private TextArea logArea;
    private boolean demoActive = false;
    private Label statutIALabel;
    private Button btnDemoAuto;
    private LineChart<String, Number> lineChart;
    private Timeline updateChartsTimeline;

    // Données pour le graphique
    private List<Double> historiqueConsommation = new ArrayList<>();
    private final int MAX_HISTORIQUE = 48; // 24 heures * 2 (points toutes les 30 minutes)

    // Configuration des périodes
    private String[] heures = new String[MAX_HISTORIQUE];
    private double[] valeursConsommation = new double[MAX_HISTORIQUE];

    // Variables pour le tracé point par point
    private int indexTracage = 0;
    private boolean tracageTermine = false;

    public FenetreModeDemoIA(MaisonControleur maisonControleur) {
        this.maisonControleur = maisonControleur;
        // Initialiser les données du graphique
        initialiserDonneesGraphique();
    }

    private void initialiserDonneesGraphique() {
        // Générer les heures de 00:00 à 23:30 par pas de 30 minutes
        for (int i = 0; i < MAX_HISTORIQUE; i++) {
            int heure = i / 2;
            int minute = (i % 2) * 30;
            heures[i] = String.format("%02d:%02d", heure, minute);

            // Calculer la consommation selon les périodes spécifiées
            valeursConsommation[i] = calculerConsommationPourHeure(heure, minute);
        }

        // Initialiser l'historique vide (sera rempli point par point)
        historiqueConsommation.clear();
        for (int i = 0; i < MAX_HISTORIQUE; i++) {
            historiqueConsommation.add(0.0); // Commence avec des zéros
        }

        indexTracage = 0;
        tracageTermine = false;
    }

    private double calculerConsommationPourHeure(int heure, int minute) {
        int tempsTotal = heure * 60 + minute;

        // Période 8h - 12:30 : CONSOMMATION NULLE
        if (tempsTotal >= (8 * 60) && tempsTotal <= (12 * 60 + 30)) {
            return 0.0;
        }

        // Période 14:20 - 16h : CONSOMMATION NULLE
        if (tempsTotal >= (14 * 60 + 20) && tempsTotal <= (16 * 60)) {
            return 0.0;
        }

        // Pic à 20h00 (autour de 20h)
        if (heure == 20 && minute == 0) {
            return 28.0; // Pic de consommation
        }

        // Heure autour de 20h (19:30 - 20:30)
        if (tempsTotal >= (19 * 60 + 30) && tempsTotal <= (20 * 60 + 30)) {
            // Valeur progressive qui atteint le pic à 20h00
            double distanceDe20h = Math.abs(tempsTotal - (20 * 60));
            if (distanceDe20h <= 30) { // 30 minutes autour de 20h00
                return 28.0 - (distanceDe20h / 30.0) * 3.0; // 25-28 kWh
            }
            return 25.0; // Consommation élevée autour du pic
        }

        // Nuit (00h-6h) : consommation basse
        if (tempsTotal >= (0 * 60) && tempsTotal < (6 * 60)) {
            return 2.0 + (Math.random() * 1.0); // 2-3 kWh
        }

        // Matin (6h-8h) : consommation modérée
        if (tempsTotal >= (6 * 60) && tempsTotal < (8 * 60)) {
            return 5.0 + (Math.random() * 2.0); // 5-7 kWh
        }

        // Après 12:30 jusqu'à 14:20 : consommation déjeuner
        if (tempsTotal > (12 * 60 + 30) && tempsTotal < (14 * 60 + 20)) {
            return 4.0 + (Math.random() * 2.0); // 4-6 kWh
        }

        // Après 16h jusqu'à 19h30 : consommation soirée
        if (tempsTotal > (16 * 60) && tempsTotal < (19 * 60 + 30)) {
            return 8.0 + (Math.random() * 3.0); // 8-11 kWh
        }

        // Après 20h30 jusqu'à minuit : consommation soirée tardive
        if (tempsTotal > (20 * 60 + 30) && tempsTotal < (24 * 60)) {
            return 6.0 + (Math.random() * 3.0); // 6-9 kWh
        }

        // Valeur par défaut (ne devrait pas arriver)
        return 10.0;
    }

    public void afficher() {
        try {
            stage = new Stage();
            stage.setTitle("Smart Home System - Mode IA Demo");

            BorderPane root = new BorderPane();
            appliquerStyleRoot(root);
            root.setPrefSize(1400, 900);

            // Créer le graphique d'abord
            lineChart = creerLineChart();

            creerHeader(root);
            creerContenuPrincipal(root);
            creerFooter(root);

            var scene = new javafx.scene.Scene(root);
            stage.setScene(scene);
            stage.show();

            ajouterLog("Système IA initialisé et prêt");
            ajouterLog("Maison: " + maisonControleur.getMaison().getNom());
            ajouterLog("Consommation actuelle: " + String.format("%.2f", maisonControleur.obtenirConsommationEnergie()) + " kWh");

            // Mettre à jour le graphique immédiatement
            mettreAJourLineChart();

            // Démarrer la mise à jour périodique du graphique (tracage point par point)
            demarrerMiseAJourGraphiques();

        } catch (Exception e) {
            System.err.println("Erreur lors de l'ouverture de FenetreModeDemoIA: " + e.getMessage());
            e.printStackTrace();
            showErrorDialog("Erreur d'initialisation",
                    "Impossible d'ouvrir la fenêtre mode demo.\n" +
                            "Erreur: " + e.getMessage() + "\n\n" +
                            "Veuillez réessayer plus tard.");
        }
    }

    private void showErrorDialog(String title, String message) {
        Platform.runLater(() -> {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Erreur");
            alert.setHeaderText(title);
            alert.setContentText(message);
            alert.showAndWait();
        });
    }

    private void appliquerStyleRoot(BorderPane root) {
        root.setStyle(
                "-fx-background-color: linear-gradient(135deg, #667eea 0%, #764ba2 100%);" +
                        "-fx-font-family: 'Segoe UI', system-ui, sans-serif;"
        );
    }

    private void creerHeader(BorderPane root) {
        HBox header = new HBox(15);
        header.setStyle(
                "-fx-background-color: rgba(255, 255, 255, 0.95);" +
                        "-fx-backdrop-filter: blur(20px);" +
                        "-fx-effect: dropshadow(gaussian, rgba(0, 0, 0, 0.15), 25, 0, 0, 8);" +
                        "-fx-border-color: rgba(255, 255, 255, 0.2);" +
                        "-fx-border-width: 0 0 1px 0;" +
                        "-fx-padding: 20px 30px;"
        );
        header.setAlignment(Pos.CENTER_LEFT);

        Label titrePrincipal = new Label("Smart Home System - Surveillance Consommation");
        titrePrincipal.setStyle(
                "-fx-font-size: 28px;" +
                        "-fx-font-weight: 800;" +
                        "-fx-text-fill: #0f172a;" +
                        "-fx-letter-spacing: -0.5px;"
        );

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox modeContainer = new HBox(10);
        modeContainer.setAlignment(Pos.CENTER);

        Label modeLabel = new Label("MODE ACTUEL:");
        modeLabel.setStyle(
                "-fx-font-size: 14px;" +
                        "-fx-text-fill: #64748b;" +
                        "-fx-font-weight: 600;"
        );

        String modeActuel = getModeActuel();
        statutIALabel = new Label(modeActuel.toUpperCase());
        statutIALabel.setStyle(
                "-fx-font-size: 14px;" +
                        "-fx-font-weight: 800;" +
                        "-fx-text-fill: " + getModeColor(modeActuel) + ";" +
                        "-fx-background-color: rgba(255, 255, 255, 0.1);" +
                        "-fx-padding: 8px 16px;" +
                        "-fx-background-radius: 12px;" +
                        "-fx-border-color: " + getModeColor(modeActuel) + ";" +
                        "-fx-border-width: 2px;" +
                        "-fx-border-radius: 12px;" +
                        "-fx-effect: dropshadow(gaussian, " + getModeColor(modeActuel) + ", 10, 0.3, 0, 0);"
        );

        modeContainer.getChildren().addAll(modeLabel, statutIALabel);

        header.getChildren().addAll(titrePrincipal, spacer, modeContainer);
        root.setTop(header);
    }

    private void creerContenuPrincipal(BorderPane root) {
        HBox content = new HBox(25);
        content.setPadding(new Insets(25));
        content.setStyle("-fx-background-color: transparent;");

        // Colonne centrale - Graphique d'évolution
        VBox centerColumn = creerColonneGraphique();

        // Colonne droite - Logs et contrôles
        VBox rightColumn = creerColonneLogs();

        content.getChildren().addAll(centerColumn, rightColumn);

        // Configuration des largeurs
        HBox.setHgrow(centerColumn, Priority.ALWAYS);
        HBox.setHgrow(rightColumn, Priority.NEVER);

        centerColumn.setPrefWidth(800);
        rightColumn.setPrefWidth(500);

        root.setCenter(content);
    }

    private VBox creerColonneGraphique() {
        VBox colonne = new VBox(20);
        colonne.setStyle(
                "-fx-background-color: rgba(255, 255, 255, 0.95);" +
                        "-fx-backdrop-filter: blur(20px);" +
                        "-fx-background-radius: 20px;" +
                        "-fx-effect: dropshadow(gaussian, rgba(0, 0, 0, 0.15), 25, 0, 0, 8);" +
                        "-fx-border-radius: 20px;" +
                        "-fx-border-color: rgba(255, 255, 255, 0.2);" +
                        "-fx-border-width: 1px;" +
                        "-fx-padding: 25px;"
        );

        // Titre du graphique
        Label titre = new Label("📈 CONSOMMATION ÉLECTRIQUE SUR 24 HEURES");
        titre.setStyle(
                "-fx-font-size: 18px;" +
                        "-fx-font-weight: 800;" +
                        "-fx-text-fill: #0f172a;" +
                        "-fx-letter-spacing: -0.3px;" +
                        "-fx-padding: 0 0 15px 0;" +
                        "-fx-border-color: #c7d2fe;" +
                        "-fx-border-width: 0 0 1px 0;"
        );

        // Légende des périodes
        VBox legendeContainer = new VBox(10);
        legendeContainer.setStyle("-fx-padding: 0 0 15px 0;");

        Label legendeTitre = new Label("PÉRIODES DE CONSOMMATION:");
        legendeTitre.setStyle("-fx-font-size: 14px; -fx-text-fill: #64748b; -fx-font-weight: 600;");

        GridPane legendeItems = new GridPane();
        legendeItems.setHgap(20);
        legendeItems.setVgap(8);
        legendeItems.setStyle("-fx-padding: 10px 0;");

        // Créer des éléments de légende avec des couleurs (2 colonnes)
        String[][] legendes = {
                {"🟢 00h-8h: Consommation basse (2-3 kWh)", "🔴 8h-12:30: Consommation NUL (0 kWh)"},
                {"🟡 12:30-14:20: Déjeuner (4-6 kWh)", "🔴 14:20-16h: Consommation NUL (0 kWh)"},
                {"🔵 16h-20h: Consommation élevée (8-11 kWh)", "⚡ 20h00: PIC (28 kWh)"},
                {"🟣 20:30-24h: Soirée (6-9 kWh)", ""}
        };

        for (int i = 0; i < legendes.length; i++) {
            for (int j = 0; j < legendes[i].length; j++) {
                if (!legendes[i][j].isEmpty()) {
                    Label lbl = new Label(legendes[i][j]);
                    lbl.setStyle("-fx-font-size: 12px; -fx-text-fill: #475569; -fx-padding: 3px 0;");
                    legendeItems.add(lbl, j, i);
                }
            }
        }

        legendeContainer.getChildren().addAll(legendeTitre, legendeItems);

        // Indicateur de progression
        HBox progressionContainer = new HBox(10);
        progressionContainer.setAlignment(Pos.CENTER_LEFT);

        Label progressionLabel = new Label("Progression du tracé:");
        progressionLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #64748b; -fx-font-weight: 600;");

        ProgressBar progressionBar = new ProgressBar(0);
        progressionBar.setPrefWidth(200);
        progressionBar.setStyle(
                "-fx-accent: #8B5CF6;" +
                        "-fx-background-color: #e2e8f0;" +
                        "-fx-background-radius: 5px;" +
                        "-fx-padding: 2px;"
        );

        Label progressionText = new Label("0/48 points");
        progressionText.setStyle("-fx-font-size: 12px; -fx-text-fill: #475569;");

        progressionContainer.getChildren().addAll(progressionLabel, progressionBar, progressionText);

        // Graphique d'évolution (Line Chart)
        if (lineChart != null) {
            lineChart.setPrefHeight(450); // Un peu moins haut pour laisser de la place à la barre de progression
            colonne.getChildren().addAll(titre, legendeContainer, progressionContainer, lineChart);
        } else {
            // Version de secours si le graphique ne peut pas être créé
            Label errorLabel = new Label("Graphique non disponible");
            errorLabel.setStyle("-fx-text-fill: #ef4444; -fx-font-size: 14px;");
            colonne.getChildren().addAll(titre, legendeContainer, progressionContainer, errorLabel);
        }

        return colonne;
    }

    private LineChart<String, Number> creerLineChart() {
        try {
            // Définir l'axe X (temps)
            CategoryAxis xAxis = new CategoryAxis();
            xAxis.setLabel("Heure de la journée");
            xAxis.setStyle("-fx-text-fill: #64748b; -fx-tick-label-fill: #64748b;");
            xAxis.setTickLabelRotation(-45);
            xAxis.setTickLabelFont(new Font(9));

            // Configuration de l'axe X pour afficher toutes les heures
            List<String> categories = new ArrayList<>();
            for (int i = 0; i < MAX_HISTORIQUE; i++) {
                categories.add(heures[i]);
            }

            // Définir l'axe Y (consommation)
            NumberAxis yAxis = new NumberAxis();
            yAxis.setLabel("Consommation (kWh)");
            yAxis.setStyle("-fx-text-fill: #64748b; -fx-tick-label-fill: #64748b;");
            yAxis.setAutoRanging(false);
            yAxis.setForceZeroInRange(true);
            yAxis.setTickUnit(5); // Pas de 5 kWh
            yAxis.setLowerBound(0);
            yAxis.setUpperBound(30);

            // Créer le graphique linéaire
            LineChart<String, Number> chart = new LineChart<>(xAxis, yAxis);
            chart.setStyle(
                    "-fx-background-color: transparent;" +
                            "-fx-chart-legend-visible: false;" +
                            "-fx-legend-side: top;" +
                            "-fx-legend-text-fill: #64748b;"
            );
            chart.setAnimated(true);
            chart.setCreateSymbols(true); // Afficher les symboles pour voir les points
            //chart.setSymbolsVisible(true);
            chart.setTitle("");

            return chart;
        } catch (Exception e) {
            System.err.println("Erreur lors de la création du line chart: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }

    private void mettreAJourLineChart() {
        if (lineChart == null) {
            return;
        }

        try {
            // Nettoyer les anciennes séries
            lineChart.getData().clear();

            // Créer la série principale
            XYChart.Series<String, Number> serieConsommation = new XYChart.Series<>();
            serieConsommation.setName("Consommation (kWh)");

            // Ajouter les données historiques (uniquement jusqu'à indexTracage)
            for (int i = 0; i < Math.min(historiqueConsommation.size(), indexTracage + 1); i++) {
                String heure = heures[i];
                double valeur = historiqueConsommation.get(i);
                serieConsommation.getData().add(new XYChart.Data<>(heure, valeur));
            }

            // Ajouter la série au graphique
            lineChart.getData().add(serieConsommation);

            // Personnaliser l'apparence de la ligne et des points
            Platform.runLater(() -> {
                if (!serieConsommation.getData().isEmpty()) {
                    // Appliquer le style après un délai pour permettre le rendu
                    Timeline styleTimeline = new Timeline(
                            new KeyFrame(Duration.millis(100), e -> {
                                // Style pour la ligne de consommation
                                if (serieConsommation.getNode() != null) {
                                    serieConsommation.getNode().setStyle(
                                            "-fx-stroke: #8B5CF6;" +
                                                    "-fx-stroke-width: 2px;" +
                                                    "-fx-stroke-line-cap: round;" +
                                                    "-fx-stroke-line-join: round;"
                                    );
                                }

                                // Style pour les points (symboles)
                                for (XYChart.Data<String, Number> data : serieConsommation.getData()) {
                                    if (data.getNode() != null) {
                                        data.getNode().setStyle(
                                                "-fx-background-color: #8B5CF6, white;" +
                                                        "-fx-background-radius: 5px;" +
                                                        "-fx-background-insets: 0, 2px;" +
                                                        "-fx-padding: 4px;"
                                        );
                                    }
                                }
                            })
                    );
                    styleTimeline.play();
                }
            });

        } catch (Exception e) {
            System.err.println("Erreur lors de la mise à jour du line chart: " + e.getMessage());
        }
    }

    private void demarrerMiseAJourGraphiques() {
        if (updateChartsTimeline != null) {
            updateChartsTimeline.stop();
        }

        // Tracer point par point toutes les secondes
        updateChartsTimeline = new Timeline(
                new KeyFrame(Duration.seconds(1), e -> tracerPointSuivant())
        );
        updateChartsTimeline.setCycleCount(Timeline.INDEFINITE);
        updateChartsTimeline.play();
    }

    private void tracerPointSuivant() {
        Platform.runLater(() -> {
            try {
                if (tracageTermine) {
                    return; // Ne rien faire si le tracé est terminé
                }

                // Ajouter le point suivant
                if (indexTracage < MAX_HISTORIQUE) {
                    // Récupérer l'heure correspondante
                    String heureStr = heures[indexTracage];
                    String[] parts = heureStr.split(":");
                    int heure = Integer.parseInt(parts[0]);
                    int minute = Integer.parseInt(parts[1]);

                    // Calculer la consommation pour cette heure spécifique
                    double valeur = calculerConsommationPourHeure(heure, minute);

                    // Ajouter un peu de variation aléatoire (sauf pour les périodes à 0)
                    if (valeur > 0) {
                        valeur += (Math.random() * 0.5) - 0.25; // +/- 0.25 kWh
                    }

                    // Mettre à jour la valeur dans l'historique
                    historiqueConsommation.set(indexTracage, valeur);

                    // Mettre à jour le graphique
                    mettreAJourLineChart();

                    // Ajouter un log pour le point ajouté
                    if (indexTracage % 4 == 0 || indexTracage == 0) { // Toutes les 2 heures
                        ajouterLog("📈 Point ajouté: " + heureStr + " - " +
                                String.format("%.1f", valeur) + " kWh");
                    }

                    // Passer au point suivant
                    indexTracage++;

                    // Vérifier si on a atteint la fin
                    if (indexTracage >= MAX_HISTORIQUE) {
                        tracageTermine = true;
                        ajouterLog("✅ Tracage terminé! Graphique complet sur 24 heures.");
                        updateChartsTimeline.stop(); // Arrêter la timeline
                    }
                }

            } catch (Exception e) {
                System.err.println("Erreur lors du traçage du point suivant: " + e.getMessage());
            }
        });
    }

    private VBox creerColonneLogs() {
        VBox colonne = new VBox(20);
        colonne.setPrefWidth(500);

        // Section Logs
        VBox logsSection = new VBox(15);
        logsSection.setStyle(
                "-fx-background-color: rgba(255, 255, 255, 0.95);" +
                        "-fx-backdrop-filter: blur(20px);" +
                        "-fx-background-radius: 20px;" +
                        "-fx-effect: dropshadow(gaussian, rgba(0, 0, 0, 0.15), 25, 0, 0, 8);" +
                        "-fx-border-radius: 20px;" +
                        "-fx-border-color: rgba(255, 255, 255, 0.2);" +
                        "-fx-border-width: 1px;" +
                        "-fx-padding: 25px;"
        );

        HBox headerLogs = new HBox();
        headerLogs.setAlignment(Pos.CENTER_LEFT);

        Label titreLogs = new Label("📊 JOURNAL D'ACTIVITÉ");
        titreLogs.setStyle(
                "-fx-font-size: 18px;" +
                        "-fx-font-weight: 700;" +
                        "-fx-text-fill: #0f172a;" +
                        "-fx-padding: 0 0 10px 0;" +
                        "-fx-border-color: #c7d2fe;" +
                        "-fx-border-width: 0 0 1px 0;"
        );

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button btnEffacer = new Button("🗑️ EFFACER");
        appliquerStyleBoutonSmallDashboard(btnEffacer, "#94a3b8");
        btnEffacer.setOnAction(e -> effacerLogs());

        Button btnRedemarrer = new Button("🔄 REDÉMARRER");
        appliquerStyleBoutonSmallDashboard(btnRedemarrer, "#10b981");
        btnRedemarrer.setOnAction(e -> redemarrerTracage());

        headerLogs.getChildren().addAll(titreLogs, spacer, btnRedemarrer, btnEffacer);

        logArea = new TextArea();
        logArea.setStyle(
                "-fx-background-color: #0f172a;" +
                        "-fx-text-fill: #e2e8f0;" +
                        "-fx-font-family: 'Consolas', 'Monaco', 'JetBrains Mono', monospace;" +
                        "-fx-font-size: 12px;" +
                        "-fx-background-radius: 12px;" +
                        "-fx-border-radius: 12px;" +
                        "-fx-border-color: #334155;" +
                        "-fx-border-width: 1px;" +
                        "-fx-control-inner-background: #0f172a;" +
                        "-fx-effect: dropshadow(gaussian, rgba(0, 0, 0, 0.2), 8, 0, 2, 2);"
        );
        logArea.setPrefHeight(300);
        logArea.setEditable(false);

        logsSection.getChildren().addAll(headerLogs, logArea);

        // Section Contrôles
        VBox controlesSection = creerSectionControles();

        colonne.getChildren().addAll(logsSection, controlesSection);
        return colonne;
    }

    private void redemarrerTracage() {
        initialiserDonneesGraphique();
        tracageTermine = false;
        ajouterLog("🔄 Tracage redémarré depuis le début");

        if (updateChartsTimeline != null) {
            updateChartsTimeline.stop();
        }

        demarrerMiseAJourGraphiques();
    }

    private VBox creerSectionControles() {
        VBox section = new VBox(15);
        section.setStyle(
                "-fx-background-color: rgba(255, 255, 255, 0.95);" +
                        "-fx-backdrop-filter: blur(20px);" +
                        "-fx-background-radius: 20px;" +
                        "-fx-effect: dropshadow(gaussian, rgba(0, 0, 0, 0.15), 25, 0, 0, 8);" +
                        "-fx-border-radius: 20px;" +
                        "-fx-border-color: rgba(255, 255, 255, 0.2);" +
                        "-fx-border-width: 1px;" +
                        "-fx-padding: 25px;"
        );

        Label titre = new Label("🎛️ CONTRÔLES");
        titre.setStyle(
                "-fx-font-size: 18px;" +
                        "-fx-font-weight: 700;" +
                        "-fx-text-fill: #0f172a;" +
                        "-fx-padding: 0 0 15px 0;" +
                        "-fx-border-color: #c7d2fe;" +
                        "-fx-border-width: 0 0 1px 0;"
        );

        HBox controles = new HBox(12);
        controles.setAlignment(Pos.CENTER);
        controles.setStyle("-fx-padding: 10px 0;");

        btnDemoAuto = new Button("⏯️ PAUSE/REPRENDRE");
        appliquerStyleBoutonDashboard(btnDemoAuto, "#f59e0b");
        btnDemoAuto.setOnAction(e -> togglePauseReprise());

        Button btnArreter = new Button("⏹️ ARRÊTER DÉMO");
        appliquerStyleBoutonDashboard(btnArreter, "#ef4444");
        btnArreter.setOnAction(e -> arreterDemo());

        Button btnFermer = new Button("🚪 FERMER");
        appliquerStyleBoutonSecondaireDashboard(btnFermer);
        btnFermer.setOnAction(e -> {
            arreterDemo();
            if (stage != null) {
                stage.close();
            }
        });

        controles.getChildren().addAll(btnDemoAuto, btnArreter, btnFermer);

        // Indicateur statut démo
        HBox statutContainer = new HBox(10);
        statutContainer.setAlignment(Pos.CENTER);
        statutContainer.setStyle("-fx-padding: 10px 0 0 0;");

        Label labelStatut = new Label("État tracage:");
        labelStatut.setStyle(
                "-fx-font-size: 13px;" +
                        "-fx-text-fill: #64748b;" +
                        "-fx-font-weight: 600;"
        );

        Label statutDemo = new Label(tracageTermine ? "✅ TERMINÉ" : (updateChartsTimeline != null && updateChartsTimeline.getStatus() == Timeline.Status.RUNNING ? "▶️ EN COURS" : "⏸️ PAUSE"));
        statutDemo.setStyle(
                "-fx-font-size: 13px;" +
                        "-fx-font-weight: 800;" +
                        "-fx-text-fill: " + (tracageTermine ? "#10b981" : (updateChartsTimeline != null && updateChartsTimeline.getStatus() == Timeline.Status.RUNNING ? "#f59e0b" : "#ef4444")) + ";" +
                        "-fx-background-color: rgba(255, 255, 255, 0.1);" +
                        "-fx-padding: 6px 12px;" +
                        "-fx-background-radius: 8px;" +
                        "-fx-border-color: " + (tracageTermine ? "#10b981" : (updateChartsTimeline != null && updateChartsTimeline.getStatus() == Timeline.Status.RUNNING ? "#f59e0b" : "#ef4444")) + ";" +
                        "-fx-border-width: 1px;" +
                        "-fx-border-radius: 8px;"
        );

        statutContainer.getChildren().addAll(labelStatut, statutDemo);

        // Informations sur le graphique
        VBox infoContainer = new VBox(10);
        infoContainer.setStyle("-fx-padding: 15px 0 0 0;");

        Label infoTitre = new Label("📋 Informations:");
        infoTitre.setStyle("-fx-font-size: 14px; -fx-text-fill: #64748b; -fx-font-weight: 600;");

        Label info1 = new Label("• Graphique sur 24 heures");
        Label info2 = new Label("• Points toutes les 30 minutes");
        Label info3 = new Label("• Pic à 20h00 (28 kWh)");
        Label info4 = new Label("• Périodes nulles: 8h-12:30 et 14:20-16h");
        Label info5 = new Label("• Tracage automatique point par point");
        Label info6 = new Label("• Graphique fixe une fois terminé");

        for (Label info : new Label[]{info1, info2, info3, info4, info5, info6}) {
            info.setStyle("-fx-font-size: 12px; -fx-text-fill: #64748b;");
        }

        infoContainer.getChildren().addAll(infoTitre, info1, info2, info3, info4, info5, info6);

        section.getChildren().addAll(titre, controles, statutContainer, infoContainer);
        return section;
    }

    private void togglePauseReprise() {
        if (updateChartsTimeline != null) {
            if (updateChartsTimeline.getStatus() == Timeline.Status.RUNNING) {
                updateChartsTimeline.pause();
                btnDemoAuto.setText("▶️ REPRENDRE");
                ajouterLog("⏸️ Tracage mis en pause");
            } else {
                updateChartsTimeline.play();
                btnDemoAuto.setText("⏸️ PAUSE");
                ajouterLog("▶️ Tracage repris");
            }
        }
    }

    private void appliquerStyleBoutonSmallDashboard(Button bouton, String couleur) {
        bouton.setStyle(
                "-fx-background-color: rgba(255, 255, 255, 0.1);" +
                        "-fx-text-fill: #475569;" +
                        "-fx-border-color: #e2e8f0;" +
                        "-fx-border-radius: 8px;" +
                        "-fx-padding: 8px 16px;" +
                        "-fx-font-weight: 600;" +
                        "-fx-font-size: 11px;" +
                        "-fx-cursor: hand;" +
                        "-fx-transition: all 0.2s ease;"
        );

        bouton.setOnMouseEntered(e -> bouton.setStyle(
                "-fx-background-color: rgba(255, 255, 255, 0.2);" +
                        "-fx-text-fill: #0f172a;" +
                        "-fx-border-color: #c7d2fe;" +
                        "-fx-border-radius: 8px;" +
                        "-fx-padding: 8px 16px;" +
                        "-fx-font-weight: 600;" +
                        "-fx-font-size: 11px;" +
                        "-fx-cursor: hand;" +
                        "-fx-effect: dropshadow(gaussian, rgba(99, 102, 241, 0.1), 5, 0, 2, 4);" +
                        "-fx-translate-y: -1px;"
        ));

        bouton.setOnMouseExited(e -> bouton.setStyle(
                "-fx-background-color: rgba(255, 255, 255, 0.1);" +
                        "-fx-text-fill: #475569;" +
                        "-fx-border-color: #e2e8f0;" +
                        "-fx-border-radius: 8px;" +
                        "-fx-padding: 8px 16px;" +
                        "-fx-font-weight: 600;" +
                        "-fx-font-size: 11px;" +
                        "-fx-cursor: hand;" +
                        "-fx-transition: all 0.2s ease;"
        ));
    }

    private void appliquerStyleBoutonSecondaireDashboard(Button bouton) {
        bouton.setStyle(
                "-fx-background-color: transparent;" +
                        "-fx-text-fill: #64748b;" +
                        "-fx-border-color: #e2e8f0;" +
                        "-fx-border-radius: 12px;" +
                        "-fx-padding: 12px 24px;" +
                        "-fx-font-weight: 600;" +
                        "-fx-font-size: 13px;" +
                        "-fx-cursor: hand;" +
                        "-fx-transition: all 0.2s ease;"
        );

        bouton.setOnMouseEntered(e -> bouton.setStyle(
                "-fx-background-color: rgba(99, 102, 241, 0.08);" +
                        "-fx-text-fill: #6366f1;" +
                        "-fx-border-color: #c7d2fe;" +
                        "-fx-border-radius: 12px;" +
                        "-fx-padding: 12px 24px;" +
                        "-fx-font-weight: 600;" +
                        "-fx-font-size: 13px;" +
                        "-fx-cursor: hand;" +
                        "-fx-effect: dropshadow(gaussian, rgba(99, 102, 241, 0.1), 5, 0, 1, 2);"
        ));
    }

    private void appliquerStyleBoutonDashboard(Button bouton, String couleur) {
        bouton.setStyle(
                "-fx-background-color: linear-gradient(135deg, " + couleur + ", #7c3aed);" +
                        "-fx-text-fill: white;" +
                        "-fx-font-weight: 700;" +
                        "-fx-font-size: 12px;" +
                        "-fx-background-radius: 10px;" +
                        "-fx-border-radius: 10px;" +
                        "-fx-padding: 10px 20px;" +
                        "-fx-cursor: hand;" +
                        "-fx-effect: dropshadow(gaussian, " + couleur + ", 10, 0, 2, 4);"
        );

        bouton.setOnMouseEntered(e -> bouton.setStyle(
                "-fx-background-color: linear-gradient(135deg, #7c3aed, " + couleur + ");" +
                        "-fx-text-fill: white;" +
                        "-fx-font-weight: 700;" +
                        "-fx-font-size: 12px;" +
                        "-fx-background-radius: 10px;" +
                        "-fx-border-radius: 10px;" +
                        "-fx-padding: 10px 20px;" +
                        "-fx-cursor: hand;" +
                        "-fx-effect: dropshadow(gaussian, " + couleur + ", 15, 0, 4, 8);" +
                        "-fx-translate-y: -1px;"
        ));

        bouton.setOnMouseExited(e -> bouton.setStyle(
                "-fx-background-color: linear-gradient(135deg, " + couleur + ", #7c3aed);" +
                        "-fx-text-fill: white;" +
                        "-fx-font-weight: 700;" +
                        "-fx-font-size: 12px;" +
                        "-fx-background-radius: 10px;" +
                        "-fx-border-radius: 10px;" +
                        "-fx-padding: 10px 20px;" +
                        "-fx-cursor: hand;" +
                        "-fx-effect: dropshadow(gaussian, " + couleur + ", 10, 0, 2, 4);"
        ));
    }

    private void creerFooter(BorderPane root) {
        HBox footer = new HBox();
        footer.setStyle(
                "-fx-background-color: rgba(255, 255, 255, 0.95);" +
                        "-fx-backdrop-filter: blur(20px);" +
                        "-fx-border-color: rgba(255, 255, 255, 0.15);" +
                        "-fx-border-width: 1px 0 0 0;" +
                        "-fx-padding: 15px 30px;" +
                        "-fx-effect: dropshadow(gaussian, rgba(0, 0, 0, 0.1), 20, 0, 0, -5);"
        );
        footer.setAlignment(Pos.CENTER);

        int nbPieces = maisonControleur.getMaison().getPieces().obtenirToutesLesPieces().size();
        int nbAppareils = maisonControleur.getMaison().getAppareils().obtenirTousLesAppareils().size();
        double consommation = getDerniereConsommation();

        Label stats = new Label("📊 " + nbPieces + " pièces • " + nbAppareils + " appareils • " +
                String.format("%.1f", consommation) + " kWh (dernier point) • Pic à 20h00: 28 kWh • Points tracés: " +
                Math.min(indexTracage, MAX_HISTORIQUE) + "/48");
        stats.setStyle(
                "-fx-font-size: 14px;" +
                        "-fx-text-fill: #64748b;" +
                        "-fx-font-weight: 600;" +
                        "-fx-letter-spacing: 0.3px;"
        );

        footer.getChildren().add(stats);
        root.setBottom(footer);
    }

    private double getDerniereConsommation() {
        if (historiqueConsommation.isEmpty()) {
            return 0.0;
        }
        return historiqueConsommation.get(Math.min(indexTracage, historiqueConsommation.size() - 1));
    }

    // === MÉTHODES FONCTIONNELLES ===

    private void ajouterLog(String message) {
        String timestamp = java.time.LocalTime.now().format(java.time.format.DateTimeFormatter.ofPattern("HH:mm:ss"));
        Platform.runLater(() -> {
            try {
                logArea.appendText("[" + timestamp + "] " + message + "\n");
                logArea.setScrollTop(Double.MAX_VALUE);
            } catch (Exception e) {
                System.err.println("Erreur lors de l'ajout au log: " + e.getMessage());
            }
        });
    }

    private void effacerLogs() {
        logArea.clear();
        ajouterLog("🗑️ Journal effacé par l'utilisateur");
    }

    private void demarrerDemoAutomatique() {
        if (timelineDemo != null) {
            timelineDemo.stop();
        }

        demoActive = true;
        btnDemoAuto.setText("⏸️ PAUSE");
        ajouterLog("🔄 Démo graphique démarrée");
        ajouterLog("📈 Tracage point par point en cours");
        ajouterLog("⚡ Pic prévu à 20h00 (28 kWh)");
        ajouterLog("🔌 Périodes nulles: 8h-12:30 et 14:20-16h");

        timelineDemo = new Timeline(
                new KeyFrame(Duration.seconds(3), e -> simulerAction("⏰ Nouveau point de consommation ajouté")),
                new KeyFrame(Duration.seconds(6), e -> simulerAction("📊 Mise à jour du graphique")),
                new KeyFrame(Duration.seconds(9), e -> simulerAction("🔄 Tracage en cours")),
                new KeyFrame(Duration.seconds(12), e -> simulerAction("✅ Surveillance active"))
        );
        timelineDemo.setCycleCount(Timeline.INDEFINITE);
        timelineDemo.play();
    }

    private void simulerAction(String action) {
        ajouterLog(action);
    }

    private void toggleDemoAutomatique() {
        if (demoActive) {
            arreterDemo();
        } else {
            demarrerDemoAutomatique();
        }
    }

    private void arreterDemo() {
        if (timelineDemo != null) {
            timelineDemo.stop();
            timelineDemo = null;
        }
        if (updateChartsTimeline != null) {
            updateChartsTimeline.stop();
        }
        demoActive = false;
        btnDemoAuto.setText("▶️ REPRENDRE");
        ajouterLog("⏹️ Démo graphique arrêtée");
    }

    private Maison.ModeExploitation convertirMode(String mode) {
        switch (mode) {
            case "NUIT": return Maison.ModeExploitation.NUIT;
            case "TRAVAIL": return Maison.ModeExploitation.TRAVAIL;
            case "VACANCES": return Maison.ModeExploitation.VACANCES;
            case "ECONOMIE": return Maison.ModeExploitation.ECONOMIE;
            default: return Maison.ModeExploitation.NORMAL;
        }
    }

    private String getModeActuel() {
        Maison.ModeExploitation mode = maisonControleur.getMaison().getModeExploitation();
        switch (mode) {
            case NUIT: return "NUIT";
            case TRAVAIL: return "TRAVAIL";
            case VACANCES: return "VACANCES";
            case ECONOMIE: return "ECONOMIE";
            default: return "NORMAL";
        }
    }

    private String getModeColor(String mode) {
        switch (mode) {
            case "ECONOMIE": return "#10b981";
            case "TRAVAIL": return "#f59e0b";
            case "NUIT": return "#6366f1";
            case "VACANCES": return "#8b5cf6";
            case "NORMAL": return "#64748b";
            default: return "#6366f1";
        }
    }
}
/*package vue;

import controleur.MaisonControleur;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import javafx.util.Duration;
import modele.Maison;


public class FenetreModeDemoIA {
    private final MaisonControleur maisonControleur;
    private Stage stage;
    private Timeline timelineDemo;
    private TextArea logArea;
    private boolean demoActive = false;
    private Label statutIALabel;
    private Button btnDemoAuto;

    public FenetreModeDemoIA(MaisonControleur maisonControleur) {
        this.maisonControleur = maisonControleur;
    }

    public void afficher() {
        stage = new Stage();
        stage.setTitle("Smart Home System - Mode IA Demo");

        BorderPane root = new BorderPane();
        appliquerStyleRoot(root);
        root.setPrefSize(1200, 800);

        creerHeader(root);
        creerContenuPrincipal(root);
        creerFooter(root);

        var scene = new javafx.scene.Scene(root);
        stage.setScene(scene);
        stage.show();

        ajouterLog("Système IA initialisé et prêt");
        ajouterLog("Maison: " + maisonControleur.getMaison().getNom());
        ajouterLog("Consommation actuelle: " + String.format("%.2f", maisonControleur.obtenirConsommationEnergie()) + " kWh");
    }

    private void appliquerStyleRoot(BorderPane root) {
        root.setStyle(
                "-fx-background-color: linear-gradient(135deg, #667eea 0%, #764ba2 100%);" +
                        "-fx-font-family: 'Segoe UI', system-ui, sans-serif;"
        );
    }

    private void creerHeader(BorderPane root) {
        HBox header = new HBox(15);
        header.setStyle(
                "-fx-background-color: rgba(255, 255, 255, 0.95);" +
                        "-fx-backdrop-filter: blur(20px);" +
                        "-fx-effect: dropshadow(gaussian, rgba(0, 0, 0, 0.15), 25, 0, 0, 8);" +
                        "-fx-border-color: rgba(255, 255, 255, 0.2);" +
                        "-fx-border-width: 0 0 1px 0;" +
                        "-fx-padding: 20px 30px;"
        );
        header.setAlignment(Pos.CENTER_LEFT);

        Label titrePrincipal = new Label("Smart Home System");
        titrePrincipal.setStyle(
                "-fx-font-size: 28px;" +
                        "-fx-font-weight: 800;" +
                        "-fx-text-fill: #0f172a;" +
                        "-fx-letter-spacing: -0.5px;"
        );

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox modeContainer = new HBox(10);
        modeContainer.setAlignment(Pos.CENTER);

        Label modeLabel = new Label("MODE D'EXPLOITATION ACTUEL:");
        modeLabel.setStyle(
                "-fx-font-size: 14px;" +
                        "-fx-text-fill: #64748b;" +
                        "-fx-font-weight: 600;"
        );

        String modeActuel = getModeActuel();
        statutIALabel = new Label(modeActuel.toUpperCase());
        statutIALabel.setStyle(
                "-fx-font-size: 14px;" +
                        "-fx-font-weight: 800;" +
                        "-fx-text-fill: " + getModeColor(modeActuel) + ";" +
                        "-fx-background-color: rgba(255, 255, 255, 0.1);" +
                        "-fx-padding: 8px 16px;" +
                        "-fx-background-radius: 12px;" +
                        "-fx-border-color: " + getModeColor(modeActuel) + ";" +
                        "-fx-border-width: 2px;" +
                        "-fx-border-radius: 12px;" +
                        "-fx-effect: dropshadow(gaussian, " + getModeColor(modeActuel) + ", 10, 0.3, 0, 0);"
        );

        modeContainer.getChildren().addAll(modeLabel, statutIALabel);

        header.getChildren().addAll(titrePrincipal, spacer, modeContainer);
        root.setTop(header);
    }

    private void creerContenuPrincipal(BorderPane root) {
        HBox content = new HBox(25);
        content.setPadding(new Insets(25));
        content.setStyle("-fx-background-color: transparent;");

        // Colonne gauche - Scénarios IA
        VBox leftColumn = creerColonneScenarios();

        // Colonne droite - Logs et contrôles
        VBox rightColumn = creerColonneLogs();

        content.getChildren().addAll(leftColumn, rightColumn);
        root.setCenter(content);
    }

    private VBox creerColonneScenarios() {
        VBox colonne = new VBox(15);
        colonne.setPrefWidth(600);
        colonne.setStyle(
                "-fx-background-color: rgba(255, 255, 255, 0.95);" +
                        "-fx-backdrop-filter: blur(20px);" +
                        "-fx-background-radius: 20px;" +
                        "-fx-effect: dropshadow(gaussian, rgba(0, 0, 0, 0.15), 25, 0, 0, 8);" +
                        "-fx-border-radius: 20px;" +
                        "-fx-border-color: rgba(255, 255, 255, 0.2);" +
                        "-fx-border-width: 1px;" +
                        "-fx-padding: 25px;"
        );

        Label titre = new Label("🤖 SCÉNARIOS INTELLIGENTS IA");
        titre.setStyle(
                "-fx-font-size: 20px;" +
                        "-fx-font-weight: 800;" +
                        "-fx-text-fill: #0f172a;" +
                        "-fx-letter-spacing: -0.3px;" +
                        "-fx-padding: 0 0 15px 0;" +
                        "-fx-border-color: #c7d2fe;" +
                        "-fx-border-width: 0 0 1px 0;"
        );

        VBox scenariosContainer = new VBox(12);
        scenariosContainer.setStyle("-fx-background-color: transparent;");

        // Scénarios IA
        String[][] scenarios = {
                {"🏠", "Retour Maison", "Allume lumières, ajuste clim, musique"},
                {"🌙", "Mode Nuit", "Baisse lumières, sécurise portes, silence"},
                {"💼", "Départ Bureau", "Éteint tout, active alarme, économie"},
                {"🎬", "Cinéma Maison", "Lumières tamisées, TV, climat optimale"},
                {"☀️", "Réveil Matin", "Lumières progressives, info météo, café"},
                {"🔒", "Mode Vacances", "Sécurité, simulation présence, économie"}
        };

        for (String[] scenario : scenarios) {
            HBox carteScenario = creerCarteScenario(scenario[0], scenario[1], scenario[2]);
            scenariosContainer.getChildren().add(carteScenario);
        }

        colonne.getChildren().addAll(titre, scenariosContainer);
        return colonne;
    }

    private HBox creerCarteScenario(String icone, String nom, String description) {
        HBox carte = new HBox(15);
        carte.setStyle(
                "-fx-background-color: rgba(255, 255, 255, 0.9);" +
                        "-fx-background-radius: 16px;" +
                        "-fx-border-radius: 16px;" +
                        "-fx-border-color: #e2e8f0;" +
                        "-fx-border-width: 1px;" +
                        "-fx-padding: 20px;" +
                        "-fx-effect: dropshadow(gaussian, rgba(0, 0, 0, 0.08), 8, 0, 2, 4);" +
                        "-fx-transition: all 0.3s ease;"
        );
        carte.setAlignment(Pos.CENTER_LEFT);

        // Effet hover
        carte.setOnMouseEntered(e -> {
            carte.setStyle(
                    "-fx-background-color: rgba(255, 255, 255, 1);" +
                            "-fx-background-radius: 16px;" +
                            "-fx-border-radius: 16px;" +
                            "-fx-border-color: #c7d2fe;" +
                            "-fx-border-width: 1px;" +
                            "-fx-padding: 20px;" +
                            "-fx-effect: dropshadow(gaussian, rgba(99, 102, 241, 0.2), 12, 0, 3, 6);" +
                            "-fx-translate-y: -2px;"
            );
        });

        carte.setOnMouseExited(e -> {
            carte.setStyle(
                    "-fx-background-color: rgba(255, 255, 255, 0.9);" +
                            "-fx-background-radius: 16px;" +
                            "-fx-border-radius: 16px;" +
                            "-fx-border-color: #e2e8f0;" +
                            "-fx-border-width: 1px;" +
                            "-fx-padding: 20px;" +
                            "-fx-effect: dropshadow(gaussian, rgba(0, 0, 0, 0.08), 8, 0, 2, 4);"
            );
        });

        Label iconLabel = new Label(icone);
        iconLabel.setStyle(
                "-fx-font-size: 24px;" +
                        "-fx-padding: 10px;" +
                        "-fx-background-color: rgba(99, 102, 241, 0.1);" +
                        "-fx-background-radius: 12px;" +
                        "-fx-text-fill: #6366f1;" +
                        "-fx-effect: dropshadow(gaussian, rgba(99, 102, 241, 0.2), 8, 0, 2, 4);"
        );

        VBox textContainer = new VBox(5);
        textContainer.setPrefWidth(350);

        Label nomLabel = new Label(nom);
        nomLabel.setStyle(
                "-fx-font-size: 16px;" +
                        "-fx-font-weight: 700;" +
                        "-fx-text-fill: #1e293b;"
        );

        Label descLabel = new Label(description);
        descLabel.setStyle(
                "-fx-font-size: 13px;" +
                        "-fx-text-fill: #64748b;" +
                        "-fx-wrap-text: true;" +
                        "-fx-line-spacing: 1.4;"
        );

        textContainer.getChildren().addAll(nomLabel, descLabel);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button btnActiver = new Button("ACTIVER");
        appliquerStyleBoutonDashboard(btnActiver, "#8b5cf6");
        btnActiver.setPrefWidth(100);

        String mode = getModeFromScenario(nom);
        btnActiver.setOnAction(e -> activerScenario(nom, mode));

        carte.getChildren().addAll(iconLabel, textContainer, spacer, btnActiver);
        return carte;
    }

    private void appliquerStyleBoutonDashboard(Button bouton, String couleur) {
        bouton.setStyle(
                "-fx-background-color: linear-gradient(135deg, " + couleur + ", #7c3aed);" +
                        "-fx-text-fill: white;" +
                        "-fx-font-weight: 700;" +
                        "-fx-font-size: 12px;" +
                        "-fx-background-radius: 10px;" +
                        "-fx-border-radius: 10px;" +
                        "-fx-padding: 10px 20px;" +
                        "-fx-cursor: hand;" +
                        "-fx-effect: dropshadow(gaussian, " + couleur + ", 10, 0, 2, 4);"
        );

        bouton.setOnMouseEntered(e -> bouton.setStyle(
                "-fx-background-color: linear-gradient(135deg, #7c3aed, " + couleur + ");" +
                        "-fx-text-fill: white;" +
                        "-fx-font-weight: 700;" +
                        "-fx-font-size: 12px;" +
                        "-fx-background-radius: 10px;" +
                        "-fx-border-radius: 10px;" +
                        "-fx-padding: 10px 20px;" +
                        "-fx-cursor: hand;" +
                        "-fx-effect: dropshadow(gaussian, " + couleur + ", 15, 0, 4, 8);" +
                        "-fx-translate-y: -1px;"
        ));

        bouton.setOnMouseExited(e -> bouton.setStyle(
                "-fx-background-color: linear-gradient(135deg, " + couleur + ", #7c3aed);" +
                        "-fx-text-fill: white;" +
                        "-fx-font-weight: 700;" +
                        "-fx-font-size: 12px;" +
                        "-fx-background-radius: 10px;" +
                        "-fx-border-radius: 10px;" +
                        "-fx-padding: 10px 20px;" +
                        "-fx-cursor: hand;" +
                        "-fx-effect: dropshadow(gaussian, " + couleur + ", 10, 0, 2, 4);"
        ));
    }

    private String getModeFromScenario(String nomScenario) {
        switch (nomScenario) {
            case "Mode Nuit": return "NUIT";
            case "Départ Bureau": return "TRAVAIL";
            case "Mode Vacances": return "VACANCES";
            default: return "NORMAL";
        }
    }

    private VBox creerColonneLogs() {
        VBox colonne = new VBox(20);
        colonne.setPrefWidth(500);

        // Section Logs
        VBox logsSection = new VBox(15);
        logsSection.setStyle(
                "-fx-background-color: rgba(255, 255, 255, 0.95);" +
                        "-fx-backdrop-filter: blur(20px);" +
                        "-fx-background-radius: 20px;" +
                        "-fx-effect: dropshadow(gaussian, rgba(0, 0, 0, 0.15), 25, 0, 0, 8);" +
                        "-fx-border-radius: 20px;" +
                        "-fx-border-color: rgba(255, 255, 255, 0.2);" +
                        "-fx-border-width: 1px;" +
                        "-fx-padding: 25px;"
        );

        HBox headerLogs = new HBox();
        headerLogs.setAlignment(Pos.CENTER_LEFT);

        Label titreLogs = new Label("📊 JOURNAL IA - ACTIVITÉ EN TEMPS RÉEL");
        titreLogs.setStyle(
                "-fx-font-size: 18px;" +
                        "-fx-font-weight: 700;" +
                        "-fx-text-fill: #0f172a;" +
                        "-fx-padding: 0 0 10px 0;" +
                        "-fx-border-color: #c7d2fe;" +
                        "-fx-border-width: 0 0 1px 0;"
        );

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button btnEffacer = new Button("🗑️ EFFACER");
        appliquerStyleBoutonSmallDashboard(btnEffacer, "#94a3b8");
        btnEffacer.setOnAction(e -> effacerLogs());

        headerLogs.getChildren().addAll(titreLogs, spacer, btnEffacer);

        logArea = new TextArea();
        logArea.setStyle(
                "-fx-background-color: #0f172a;" +
                        "-fx-text-fill: #e2e8f0;" +
                        "-fx-font-family: 'Consolas', 'Monaco', 'JetBrains Mono', monospace;" +
                        "-fx-font-size: 12px;" +
                        "-fx-background-radius: 12px;" +
                        "-fx-border-radius: 12px;" +
                        "-fx-border-color: #334155;" +
                        "-fx-border-width: 1px;" +
                        "-fx-control-inner-background: #0f172a;" +
                        "-fx-effect: dropshadow(gaussian, rgba(0, 0, 0, 0.2), 8, 0, 2, 2);"
        );
        logArea.setPrefHeight(300);
        logArea.setEditable(false);

        logsSection.getChildren().addAll(headerLogs, logArea);

        // Section Contrôles IA
        VBox controlesSection = creerSectionControles();

        colonne.getChildren().addAll(logsSection, controlesSection);
        return colonne;
    }

    private VBox creerSectionControles() {
        VBox section = new VBox(15);
        section.setStyle(
                "-fx-background-color: rgba(255, 255, 255, 0.95);" +
                        "-fx-backdrop-filter: blur(20px);" +
                        "-fx-background-radius: 20px;" +
                        "-fx-effect: dropshadow(gaussian, rgba(0, 0, 0, 0.15), 25, 0, 0, 8);" +
                        "-fx-border-radius: 20px;" +
                        "-fx-border-color: rgba(255, 255, 255, 0.2);" +
                        "-fx-border-width: 1px;" +
                        "-fx-padding: 25px;"
        );

        Label titre = new Label("🎛️ CONTRÔLES IA");
        titre.setStyle(
                "-fx-font-size: 18px;" +
                        "-fx-font-weight: 700;" +
                        "-fx-text-fill: #0f172a;" +
                        "-fx-padding: 0 0 15px 0;" +
                        "-fx-border-color: #c7d2fe;" +
                        "-fx-border-width: 0 0 1px 0;"
        );

        HBox controles = new HBox(12);
        controles.setAlignment(Pos.CENTER);
        controles.setStyle("-fx-padding: 10px 0;");

        btnDemoAuto = new Button("🤖 DÉMO AUTOMATIQUE");
        appliquerStyleBoutonDashboard(btnDemoAuto, "#10b981");
        btnDemoAuto.setOnAction(e -> toggleDemoAutomatique());

        Button btnArreterIA = new Button("⏹️ ARRÊTER IA");
        appliquerStyleBoutonDashboard(btnArreterIA, "#ef4444");
        btnArreterIA.setOnAction(e -> arreterIA());

        Button btnFermer = new Button("🚪 FERMER");
        appliquerStyleBoutonSecondaireDashboard(btnFermer);
        btnFermer.setOnAction(e -> {
            arreterDemo();
            stage.close();
        });

        controles.getChildren().addAll(btnDemoAuto, btnArreterIA, btnFermer);

        // Indicateur statut démo
        HBox statutContainer = new HBox(10);
        statutContainer.setAlignment(Pos.CENTER);
        statutContainer.setStyle("-fx-padding: 10px 0 0 0;");

        Label labelStatut = new Label("État:");
        labelStatut.setStyle(
                "-fx-font-size: 13px;" +
                        "-fx-text-fill: #64748b;" +
                        "-fx-font-weight: 600;"
        );

        Label statutDemo = new Label(demoActive ? "🟢 ACTIVE" : "🔴 INACTIVE");
        statutDemo.setStyle(
                "-fx-font-size: 13px;" +
                        "-fx-font-weight: 800;" +
                        "-fx-text-fill: " + (demoActive ? "#10b981" : "#ef4444") + ";" +
                        "-fx-background-color: rgba(255, 255, 255, 0.1);" +
                        "-fx-padding: 6px 12px;" +
                        "-fx-background-radius: 8px;" +
                        "-fx-border-color: " + (demoActive ? "#10b981" : "#ef4444") + ";" +
                        "-fx-border-width: 1px;" +
                        "-fx-border-radius: 8px;"
        );

        statutContainer.getChildren().addAll(labelStatut, statutDemo);

        section.getChildren().addAll(titre, controles, statutContainer);
        return section;
    }

    private void appliquerStyleBoutonSmallDashboard(Button bouton, String couleur) {
        bouton.setStyle(
                "-fx-background-color: rgba(255, 255, 255, 0.1);" +
                        "-fx-text-fill: #475569;" +
                        "-fx-border-color: #e2e8f0;" +
                        "-fx-border-radius: 8px;" +
                        "-fx-padding: 8px 16px;" +
                        "-fx-font-weight: 600;" +
                        "-fx-font-size: 11px;" +
                        "-fx-cursor: hand;" +
                        "-fx-transition: all 0.2s ease;"
        );

        bouton.setOnMouseEntered(e -> bouton.setStyle(
                "-fx-background-color: rgba(255, 255, 255, 0.2);" +
                        "-fx-text-fill: #0f172a;" +
                        "-fx-border-color: #c7d2fe;" +
                        "-fx-border-radius: 8px;" +
                        "-fx-padding: 8px 16px;" +
                        "-fx-font-weight: 600;" +
                        "-fx-font-size: 11px;" +
                        "-fx-cursor: hand;" +
                        "-fx-effect: dropshadow(gaussian, rgba(99, 102, 241, 0.1), 5, 0, 2, 4);" +
                        "-fx-translate-y: -1px;"
        ));

        bouton.setOnMouseExited(e -> bouton.setStyle(
                "-fx-background-color: rgba(255, 255, 255, 0.1);" +
                        "-fx-text-fill: #475569;" +
                        "-fx-border-color: #e2e8f0;" +
                        "-fx-border-radius: 8px;" +
                        "-fx-padding: 8px 16px;" +
                        "-fx-font-weight: 600;" +
                        "-fx-font-size: 11px;" +
                        "-fx-cursor: hand;" +
                        "-fx-transition: all 0.2s ease;"
        ));
    }

    private void appliquerStyleBoutonSecondaireDashboard(Button bouton) {
        bouton.setStyle(
                "-fx-background-color: transparent;" +
                        "-fx-text-fill: #64748b;" +
                        "-fx-border-color: #e2e8f0;" +
                        "-fx-border-radius: 12px;" +
                        "-fx-padding: 12px 24px;" +
                        "-fx-font-weight: 600;" +
                        "-fx-font-size: 13px;" +
                        "-fx-cursor: hand;" +
                        "-fx-transition: all 0.2s ease;"
        );

        bouton.setOnMouseEntered(e -> bouton.setStyle(
                "-fx-background-color: rgba(99, 102, 241, 0.08);" +
                        "-fx-text-fill: #6366f1;" +
                        "-fx-border-color: #c7d2fe;" +
                        "-fx-border-radius: 12px;" +
                        "-fx-padding: 12px 24px;" +
                        "-fx-font-weight: 600;" +
                        "-fx-font-size: 13px;" +
                        "-fx-cursor: hand;" +
                        "-fx-effect: dropshadow(gaussian, rgba(99, 102, 241, 0.1), 5, 0, 1, 2);"
        ));
    }

    private void creerFooter(BorderPane root) {
        HBox footer = new HBox();
        footer.setStyle(
                "-fx-background-color: rgba(255, 255, 255, 0.95);" +
                        "-fx-backdrop-filter: blur(20px);" +
                        "-fx-border-color: rgba(255, 255, 255, 0.15);" +
                        "-fx-border-width: 1px 0 0 0;" +
                        "-fx-padding: 15px 30px;" +
                        "-fx-effect: dropshadow(gaussian, rgba(0, 0, 0, 0.1), 20, 0, 0, -5);"
        );
        footer.setAlignment(Pos.CENTER);

        int nbPieces = maisonControleur.getMaison().getPieces().obtenirToutesLesPieces().size();
        int nbAppareils = maisonControleur.getMaison().getAppareils().obtenirTousLesAppareils().size();
        //double consommation = maisonControleur.obtenirConsommationEnergie();

       // Label stats = new Label("📊 " + nbPieces + " pièces • " + nbAppareils + " appareils • " +
        //        String.format("%.2f", consommation) + " kWh");
        /*stats.setStyle(
                "-fx-font-size: 14px;" +
                        "-fx-text-fill: #64748b;" +
                        "-fx-font-weight: 600;" +
                        "-fx-letter-spacing: 0.3px;"
        );*//*

        //footer.getChildren().add(stats);
        root.setBottom(footer);
    }

    // === MÉTHODES FONCTIONNELLES ===

    private void activerScenario(String nomScenario, String mode) {
        ajouterLog("🎯 Activation du scénario: " + nomScenario);

        try {
            Maison.ModeExploitation modeEnum = convertirMode(mode);
            maisonControleur.changerMode(modeEnum);

            // Actions spécifiques selon le scénario
            switch (nomScenario) {
                case "Retour Maison":
                    ajouterLog("💡 Lumières salon allumées");
                    ajouterLog("❄️ Climatisation ajustée à 22°C");
                    ajouterLog("🎵 Musique d'accueil activée");
                    break;

                case "Mode Nuit":
                    ajouterLog("🌙 Lumières baissées progressivement");
                    ajouterLog("🔒 Portes vérifiées et sécurisées");
                    ajouterLog("🔇 Mode silence activé");
                    break;

                case "Départ Bureau":
                    ajouterLog("⚡ Tous les appareils éteints");
                    ajouterLog("🚨 Alarme activée");
                    ajouterLog("💡 Mode économie d'énergie");
                    break;

                case "Cinéma Maison":
                    ajouterLog("🎬 Lumières tamisées à 20%");
                    ajouterLog("📺 Home cinéma activé");
                    ajouterLog("🌡️ Climatisation optimisée");
                    break;

                case "Réveil Matin":
                    ajouterLog("☀️ Lumières progression 0-100%");
                    ajouterLog("🌤️ Météo du jour affichée");
                    ajouterLog("☕ Machine à café activée");
                    break;

                case "Mode Vacances":
                    ajouterLog("🔐 Mode sécurité maximal");
                    ajouterLog("👤 Simulation présence aléatoire");
                    ajouterLog("💡 Économie d'énergie activée");
                    break;
            }

            ajouterLog("✅ Scénario '" + nomScenario + "' exécuté avec succès");
            ajouterLog("🏠 Mode maison: " + maisonControleur.getMaison().getModeExploitation());
            ajouterLog("⚡ Consommation: " + String.format("%.2f", maisonControleur.obtenirConsommationEnergie()) + " kWh");

            // Mettre à jour le statut
            statutIALabel.setText(getModeActuel().toUpperCase());
            statutIALabel.setStyle(
                    "-fx-font-size: 14px;" +
                            "-fx-font-weight: 800;" +
                            "-fx-text-fill: " + getModeColor(getModeActuel()) + ";" +
                            "-fx-background-color: rgba(255, 255, 255, 0.1);" +
                            "-fx-padding: 8px 16px;" +
                            "-fx-background-radius: 12px;" +
                            "-fx-border-color: " + getModeColor(getModeActuel()) + ";" +
                            "-fx-border-width: 2px;" +
                            "-fx-border-radius: 12px;" +
                            "-fx-effect: dropshadow(gaussian, " + getModeColor(getModeActuel()) + ", 10, 0.3, 0, 0);"
            );

        } catch (Exception e) {
            ajouterLog("❌ Erreur lors de l'activation: " + e.getMessage());
        }
    }

    private Maison.ModeExploitation convertirMode(String mode) {
        switch (mode) {
            case "NUIT": return Maison.ModeExploitation.NUIT;
            case "TRAVAIL": return Maison.ModeExploitation.TRAVAIL;
            case "VACANCES": return Maison.ModeExploitation.VACANCES;
            case "ECONOMIE": return Maison.ModeExploitation.ECONOMIE;
            default: return Maison.ModeExploitation.NORMAL;
        }
    }

    private String getModeActuel() {
        Maison.ModeExploitation mode = maisonControleur.getMaison().getModeExploitation();
        switch (mode) {
            case NUIT: return "NUIT";
            case TRAVAIL: return "TRAVAIL";
            case VACANCES: return "VACANCES";
            case ECONOMIE: return "ECONOMIE";
            default: return "NORMAL";
        }
    }

    private String getModeColor(String mode) {
        switch (mode) {
            case "ECONOMIE": return "#10b981";
            case "TRAVAIL": return "#f59e0b";
            case "NUIT": return "#6366f1";
            case "VACANCES": return "#8b5cf6";
            case "NORMAL": return "#64748b";
            default: return "#6366f1";
        }
    }

    private void ajouterLog(String message) {
        String timestamp = java.time.LocalTime.now().format(java.time.format.DateTimeFormatter.ofPattern("HH:mm:ss"));
        Platform.runLater(() -> {
            logArea.appendText("[" + timestamp + "] " + message + "\n");
            logArea.setScrollTop(Double.MAX_VALUE);
        });
    }

    private void effacerLogs() {
        logArea.clear();
        ajouterLog("🗑️ Journal effacé par l'utilisateur");
    }

    private void demarrerDemoAutomatique() {
        if (timelineDemo != null) {
            timelineDemo.stop();
        }

        demoActive = true;
        btnDemoAuto.setText("⏹️ ARRÊTER DÉMO");
        ajouterLog("🤖 Démo automatique démarrée");

        timelineDemo = new Timeline(
                new KeyFrame(Duration.seconds(4), e -> simulerActionIA("☀️ 6h00:  Lever de soleil détecté - Adaptation en cours")),
                new KeyFrame(Duration.seconds(8), e -> simulerActionIA("💡 Allumage progressif des lumières matinales")),
                new KeyFrame(Duration.seconds(12), e -> simulerActionIA("❄️ Ajustement climatisation: optimisation confort")),
                new KeyFrame(Duration.seconds(24), e -> simulerActionIA(" Mode 'Préparation matinale' activé")),
                new KeyFrame(Duration.seconds(28), e -> simulerActionIA("toute la famille sort vers le travail/école")),
                new KeyFrame(Duration.seconds(32), e -> simulerActionIA(" 8h30 - Activation mode sécurité")),
                new KeyFrame(Duration.seconds(36), e -> simulerActionIA("12h30 - Sami rentre ")),
                new KeyFrame(Duration.seconds(40), e -> simulerActionIA("13h00 -Mr Ahmed regarde la télévision")),
                new KeyFrame(Duration.seconds(44), e -> simulerActionIA("14h00 -Mr Ahmed repart")),
                new KeyFrame(Duration.seconds(40), e -> simulerActionIA("les appareils du salon sont actives")),
                new KeyFrame(Duration.seconds(40), e -> simulerActionIA("14h20 -Mr Ahmed pose un question au assistant ia au etat de la salon")),
                new KeyFrame(Duration.seconds(40), e -> simulerActionIA("les appareils du salon sont desactives")),
                new KeyFrame(Duration.seconds(48), e -> simulerActionIA("16h00 - Madame Asma et Emma rentrent")),
                new KeyFrame(Duration.seconds(52), e -> simulerActionIA("Mdm Asma est dans la cuisine , tous les appareils sont allumés ")),
                new KeyFrame(Duration.seconds(56), e -> simulerActionIA("Emna allume sa chambre ")),
                new KeyFrame(Duration.seconds(60), e -> simulerActionIA("18h00 -toute la famille est présente ")),
                new KeyFrame(Duration.seconds(64), e -> simulerActionIA("les factures sont payées ")),
                new KeyFrame(Duration.seconds(64), e -> simulerActionIA("19h00 - Heure du dîner")),
                new KeyFrame(Duration.seconds(68), e -> simulerActionIA("22h00 - Début de la routine nocturne")),
                new KeyFrame(Duration.seconds(72), e -> simulerActionIA("23h00 - Maison en mode nuit ")),
                new KeyFrame(Duration.seconds(72), e -> simulerActionIA("Mr Ahmed ouvre la fenetre demo ")),
                new KeyFrame(Duration.seconds(76), e -> simulerActionIA("Cycle démo terminé - Redémarrage..."))
        );
        timelineDemo.setCycleCount(Timeline.INDEFINITE);
        timelineDemo.play();
    }

    private double calculerEconomies(double consommation) {
        // Calculer les économies réalisées
        return Math.round((consommation * 0.07) * 100.0) / 100.0;
    }

    private void simulerActionIA(String action) {
        ajouterLog(action);
    }

    private void toggleDemoAutomatique() {
        if (demoActive) {
            arreterDemo();
        } else {
            demarrerDemoAutomatique();
        }
    }

    private void arreterDemo() {
        if (timelineDemo != null) {
            timelineDemo.stop();
            timelineDemo = null;
        }
        demoActive = false;
        btnDemoAuto.setText("🤖 DÉMO AUTOMATIQUE");
        ajouterLog("⏹️ Démo automatique arrêtée");
    }

    private void arreterIA() {
        arreterDemo();
        ajouterLog("🛑 Arrêt manuel de l'IA demandé");
        ajouterLog("💤 Système IA complètement arrêté");

        try {
            maisonControleur.changerMode(Maison.ModeExploitation.NORMAL);
            statutIALabel.setText("NORMAL");
            statutIALabel.setStyle(
                    "-fx-font-size: 14px;" +
                            "-fx-font-weight: 800;" +
                            "-fx-text-fill: #64748b;" +
                            "-fx-background-color: rgba(255, 255, 255, 0.1);" +
                            "-fx-padding: 8px 16px;" +
                            "-fx-background-radius: 12px;" +
                            "-fx-border-color: #64748b;" +
                            "-fx-border-width: 2px;" +
                            "-fx-border-radius: 12px;" +
                            "-fx-effect: dropshadow(gaussian, #64748b, 10, 0.3, 0, 0);"
            );
            ajouterLog("🏠 Mode maison réinitialisé: NORMAL");
        } catch (Exception e) {
            ajouterLog("❌ Impossible de réinitialiser le mode: " + e.getMessage());
        }
    }
}
  */