package vue;

import controleur.MaisonControleur;
import dao.AppareilDAO;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.chart.PieChart;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import modele.Maison;
import modele.appareils.*;
import service.SynchronisationAppareilsService;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Fenêtre de gestion des appareils - VERSION AVANCÉE AVEC MODES ET DURÉE DE VIE
 */
public class FenetreAppareils {
    private final Maison maison;
    private MaisonControleur maisonControleur;
    private Stage stage;
    private FlowPane grilleAppareils;
    private String filtreActuel = "Tous";
    private TextField rechercheField;
    private ComboBox<String> modeCombo;
    private Label statistiquesLabel;
    private Map<String, LocalDate> datesInstallation = new HashMap<>();
    private Map<String, Integer> dureeVieLumieres = new HashMap<>();

    private final SynchronisationAppareilsService syncService;
    // Référence au dashboard pour la mise à jour
    private DashboardPrincipal dashboard;

    public FenetreAppareils(Maison maison) {
        this.maison = maison;
        this.maisonControleur = null;
        this.syncService = new SynchronisationAppareilsService(maison);
        this.dashboard = null;
        initialiserDureesDeVie();
        syncService.demarrerSynchronisation();
    }

    public FenetreAppareils(Maison maison, DashboardPrincipal dashboard) {
        this.maison = maison;
        this.dashboard = dashboard;
        this.syncService = new SynchronisationAppareilsService(maison);
        initialiserDureesDeVie();
        syncService.demarrerSynchronisation();
    }

    private void initialiserDureesDeVie() {
        LocalDate aujourdhui = LocalDate.now();
        for (Appareil appareil : maison.getAppareils().obtenirTousLesAppareils()) {
            datesInstallation.put(appareil.getId(), aujourdhui.minusMonths((long) (Math.random() * 12)));

            if (appareil instanceof Lumiere) {
                dureeVieLumieres.put(appareil.getId(), (int) (Math.random() * 15000) + 10000);
            }
        }
    }

    public void afficher() {
        stage = new Stage();
        stage.setTitle("🎛️ Gestion des Appareils Intelligents - Smart Home System");

        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: #f8fafc; " +
                "-fx-font-family: 'Segoe UI', system-ui, sans-serif;");
        root.setPrefSize(1300, 850);

        creerHeaderAvance(root);
        creerContenuPrincipalAvance(root);
        creerFooterAvance(root);

        var scene = new Scene(root);
        stage.setScene(scene);
        stage.show();
        stage.centerOnScreen();
    }

    private void creerHeaderAvance(BorderPane root) {
        VBox header = new VBox(15);
        header.setStyle("-fx-background-color: white; -fx-padding: 20px 30px; " +
                "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 10, 0, 0, 3);");

        // Première ligne : Logo et titre
        HBox ligne1 = new HBox(20);
        ligne1.setAlignment(Pos.CENTER_LEFT);

        Label logo = new Label("📱");
        logo.setStyle("-fx-font-size: 32px;");

        VBox titleBox = new VBox(2);
        Label mainTitle = new Label("Gestion des Appareils Intelligents");
        mainTitle.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");

        Label subTitle = new Label("Configurez et gérez tous vos appareils connectés");
        subTitle.setStyle("-fx-font-size: 13px; -fx-text-fill: #7f8c8d;");
        titleBox.getChildren().addAll(mainTitle, subTitle);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        // Statistiques rapides
        statistiquesLabel = new Label();
        statistiquesLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #4F46E5;");
        mettreAJourStatistiques();

        ligne1.getChildren().addAll(logo, titleBox, spacer, statistiquesLabel);

        // Deuxième ligne : Recherche et filtres
        HBox ligne2 = new HBox(15);
        ligne2.setAlignment(Pos.CENTER_LEFT);

        rechercheField = new TextField();
        rechercheField.setPromptText("🔍 Rechercher un appareil par nom, pièce ou type...");
        rechercheField.setStyle("-fx-background-color: #f1f5f9; -fx-background-radius: 20; " +
                "-fx-padding: 10 20; -fx-pref-width: 300;");
        rechercheField.textProperty().addListener((obs, oldVal, newVal) -> filtrerEtAfficher(newVal.toLowerCase()));

        // Sélecteur de mode
        Label modeLabel = new Label("Mode d'exploitation:");
        modeLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #64748b;");

        modeCombo = new ComboBox<>();
        modeCombo.getItems().addAll("Tous", "Mode Normal", "Mode Nuit", "Mode Vacances");
        modeCombo.setValue("Tous");
        modeCombo.setStyle("-fx-background-color: #f1f5f9; -fx-background-radius: 20; " +
                "-fx-padding: 8 15; -fx-pref-width: 200;");
        modeCombo.setOnAction(e -> filtrerEtAfficher(rechercheField.getText().toLowerCase()));

        // Bouton appliquer mode
        Button btnAppliquerMode = new Button("🔄 Appliquer Mode");
        btnAppliquerMode.setStyle("-fx-background-color: #6366f1; -fx-text-fill: white; " +
                "-fx-background-radius: 20; -fx-padding: 8 16; -fx-font-weight: bold; -fx-cursor: hand;");
        btnAppliquerMode.setOnAction(e -> appliquerModeSelectionne());

        ligne2.getChildren().addAll(rechercheField, modeLabel, modeCombo, btnAppliquerMode);

        header.getChildren().addAll(ligne1, ligne2);
        root.setTop(header);
    }

    private void mettreAJourStatistiques() {
        int total = maison.getAppareils().obtenirTousLesAppareils().size();
        int actifs = (int) maison.getAppareils().obtenirTousLesAppareils().stream()
                .filter(Appareil::estActif).count();

        double consommation = calculerConsommationTotale();

        // Ajouter un indicateur visuel de consommation
        String emojiConsommation = "⚡";
        if (consommation > 10) emojiConsommation = "⚡🔥";
        else if (consommation < 2) emojiConsommation = "⚡✅";

        statistiquesLabel.setText(String.format("📊 %d/%d actifs • %s %.3f kWh",
                actifs, total, emojiConsommation, consommation));
    }

    private double calculerConsommationTotale() {
        double consommation = 0.0;
        for (Appareil appareil : maison.getAppareils().obtenirTousLesAppareils()) {
            if (appareil.estActif()) {
                consommation += appareil.getConsommation();
            }
        }
        return consommation;
    }

    private void appliquerModeSelectionne() {
        String modeSelectionne = modeCombo.getValue();
        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setTitle("Application du Mode");
        confirmation.setHeaderText("Appliquer le mode: " + modeSelectionne);
        confirmation.setContentText("Êtes-vous sûr de vouloir appliquer ce mode à tous les appareils ?");

        Optional<ButtonType> result = confirmation.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            int appareilsModifies = 0;

            switch (modeSelectionne) {
                case "Mode Normal":
                    appareilsModifies = appliquerModeNormal();
                    break;
                case "Mode Nuit":
                    appareilsModifies = appliquerModeNuit();
                    break;
                case "Mode Vacances":
                    appareilsModifies = appliquerModeVacances();
                    break;
            }

            // Mettre à jour le dashboard
            mettreAJourDashboardComplet(appareilsModifies, modeSelectionne);
        }
    }

    private int appliquerModeNormal() {
        int appareilsModifies = 0;
        // Mode normal : ne change que les paramètres, pas les états
        for (Appareil appareil : maison.getAppareils().obtenirTousLesAppareils()) {
            boolean modifie = false;

            if (appareil instanceof Lumiere l) {
                if (l.getLuminosite() != 70) {
                    l.setLuminosite(70);
                    modifie = true;
                }
            } else if (appareil instanceof Climatisation) {
                Climatisation c = (Climatisation) appareil;
                if (c.getTemperatureConsigne() != 22 || c.getMode() != Climatisation.Mode.REFROIDIR) {
                    c.setTemperatureConsigne(22);
                    c.setMode(Climatisation.Mode.REFROIDIR);
                    modifie = true;
                }
            } else if (appareil instanceof Television) {
                Television tv = (Television) appareil;
                if (tv.getVolume() != 50) {
                    tv.setVolume(50);
                    modifie = true;
                }
            }

            if (modifie) {
                appareilsModifies++;
            }
        }
        return appareilsModifies;
    }

    private int appliquerModeNuit() {
        int appareilsModifies = 0;

        for (Appareil appareil : maison.getAppareils().obtenirTousLesAppareils()) {
            String type = appareil.getType().toLowerCase();
            boolean etatInitial = appareil.estActif();

            if (type.contains("lumiere")) {
                // Toutes les lumières sont éteintes
                if (etatInitial) {
                    appareil.desactiver();
                    appareilsModifies++;
                }
            } else if (type.contains("camera")) {
                // Les caméras doivent être allumées
                if (!etatInitial) {
                    appareil.activer();
                    appareilsModifies++;
                }
            } else if (type.contains("climatisation")) {
                // Les climatiseurs doivent être allumés
                if (!etatInitial) {
                    appareil.activer();
                    appareilsModifies++;
                }
                // Ajuster la température pour la nuit
                if (appareil instanceof Climatisation) {
                    ((Climatisation) appareil).setTemperatureConsigne(20);
                    ((Climatisation) appareil).setMode(Climatisation.Mode.REFROIDIR);
                }
            } else {
                // Tous les autres appareils sont éteints
                if (etatInitial) {
                    appareil.desactiver();
                    appareilsModifies++;
                }
            }
        }
        return appareilsModifies;
    }

    private int appliquerModeVacances() {
        int appareilsModifies = 0;

        for (Appareil appareil : maison.getAppareils().obtenirTousLesAppareils()) {
            String type = appareil.getType().toLowerCase();
            boolean etatInitial = appareil.estActif();

            if (type.contains("camera")) {
                // Les caméras doivent être allumées
                if (!etatInitial) {
                    appareil.activer();
                    appareilsModifies++;
                }
            } else {
                // Tous les autres appareils sont éteints
                if (etatInitial) {
                    appareil.desactiver();
                    appareilsModifies++;
                }
            }
        }
        return appareilsModifies;
    }

    private void creerContenuPrincipalAvance(BorderPane root) {
        VBox content = new VBox(15);
        content.setPadding(new Insets(20));

        HBox controlesRapides = creerControlesRapides();
        HBox filtres = creerFiltresAvances();
        ScrollPane scrollPane = creerGrilleAppareilsAvancee();

        content.getChildren().addAll(controlesRapides, filtres, scrollPane);
        root.setCenter(content);
    }

    private HBox creerControlesRapides() {
        HBox controles = new HBox(10);
        controles.setAlignment(Pos.CENTER_LEFT);

        Label titre = new Label("Actions rapides:");
        titre.setStyle("-fx-font-weight: bold; -fx-text-fill: #64748b;");

        // Bouton "Tout éteindre" seulement
        Button btnAllOff = new Button("🔌 Tout éteindre");
        btnAllOff.setStyle("-fx-background-color: #ef4444; -fx-text-fill: white; " +
                "-fx-background-radius: 20; -fx-padding: 8 16; -fx-font-weight: bold; -fx-cursor: hand;");
        btnAllOff.setOnAction(e -> {
            int compteur = 0;
            for (Appareil appareil : maison.getAppareils().obtenirTousLesAppareils()) {
                if (appareil.estActif()) {
                    appareil.desactiver();
                    compteur++;
                }
            }
            mettreAJourDashboardComplet(compteur, "Tout éteindre");
        });

        Button btnVerifierDureeVie = new Button("📅 Vérifier durée de vie");
        btnVerifierDureeVie.setStyle("-fx-background-color: #f59e0b; -fx-text-fill: white; " +
                "-fx-background-radius: 20; -fx-padding: 8 16; -fx-font-weight: bold; -fx-cursor: hand;");
        btnVerifierDureeVie.setOnAction(e -> verifierDureesDeVie());

        controles.getChildren().addAll(titre, btnAllOff, btnVerifierDureeVie);
        return controles;
    }

    private HBox creerFiltresAvances() {
        HBox filtres = new HBox(10);
        filtres.setAlignment(Pos.CENTER_LEFT);

        Label titre = new Label("Filtrer par:");
        titre.setStyle("-fx-font-weight: bold; -fx-text-fill: #64748b;");

        String[][] filtresData = {
                {"Tous", "🔘 Tous"},
                {"Lumiere", "💡 Lumières"},
                {"Climatisation", "❄️ Climatisations"},
                {"Television", "📺 Télévisions"},
                {"Camera", "📷 Caméras"},
                {"PorteIntelligente", "🔒 Portes"},
                {"Actifs", "🟢 Actifs"},
                {"Inactifs", "🔴 Inactifs"}
        };

        ToggleGroup filtreGroup = new ToggleGroup();
        for (String[] filtre : filtresData) {
            ToggleButton btn = new ToggleButton(filtre[1]);
            btn.setUserData(filtre[0]);
            btn.setToggleGroup(filtreGroup);
            btn.setStyle(getFiltreButtonStyle(false));

            btn.selectedProperty().addListener((obs, oldVal, newVal) -> {
                if (newVal) {
                    filtreActuel = (String) btn.getUserData();
                    filtrerEtAfficher(rechercheField.getText().toLowerCase());
                    btn.setStyle(getFiltreButtonStyle(true));
                } else {
                    btn.setStyle(getFiltreButtonStyle(false));
                }
            });

            filtres.getChildren().add(btn);
        }

        if (!filtres.getChildren().isEmpty()) {
            ((ToggleButton) filtres.getChildren().get(0)).setSelected(true);
        }
        return filtres;
    }

    private String getFiltreButtonStyle(boolean selected) {
        if (selected) {
            return "-fx-background-color: #6366f1; -fx-text-fill: white; -fx-background-radius: 20; " +
                    "-fx-padding: 8 16; -fx-font-weight: bold; -fx-cursor: hand;";
        } else {
            return "-fx-background-color: #f1f5f9; -fx-text-fill: #475569; -fx-background-radius: 20; " +
                    "-fx-padding: 8 16; -fx-font-weight: bold; -fx-cursor: hand;";
        }
    }

    private ScrollPane creerGrilleAppareilsAvancee() {
        grilleAppareils = new FlowPane();
        grilleAppareils.setHgap(20);
        grilleAppareils.setVgap(20);
        grilleAppareils.setPadding(new Insets(10));
        grilleAppareils.setAlignment(Pos.TOP_CENTER);

        filtrerEtAfficher("");

        ScrollPane scrollPane = new ScrollPane(grilleAppareils);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background-color: transparent; -fx-border-color: transparent;");

        return scrollPane;
    }

    private void filtrerEtAfficher(String recherche) {
        List<Appareil> appareils = maison.getAppareils().obtenirTousLesAppareils().stream()
                .filter(this::filtreParType)
                .filter(this::filtreParEtat)
                .filter(a -> filtreParRecherche(a, recherche))
                .collect(Collectors.toList());

        afficherAppareils(appareils);
    }

    private boolean filtreParType(Appareil appareil) {
        if (filtreActuel.equals("Tous") || filtreActuel.equals("Actifs") || filtreActuel.equals("Inactifs")) {
            return true;
        }

        String type = appareil.getType().toLowerCase();
        switch (filtreActuel) {
            case "Lumiere": return type.contains("lumiere");
            case "Climatisation": return type.contains("climatisation");
            case "Television": return type.contains("television");
            case "Camera": return type.contains("camera");
            case "PorteIntelligente": return type.contains("porte");
            default: return true;
        }
    }

    private boolean filtreParEtat(Appareil appareil) {
        switch (filtreActuel) {
            case "Actifs": return appareil.estActif();
            case "Inactifs": return !appareil.estActif();
            default: return true;
        }
    }

    private boolean filtreParRecherche(Appareil appareil, String recherche) {
        if (recherche == null || recherche.isEmpty()) return true;

        return appareil.getNom().toLowerCase().contains(recherche) ||
                appareil.getId().toLowerCase().contains(recherche) ||
                appareil.getType().toLowerCase().contains(recherche) ||
                (appareil.getPiece() != null && appareil.getPiece().toLowerCase().contains(recherche));
    }

    private void afficherAppareils(List<Appareil> appareils) {
        Platform.runLater(() -> {
            grilleAppareils.getChildren().clear();

            if (appareils.isEmpty()) {
                Label aucunAppareil = new Label("Aucun appareil trouvé");
                aucunAppareil.setStyle("-fx-font-size: 16px; -fx-text-fill: #94a3b8; -fx-padding: 40px;");
                grilleAppareils.getChildren().add(aucunAppareil);
                return;
            }

            for (Appareil appareil : appareils) {
                VBox carte = creerCarteAppareilAvancee(appareil);
                grilleAppareils.getChildren().add(carte);
            }
        });
    }

    private VBox creerCarteAppareilAvancee(Appareil appareil) {
        VBox carte = new VBox(12);
        carte.setStyle("-fx-background-color: white; -fx-background-radius: 12; " +
                "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 10, 0, 2, 4); " +
                "-fx-padding: 15; -fx-pref-width: 300; -fx-cursor: hand;");

        // En-tête avec icône et état
        HBox header = new HBox(10);
        header.setAlignment(Pos.CENTER_LEFT);

        VBox etatBox = new VBox(2);
        Label statutLabel = new Label(appareil.estActif() ? "🟢 ACTIF" : "🔴 INACTIF");
        statutLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 12px; -fx-text-fill: " +
                (appareil.estActif() ? "#10b981" : "#ef4444") + ";");

        Label iconLabel = new Label(getIconeAppareil(appareil));
        iconLabel.setStyle("-fx-font-size: 24px;");

        etatBox.getChildren().addAll(statutLabel, iconLabel);

        // Informations de l'appareil
        VBox infoBox = new VBox(5);
        Label nomLabel = new Label(appareil.getNom());
        nomLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");

        Label typeLabel = new Label("Type: " + appareil.getType());
        typeLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #64748b;");

        String piece = appareil.getPiece();
        Label pieceLabel = new Label("Pièce: " + (piece != null && !piece.isEmpty() ? piece : "Non assigné"));
        pieceLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #64748b;");

        infoBox.getChildren().addAll(nomLabel, typeLabel, pieceLabel);

        header.getChildren().addAll(etatBox, infoBox);

        // Détails spécifiques
        Label detailsLabel = new Label(getDetailsAppareil(appareil));
        detailsLabel.setStyle("-fx-font-size: 13px; -fx-text-fill: #475569; -fx-wrap-text: true;");

        // Indicateur de durée de vie (pour les lumières)
        if (appareil instanceof Lumiere) {
            String dureeVieInfo = getDureeVieInfo(appareil);
            if (dureeVieInfo != null) {
                Label dureeVieLabel = new Label(dureeVieInfo);
                dureeVieLabel.setStyle("-fx-font-size: 11px; -fx-text-fill: #f59e0b; -fx-font-weight: bold;");
                carte.getChildren().add(dureeVieLabel);
            }
        }

        // Actions
        HBox actions = new HBox(10);
        Button btnToggle = new Button(appareil.estActif() ? "🔴 Éteindre" : "🟢 Allumer");
        btnToggle.setStyle("-fx-background-color: " + (appareil.estActif() ? "#ef4444" : "#10b981") +
                "; -fx-text-fill: white; -fx-background-radius: 8; -fx-padding: 6 12; " +
                "-fx-font-size: 12px; -fx-font-weight: bold; -fx-cursor: hand;");

        btnToggle.setOnAction(e -> {
            try {
                if (appareil.estActif()) {
                    appareil.desactiver();
                } else {
                    appareil.activer();
                }
                mettreAJourStatistiques();
                filtrerEtAfficher(rechercheField.getText().toLowerCase());
            } catch (Exception ex) {
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setTitle("Erreur");
                alert.setContentText("Erreur: " + ex.getMessage());
                alert.show();
            }
        });

        Button btnReglages = new Button("⚙️");
        btnReglages.setStyle("-fx-background-color: #3b82f6; -fx-text-fill: white; " +
                "-fx-background-radius: 8; -fx-padding: 6 10; -fx-font-size: 12px; -fx-cursor: hand;");
        btnReglages.setOnAction(e -> ouvrirReglages(appareil));

        // Bouton spécial pour les portes
        if (appareil instanceof PorteIntelligente) {
            Button btnPorte = new Button(appareil.estActif() ? "🔒 Fermer" : "🔓 Ouvrir");
            btnPorte.setStyle("-fx-background-color: #8b5cf6; -fx-text-fill: white; " +
                    "-fx-background-radius: 8; -fx-padding: 6 12; -fx-font-size: 12px; -fx-cursor: hand;");
            btnPorte.setOnAction(e -> {
                try {
                    if (appareil.estActif()) {
                        appareil.desactiver(); // Fermer la porte
                        btnPorte.setText("🔓 Ouvrir");
                    } else {
                        appareil.activer(); // Ouvrir la porte
                        btnPorte.setText("🔒 Fermer");
                    }

                    // Mettre à jour les détails immédiatement
                    filtrerEtAfficher(rechercheField.getText().toLowerCase());
                    mettreAJourStatistiques();
                } catch (Exception ex) {
                    Alert alert = new Alert(Alert.AlertType.ERROR);
                    alert.setTitle("Erreur Porte");
                    alert.setContentText("Erreur avec la porte: " + ex.getMessage());
                    alert.show();
                }
            });
            actions.getChildren().add(btnPorte);
        }

        actions.getChildren().addAll(btnToggle, btnReglages);

        carte.getChildren().addAll(header, new Separator(), detailsLabel, new Separator(), actions);

        // Effet hover
        final String baseStyle = carte.getStyle();
        carte.setOnMouseEntered(e ->
                carte.setStyle(baseStyle +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.2), 15, 0, 4, 6); " +
                        "-fx-translate-y: -2px;")
        );
        carte.setOnMouseExited(e -> carte.setStyle(baseStyle));

        return carte;
    }

    private String getIconeAppareil(Appareil appareil) {
        if (appareil instanceof Lumiere) return "💡";
        if (appareil instanceof Climatisation) return "❄️";
        if (appareil instanceof Television) return "📺";
        if (appareil instanceof Camera) return "📷";
        if (appareil instanceof PorteIntelligente) return "🚪";
        return "⚙️";
    }

    private String getDetailsAppareil(Appareil appareil) {
        StringBuilder details = new StringBuilder();

        if (appareil instanceof Lumiere) {
            Lumiere l = (Lumiere) appareil;
            details.append("Luminosité: ").append(l.getLuminosite()).append("%\n");
        } else if (appareil instanceof Climatisation) {
            Climatisation c = (Climatisation) appareil;
            details.append("Température: ").append(c.getTemperatureConsigne()).append("°C\n");
            details.append("Mode: ").append(c.getMode()).append("\n");
        } else if (appareil instanceof Television) {
            Television tv = (Television) appareil;
            details.append("Canal: ").append(tv.getCanalActuel()).append("\n");
            details.append("Volume: ").append(tv.getVolume()).append("%\n");
        } else if (appareil instanceof Camera) {
            Camera cam = (Camera) appareil;
            details.append("Enregistrement: ").append(cam.estEnEnregistrement() ? "Activé" : "Désactivé").append("\n");
        } else if (appareil instanceof PorteIntelligente) {
            PorteIntelligente porte = (PorteIntelligente) appareil;
            details.append("État: ").append(porte.estActif() ? "Ouverte" : "Fermée").append("\n");
            details.append("Verrouillage: ").append(Boolean.parseBoolean(porte.getTypeVerrou()) ? "Verrouillée" : "Déverrouillée").append("\n");
        }

        if (datesInstallation.containsKey(appareil.getId())) {
            LocalDate installation = datesInstallation.get(appareil.getId());
            long jours = ChronoUnit.DAYS.between(installation, LocalDate.now());
            details.append("Installé il y a: ").append(jours).append(" jours");
        }

        return details.toString();
    }

    private String getDureeVieInfo(Appareil appareil) {
        if (appareil instanceof Lumiere && dureeVieLumieres.containsKey(appareil.getId())) {
            int dureeVieTotale = dureeVieLumieres.get(appareil.getId());
            int heuresUtilisees = (int) (Math.random() * dureeVieTotale);
            int pourcentage = (heuresUtilisees * 100) / dureeVieTotale;

            if (pourcentage > 80) {
                return "⚠️ Durée de vie: " + pourcentage + "% - À remplacer bientôt!";
            } else if (pourcentage > 50) {
                return "ℹ️ Durée de vie: " + pourcentage + "%";
            }
        }
        return null;
    }

    private void verifierDureesDeVie() {
        StringBuilder rapport = new StringBuilder();
        rapport.append("🔍 Rapport des durées de vie des appareils:\n\n");

        int aRemplacer = 0;
        int aSurveiller = 0;

        for (Appareil appareil : maison.getAppareils().obtenirTousLesAppareils()) {
            if (appareil instanceof Lumiere && dureeVieLumieres.containsKey(appareil.getId())) {
                int dureeVieTotale = dureeVieLumieres.get(appareil.getId());
                int heuresUtilisees = (int) (Math.random() * dureeVieTotale);
                int pourcentage = (heuresUtilisees * 100) / dureeVieTotale;

                if (pourcentage > 80) {
                    rapport.append("❌ ").append(appareil.getNom()).append(": ").append(pourcentage).append("% - À remplacer!\n");
                    aRemplacer++;
                } else if (pourcentage > 50) {
                    rapport.append("⚠️ ").append(appareil.getNom()).append(": ").append(pourcentage).append("% - À surveiller\n");
                    aSurveiller++;
                }
            }

            if (datesInstallation.containsKey(appareil.getId())) {
                LocalDate installation = datesInstallation.get(appareil.getId());
                long mois = ChronoUnit.MONTHS.between(installation, LocalDate.now());
                if (mois > 36) {
                    rapport.append("📅 ").append(appareil.getNom()).append(": Installé il y a ").append(mois).append(" mois\n");
                }
            }
        }

        if (rapport.length() == "🔍 Rapport des durées de vie des appareils:\n\n".length()) {
            rapport.append("✅ Tous les appareils sont en bon état!");
        } else {
            rapport.append("\n📊 Résumé:\n");
            rapport.append("• À remplacer: ").append(aRemplacer).append("\n");
            rapport.append("• À surveiller: ").append(aSurveiller).append("\n");
            rapport.append("• En bon état: ").append(maison.getAppareils().obtenirTousLesAppareils().size() - aRemplacer - aSurveiller);
        }

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Durée de vie des appareils");
        alert.setHeaderText("Rapport d'état des appareils");
        alert.setContentText(rapport.toString());
        alert.getDialogPane().setPrefSize(400, 300);
        alert.showAndWait();
    }

    private void ouvrirReglages(Appareil appareil) {
        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle("Réglages: " + appareil.getNom());
        dialog.setHeaderText("Configurez " + appareil.getType());

        VBox content = new VBox(15);
        content.setPadding(new Insets(20));
        content.setPrefWidth(400);

        if (appareil instanceof Lumiere) {
            Lumiere l = (Lumiere) appareil;

            Label label = new Label("Luminosité:");
            label.setStyle("-fx-font-weight: bold;");

            HBox sliderBox = new HBox(10);
            sliderBox.setAlignment(Pos.CENTER_LEFT);

            Slider slider = new Slider(0, 100, l.getLuminosite());
            slider.setShowTickLabels(true);
            slider.setShowTickMarks(true);
            slider.setMajorTickUnit(25);
            slider.setBlockIncrement(5);
            slider.setPrefWidth(250);

            Label valueLabel = new Label(l.getLuminosite() + "%");
            valueLabel.setStyle("-fx-font-weight: bold; -fx-min-width: 50px;");

            slider.valueProperty().addListener((obs, oldVal, newVal) ->
                    valueLabel.setText(newVal.intValue() + "%")
            );

            sliderBox.getChildren().addAll(slider, valueLabel);

            content.getChildren().addAll(label, sliderBox);

        } else if (appareil instanceof Climatisation) {
            Climatisation c = (Climatisation) appareil;

            Label modeLabel = new Label("Mode:");
            modeLabel.setStyle("-fx-font-weight: bold;");

            ComboBox<Climatisation.Mode> modeCombo = new ComboBox<>();
            modeCombo.getItems().addAll(Climatisation.Mode.values());
            modeCombo.setValue(c.getMode());
            modeCombo.setPrefWidth(200);

            Label tempLabel = new Label("Température (°C):");
            tempLabel.setStyle("-fx-font-weight: bold;");

            HBox tempBox = new HBox(10);
            tempBox.setAlignment(Pos.CENTER_LEFT);

            Spinner<Double> tempSpinner = new Spinner<>(10.0, 35.0, c.getTemperatureConsigne(), 0.5);
            tempSpinner.setEditable(true);
            tempSpinner.setPrefWidth(150);

            Label tempUnit = new Label("°C");
            tempUnit.setStyle("-fx-font-weight: bold;");

            tempBox.getChildren().addAll(tempSpinner, tempUnit);

            content.getChildren().addAll(modeLabel, modeCombo, tempLabel, tempBox);

        } else if (appareil instanceof Television) {
            Television tv = (Television) appareil;

            Label volLabel = new Label("Volume:");
            volLabel.setStyle("-fx-font-weight: bold;");

            HBox volBox = new HBox(10);
            volBox.setAlignment(Pos.CENTER_LEFT);

            Slider volSlider = new Slider(0, 100, tv.getVolume());
            volSlider.setShowTickLabels(true);
            volSlider.setPrefWidth(250);

            Label volValue = new Label(tv.getVolume() + "%");
            volValue.setStyle("-fx-font-weight: bold;");

            volSlider.valueProperty().addListener((obs, oldVal, newVal) ->
                    volValue.setText(newVal.intValue() + "%")
            );

            volBox.getChildren().addAll(volSlider, volValue);

            Label canalLabel = new Label("Canal:");
            canalLabel.setStyle("-fx-font-weight: bold;");

            try {
                Spinner<Integer> canalSpinner = new Spinner<>(1, 999, Integer.parseInt(tv.getCanalActuel()));
                canalSpinner.setEditable(true);
                canalSpinner.setPrefWidth(100);
                content.getChildren().addAll(volLabel, volBox, canalLabel, canalSpinner);
            } catch (NumberFormatException e) {
                content.getChildren().addAll(volLabel, volBox);
            }
        }

        ButtonType btnOk = new ButtonType("OK", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(btnOk, ButtonType.CANCEL);
        dialog.getDialogPane().setContent(content);

        dialog.setResultConverter(buttonType -> {
            if (buttonType == btnOk) {
                if (appareil instanceof Lumiere) {
                    Lumiere l = (Lumiere) appareil;
                    Slider slider = (Slider) ((HBox) content.getChildren().get(1)).getChildren().get(0);
                    l.setLuminosite((int) slider.getValue());
                } else if (appareil instanceof Climatisation) {
                    Climatisation c = (Climatisation) appareil;
                    ComboBox<Climatisation.Mode> modeCombo = (ComboBox<Climatisation.Mode>) content.getChildren().get(1);
                    Spinner<Double> tempSpinner = (Spinner<Double>) ((HBox) content.getChildren().get(3)).getChildren().get(0);
                    c.setMode(modeCombo.getValue());
                    c.setTemperatureConsigne(tempSpinner.getValue());
                } else if (appareil instanceof Television) {
                    Television tv = (Television) appareil;
                    Slider volSlider = (Slider) ((HBox) content.getChildren().get(1)).getChildren().get(0);
                    tv.setVolume((int) volSlider.getValue());
                }
                mettreAJourStatistiques();
                filtrerEtAfficher(rechercheField.getText().toLowerCase());
            }
            return null;
        });

        dialog.showAndWait();
    }

    private void creerFooterAvance(BorderPane root) {
        HBox footer = new HBox(15);
        footer.setPadding(new Insets(20));
        footer.setAlignment(Pos.CENTER_RIGHT);
        footer.setStyle("-fx-background-color: white; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 10, 0, 0, -3);");

        // Bouton pour le pie chart
        Button btnPieChart = new Button("📊 Consommation");
        btnPieChart.setStyle("-fx-background-color: #8b5cf6; -fx-text-fill: white; " +
                "-fx-background-radius: 8; -fx-padding: 10 20; -fx-font-weight: bold; -fx-cursor: hand;");
        btnPieChart.setOnAction(e -> afficherPieChartConsommation());

        Button btnAjouter = new Button("➕ Ajouter un appareil");
        btnAjouter.setStyle("-fx-background-color: #10b981; -fx-text-fill: white; " +
                "-fx-background-radius: 8; -fx-padding: 10 20; -fx-font-weight: bold; -fx-cursor: hand;");
        btnAjouter.setOnAction(e -> {
            System.out.println("DEBUG: Tentative d'ouverture du dialog d'ajout");
            try {
                ouvrirDialogAjoutAppareilAvance();
                System.out.println("DEBUG: Dialog d'ajout appelé avec succès");
            } catch (Exception ex) {
                System.err.println("DEBUG: Erreur lors de l'ouverture du dialog: " + ex.getMessage());
                ex.printStackTrace();
                Alert error = new Alert(Alert.AlertType.ERROR);
                error.setTitle("Erreur");
                error.setContentText("Impossible d'ouvrir le dialog: " + ex.getMessage());
                error.show();
            }
        });

        Button btnRafraichir = new Button("🔄 Rafraîchir");
        btnRafraichir.setStyle("-fx-background-color: #3b82f6; -fx-text-fill: white; " +
                "-fx-background-radius: 8; -fx-padding: 10 20; -fx-font-weight: bold; -fx-cursor: hand;");
        btnRafraichir.setOnAction(e -> {
            filtrerEtAfficher(rechercheField.getText().toLowerCase());
            mettreAJourStatistiques();
        });

        Button btnFermer = new Button("Fermer");
        btnFermer.setStyle("-fx-background-color: #94a3b8; -fx-text-fill: white; " +
                "-fx-background-radius: 8; -fx-padding: 10 20; -fx-font-weight: bold; -fx-cursor: hand;");
        btnFermer.setOnAction(e -> fermer());

        footer.getChildren().addAll(btnPieChart, btnAjouter, btnRafraichir, btnFermer);
        root.setBottom(footer);
    }

    public void fermer() {
        if (syncService != null && syncService.estActif()) {
            syncService.arreterSynchronisation();
            System.out.println("⏹️ Synchronisation arrêtée pour FenetreAppareils");
        }
        if (stage != null) {
            stage.close();
        }
    }

    // ============ MÉTHODES POUR LE PIE CHART ============

    private PieChart creerPieChartConsommation() {
        PieChart pieChart = new PieChart();
        pieChart.setTitle("Répartition de la consommation des appareils actifs");
        pieChart.setLabelsVisible(true);
        pieChart.setLegendVisible(true);
        pieChart.setPrefSize(400, 400);

        // Calculer la consommation par type d'appareil
        Map<String, Double> consommationParType = calculerConsommationParType();

        // Ajouter les données au pie chart
        for (Map.Entry<String, Double> entry : consommationParType.entrySet()) {
            if (entry.getValue() > 0) {
                PieChart.Data slice = new PieChart.Data(
                        entry.getKey() + " (" + String.format("%.2f", entry.getValue()) + " kWh)",
                        entry.getValue()
                );
                pieChart.getData().add(slice);
            }
        }

        // Ajouter des couleurs personnalisées et des tooltips
        int i = 0;
        String[] colors = {"#6366f1", "#10b981", "#f59e0b", "#ef4444", "#8b5cf6", "#3b82f6"};

        for (PieChart.Data data : pieChart.getData()) {
            // Ajouter un tooltip
            data.getNode().setOnMouseEntered(e -> {
                data.getNode().setStyle("-fx-cursor: hand;");
            });

            // Ajouter une couleur
            if (i < colors.length) {
                data.getNode().setStyle("-fx-pie-color: " + colors[i] + "; -fx-cursor: hand;");
            }
            i++;
        }

        return pieChart;
    }

    private Map<String, Double> calculerConsommationParType() {
        Map<String, Double> consommationParType = new HashMap<>();

        for (Appareil appareil : maison.getAppareils().obtenirTousLesAppareils()) {
            if (appareil.estActif()) {
                String type = appareil.getType();
                double consommation = 0.0;

                if (appareil instanceof Lumiere) {
                    consommation = 0.05 * (((Lumiere) appareil).getLuminosite() / 100.0);
                } else if (appareil instanceof Climatisation) {
                    consommation = 1.5;
                } else if (appareil instanceof Television) {
                    consommation = 0.3;
                } else if (appareil instanceof Camera) {
                    consommation = 0.2;
                } else if (appareil instanceof PorteIntelligente) {
                    consommation = 0.05;
                } else {
                    consommation = 0.1;
                }

                consommationParType.put(
                        type,
                        consommationParType.getOrDefault(type, 0.0) + consommation
                );
            }
        }

        return consommationParType;
    }

    private void afficherPieChartConsommation() {
        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle("📊 Analyse de consommation");
        dialog.setHeaderText("Répartition de la consommation des appareils actifs");

        // Créer le contenu
        VBox content = new VBox(20);
        content.setPadding(new Insets(20));
        content.setAlignment(Pos.CENTER);

        // Créer le pie chart
        PieChart pieChart = creerPieChartConsommation();

        // Ajouter des statistiques
        int totalAppareilsActifs = (int) maison.getAppareils().obtenirTousLesAppareils().stream()
                .filter(Appareil::estActif).count();
        double consommationTotale = calculerConsommationTotale();

        Label statsLabel = new Label(String.format(
                "📊 %d appareil(s) actif(s) • ⚡ Consommation totale: %.3f kWh",
                totalAppareilsActifs, consommationTotale
        ));
        statsLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #4F46E5;");

        // Ajouter des conseils d'économie
        Label conseilsLabel = new Label();
        conseilsLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #64748b; -fx-wrap-text: true;");
        conseilsLabel.setPrefWidth(400);

        if (consommationTotale > 10) {
            conseilsLabel.setText("💡 Conseil: Votre consommation est élevée. Pensez à éteindre les appareils inutilisés.");
        } else if (consommationTotale > 5) {
            conseilsLabel.setText("💡 Conseil: Votre consommation est moyenne. Optimisez l'utilisation des climatisations.");
        } else {
            conseilsLabel.setText("💡 Conseil: Votre consommation est bonne. Continuez ainsi !");
        }

        content.getChildren().addAll(statsLabel, pieChart, conseilsLabel);

        ButtonType btnFermer = new ButtonType("Fermer", ButtonBar.ButtonData.CANCEL_CLOSE);
        dialog.getDialogPane().getButtonTypes().add(btnFermer);
        dialog.getDialogPane().setContent(content);
        dialog.getDialogPane().setPrefSize(500, 600);

        dialog.showAndWait();
    }

    private void ouvrirDialogAjoutAppareilAvance() {
        Dialog<Map<String, Object>> dialog = new Dialog<>();
        dialog.setTitle("➕ Ajouter un nouvel appareil");
        dialog.setHeaderText("Configurez votre nouvel appareil");

        GridPane grid = new GridPane();
        grid.setHgap(15);
        grid.setVgap(15);
        grid.setPadding(new Insets(20));
        grid.setPrefWidth(500);

        // Type d'appareil
        Label typeLabel = new Label("Type d'appareil:");
        typeLabel.setStyle("-fx-font-weight: bold;");
        ComboBox<String> typeCombo = new ComboBox<>();
        ObservableList<String> types = FXCollections.observableArrayList(
                "Lumiere", "Climatisation", "Television", "Camera", "PorteIntelligente"
        );
        typeCombo.setItems(types);
        typeCombo.setPromptText("Sélectionnez un type");
        typeCombo.setPrefWidth(200);

        // Nom
        Label nomLabel = new Label("Nom:");
        nomLabel.setStyle("-fx-font-weight: bold;");
        TextField nomField = new TextField();
        nomField.setPromptText("Ex: Lampe salon");

        // ID
        Label idLabel = new Label("ID unique:");
        idLabel.setStyle("-fx-font-weight: bold;");
        TextField idField = new TextField();
        idField.setPromptText("Ex: lum_salon_01");

        // Pièce
        Label pieceLabel = new Label("Pièce:");
        pieceLabel.setStyle("-fx-font-weight: bold;");
        ComboBox<String> pieceCombo = new ComboBox<>();
        ObservableList<String> pieces = FXCollections.observableArrayList(
                "Salon", "Cuisine", "Chambre", "Salle de bain", "Bureau",
                "Jardin", "Garage", "Couloir", "Entrée", "Non assigné"
        );
        pieceCombo.setItems(pieces);
        pieceCombo.setValue("Non assigné");
        pieceCombo.setPrefWidth(150);

        // Paramètres spécifiques
        VBox paramsBox = new VBox(10);
        paramsBox.setVisible(false);
        paramsBox.setManaged(false);

        // Stockage des contrôles spécifiques
        Map<String, Control> specificControls = new HashMap<>();

        grid.add(typeLabel, 0, 0);
        grid.add(typeCombo, 1, 0);
        grid.add(nomLabel, 0, 1);
        grid.add(nomField, 1, 1);
        grid.add(idLabel, 0, 2);
        grid.add(idField, 1, 2);
        grid.add(pieceLabel, 0, 3);
        grid.add(pieceCombo, 1, 3);
        grid.add(paramsBox, 0, 4, 2, 1);

        // Gérer le changement de type
        typeCombo.valueProperty().addListener((obs, oldVal, newVal) -> {
            paramsBox.getChildren().clear();
            specificControls.clear();
            paramsBox.setVisible(newVal != null);
            paramsBox.setManaged(newVal != null);

            if (newVal != null) {
                switch (newVal) {
                    case "Lumiere":
                        Label lumLabel = new Label("Luminosité initiale (%):");
                        lumLabel.setStyle("-fx-font-weight: bold;");
                        HBox lumBox = new HBox(10);
                        lumBox.setAlignment(Pos.CENTER_LEFT);

                        Slider lumSlider = new Slider(0, 100, 70);
                        lumSlider.setShowTickLabels(true);
                        lumSlider.setShowTickMarks(true);
                        lumSlider.setMajorTickUnit(25);
                        lumSlider.setPrefWidth(150);

                        Label lumValue = new Label("70%");
                        lumValue.setStyle("-fx-font-weight: bold;");

                        lumSlider.valueProperty().addListener((o, ov, nv) ->
                                lumValue.setText(String.format("%.0f%%", nv)));

                        lumBox.getChildren().addAll(lumSlider, lumValue);
                        paramsBox.getChildren().addAll(lumLabel, lumBox);
                        specificControls.put("luminosite", lumSlider);
                        break;

                    case "Climatisation":
                        Label tempLabel = new Label("Température initiale (°C):");
                        tempLabel.setStyle("-fx-font-weight: bold;");
                        HBox tempBox = new HBox(10);
                        tempBox.setAlignment(Pos.CENTER_LEFT);

                        Spinner<Double> tempSpinner = new Spinner<>(10.0, 35.0, 22.0, 0.5);
                        tempSpinner.setEditable(true);
                        tempSpinner.setPrefWidth(100);

                        Label tempUnit = new Label("°C");
                        tempUnit.setStyle("-fx-font-weight: bold;");

                        tempBox.getChildren().addAll(tempSpinner, tempUnit);

                        Label modeLabel = new Label("Mode initial:");
                        modeLabel.setStyle("-fx-font-weight: bold;");
                        ComboBox<String> modeCombo = new ComboBox<>();
                        modeCombo.getItems().addAll("CHAUFFER", "REFROIDIR", "VENTILER");
                        modeCombo.setValue("REFROIDIR");
                        modeCombo.setPrefWidth(150);

                        paramsBox.getChildren().addAll(tempLabel, tempBox, modeLabel, modeCombo);
                        specificControls.put("temperature", tempSpinner);
                        specificControls.put("mode", modeCombo);
                        break;

                    case "Television":
                        Label volLabel = new Label("Volume initial (%):");
                        volLabel.setStyle("-fx-font-weight: bold;");
                        HBox volBox = new HBox(10);
                        volBox.setAlignment(Pos.CENTER_LEFT);

                        Slider volSlider = new Slider(0, 100, 50);
                        volSlider.setShowTickLabels(true);
                        volSlider.setPrefWidth(150);

                        Label volValue = new Label("50%");
                        volValue.setStyle("-fx-font-weight: bold;");

                        volSlider.valueProperty().addListener((o, ov, nv) ->
                                volValue.setText(String.format("%.0f%%", nv)));

                        volBox.getChildren().addAll(volSlider, volValue);
                        paramsBox.getChildren().addAll(volLabel, volBox);
                        specificControls.put("volume", volSlider);
                        break;

                    case "Camera":
                        Label qualiteLabel = new Label("Qualité vidéo:");
                        qualiteLabel.setStyle("-fx-font-weight: bold;");
                        ComboBox<String> qualiteCombo = new ComboBox<>();
                        qualiteCombo.getItems().addAll("HD", "Full HD", "4K");
                        qualiteCombo.setValue("HD");
                        qualiteCombo.setPrefWidth(150);
                        paramsBox.getChildren().addAll(qualiteLabel, qualiteCombo);
                        specificControls.put("qualite", qualiteCombo);
                        break;

                    case "PorteIntelligente":
                        Label etatLabel = new Label("État initial:");
                        etatLabel.setStyle("-fx-font-weight: bold;");
                        ComboBox<String> etatCombo = new ComboBox<>();
                        etatCombo.getItems().addAll("Ouverte", "Fermée");
                        etatCombo.setValue("Fermée");
                        etatCombo.setPrefWidth(150);
                        paramsBox.getChildren().addAll(etatLabel, etatCombo);
                        specificControls.put("etat", etatCombo);
                        break;
                }
            }
        });

        ButtonType btnAjouter = new ButtonType("Ajouter", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(btnAjouter, ButtonType.CANCEL);
        dialog.getDialogPane().setContent(grid);

        Node btnOk = dialog.getDialogPane().lookupButton(btnAjouter);

        // Écouteurs pour validation
        Runnable validateFields = () -> {
            boolean isValid = typeCombo.getValue() != null && !typeCombo.getValue().isEmpty() &&
                    !nomField.getText().trim().isEmpty() &&
                    !idField.getText().trim().isEmpty();

            if (btnOk != null) {
                btnOk.setDisable(!isValid);
            }
        };

        typeCombo.valueProperty().addListener((obs, oldVal, newVal) -> validateFields.run());
        nomField.textProperty().addListener((obs, oldVal, newVal) -> validateFields.run());
        idField.textProperty().addListener((obs, oldVal, newVal) -> validateFields.run());

        // Désactiver le bouton initialement
        validateFields.run();

        dialog.setResultConverter(buttonType -> {
            if (buttonType == btnAjouter) {
                Map<String, Object> result = new HashMap<>();
                result.put("type", typeCombo.getValue());
                result.put("nom", nomField.getText().trim());
                result.put("id", idField.getText().trim());
                result.put("piece", pieceCombo.getValue());
                result.put("specificControls", new HashMap<>(specificControls));
                return result;
            }
            return null;
        });

        Optional<Map<String, Object>> result = dialog.showAndWait();
        result.ifPresent(params -> {
            try {
                Appareil nouvelAppareil = null;
                String type = (String) params.get("type");
                String nom = (String) params.get("nom");
                String id = (String) params.get("id");
                String piece = (String) params.get("piece");
                Map<String, Control> controls = (Map<String, Control>) params.get("specificControls");

                System.out.println("🔄 [DEBUG] Création appareil - Type: " + type + ", Nom: " + nom + ", ID: " + id + ", Pièce: " + piece);

                switch (type) {
                    case "Lumiere":
                        Lumiere lumiere = new Lumiere(id, nom, piece);
                        Slider lumSlider = (Slider) controls.get("luminosite");
                        if (lumSlider != null) {
                            lumiere.setLuminosite((int) lumSlider.getValue());
                        }
                        nouvelAppareil = lumiere;
                        break;

                    case "Climatisation":
                        Climatisation clim = new Climatisation(id, nom, piece);
                        Spinner<Double> tempSpinner = (Spinner<Double>) controls.get("temperature");
                        ComboBox<String> modeCombo = (ComboBox<String>) controls.get("mode");
                        if (tempSpinner != null) {
                            clim.setTemperatureConsigne(tempSpinner.getValue());
                        }
                        if (modeCombo != null) {
                            try {
                                clim.setMode(Climatisation.Mode.valueOf(modeCombo.getValue()));
                            } catch (IllegalArgumentException e) {
                                clim.setMode(Climatisation.Mode.REFROIDIR);
                            }
                        }
                        nouvelAppareil = clim;
                        break;

                    case "Television":
                        Television tv = new Television(id, nom, piece);
                        Slider volSlider = (Slider) controls.get("volume");
                        if (volSlider != null) {
                            tv.setVolume((int) volSlider.getValue());
                        }
                        nouvelAppareil = tv;
                        break;

                    case "Camera":
                        Camera cam = new Camera(id, nom);
                        nouvelAppareil = cam;
                        break;

                    case "PorteIntelligente":
                        PorteIntelligente porte = new PorteIntelligente(id, nom);
                        ComboBox<String> etatCombo = (ComboBox<String>) controls.get("etat");
                        if (etatCombo != null && "Ouverte".equals(etatCombo.getValue())) {
                            porte.activer();
                        } else {
                            porte.desactiver();
                        }
                        nouvelAppareil = porte;
                        break;
                }

                if (nouvelAppareil != null) {
                    maison.getAppareils().ajouterAppareil(nouvelAppareil);
                    datesInstallation.put(id, LocalDate.now());

                    if (nouvelAppareil instanceof Lumiere) {
                        dureeVieLumieres.put(id, (int) (Math.random() * 15000) + 10000);
                    }

                    // Sauvegarder dans la base de données
                    try {
                        boolean sauvegardeResultat = AppareilDAO.sauvegarderAppareil(nouvelAppareil, piece);

                        Platform.runLater(() -> {
                            // Rafraîchir la liste des appareils
                            filtrerEtAfficher(rechercheField.getText().toLowerCase());

                            // Mettre à jour les statistiques
                            mettreAJourStatistiques();

                            // Afficher message de succès
                            Alert success = new Alert(Alert.AlertType.INFORMATION);
                            success.setTitle("✅ Succès");
                            success.setHeaderText("Appareil ajouté avec succès");

                            String message = String.format(
                                    "L'appareil '%s' a été ajouté à la pièce: %s\n" +
                                            "Type: %s\nID: %s",
                                    nom, piece, type, id
                            );

                            if (sauvegardeResultat) {
                                message += "\n✅ Sauvegardé dans la base de données";
                            } else {
                                message += "\n⚠️ Attention: Non sauvegardé en base de données";
                            }

                            success.setContentText(message);
                            success.show();

                            // Rafraîchir aussi via le service de synchronisation
                            syncService.synchroniserMaintenant();
                        });
                    } catch (Exception e) {
                        Platform.runLater(() -> {
                            Alert error = new Alert(Alert.AlertType.ERROR);
                            error.setTitle("❌ Erreur de sauvegarde");
                            error.setHeaderText("Appareil ajouté localement mais erreur de base de données");
                            error.setContentText("Erreur: " + e.getMessage());
                            error.show();
                        });
                    }
                }
            } catch (Exception e) {
                Platform.runLater(() -> {
                    Alert error = new Alert(Alert.AlertType.ERROR);
                    error.setTitle("❌ Erreur d'ajout");
                    error.setHeaderText("Impossible d'ajouter l'appareil");
                    error.setContentText("Erreur: " + e.getMessage());
                    error.show();
                });
            }
        });
    }

    private void mettreAJourDashboardComplet(int appareilsModifies, String operation) {
        // 1. Mettre à jour les statistiques
        mettreAJourStatistiques();

        // 2. Rafraîchir l'affichage
        filtrerEtAfficher(rechercheField.getText().toLowerCase());

        // 3. Synchroniser avec la base de données
        syncService.synchroniserMaintenant();

        // 4. Afficher un message de confirmation
        Platform.runLater(() -> {
            Alert info = new Alert(Alert.AlertType.INFORMATION);
            info.setTitle("✅ Opération réussie");
            info.setHeaderText("Mode " + operation + " appliqué");
            info.setContentText(String.format(
                    "%d appareil(s) modifié(s) avec succès.\n\n" +
                            "Le mode '%s' a été appliqué à tous les appareils concernés.",
                    appareilsModifies, operation
            ));
            info.show();
        });
    }
}


