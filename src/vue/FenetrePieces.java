package vue;

import dao.PieceDAO;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.ButtonBar.ButtonData;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import javafx.beans.value.ChangeListener;

import modele.Maison;
import modele.appareils.*;
import modele.exceptions.PieceIntrouvableException;
import modele.pieces.*;
import service.SynchronisationAppareilsService;

import java.util.*;
import java.util.stream.Collectors;

public class FenetrePieces {
    private final Maison maison;
    private final SynchronisationAppareilsService syncService;
    private Stage stage;
    private FlowPane grillePieces;
    private TextField rechercheField;
    private ComboBox<String> typePieceCombo;
    private Label statistiquesLabel;

    // Pièces fixes de la maison - CORRIGÉ : 7 pièces
    private static final String[] PIECES_FIXES = {
            "Cuisine", "Jardin", "Chambre parent", "Couloir", "Chambre enfant", "Salle de bain", "Salon"
    };

    // Appareils par pièce - CORRIGÉ
    private static final Map<String, String[]> APPAREILS_PAR_PIECE = Map.of(
            "Chambre parent", new String[] {
                    "Lumière Chambre", "Clim Chambre"
            },
            "Chambre enfant", new String[] {
                    "TV Chambre", "Lumière Chambre"
            },
            "Cuisine", new String[] {
                    "Lumière Cuisine", "Porte Cuisine"
            },
            "Jardin", new String[] {
                    "Caméra Sécurité"
            },
            "Couloir", new String[] {
                    "Lumière Couloir", "TV Samsung 4K"
            },
            "Salle de bain", new String[] {
                    "Lumière Salle de Bain"
            },
            "Salon", new String[] {
                    "Lumière Salon", "Clim Salon"
            });

    public FenetrePieces(Maison maison) {
        this.maison = maison;
        this.syncService = new SynchronisationAppareilsService(maison);
        creerPiecesFixes();
        synchroniserAppareilsAvecPieces();
    }

    /**
     * Créer les pièces fixes de la maison
     */
    private void creerPiecesFixes() {
        System.out.println("🏠 Création des pièces fixes de la maison...");

        try {
            // Liste des pièces à garder (uniquement les 7 pièces fixées)
            Set<String> piecesAGarder = new HashSet<>(Arrays.asList(PIECES_FIXES));

            // Obtenir une copie de la liste des pièces existantes
            List<Piece> piecesExistantes = new ArrayList<>(maison.getPieces().obtenirToutesLesPieces());

            // Supprimer TOUTES les pièces existantes pour repartir à zéro
            for (Piece piece : piecesExistantes) {
                maison.getPieces().obtenirToutesLesPieces().remove(piece);
                System.out.println("🗑️ Pièce supprimée: " + piece.getNom());
            }
        } catch (Exception e) {
            System.err.println("⚠️ Erreur lors du nettoyage: " + e.getMessage());
        }

        // Créer UNIQUEMENT les 7 pièces fixées
        int idCounter = 1;
        for (String nomPiece : PIECES_FIXES) {
            try {
                String id = "piece_" + idCounter++;
                Piece nouvellePiece;

                // Créer la pièce selon son type
                if (nomPiece.equalsIgnoreCase("Chambre parent")) {
                    nouvellePiece = new Chambre(id, nomPiece);
                } else if (nomPiece.equalsIgnoreCase("Chambre enfant")) {
                    nouvellePiece = new Chambre(id, nomPiece);
                } else if (nomPiece.equalsIgnoreCase("Cuisine")) {
                    nouvellePiece = new Cuisine(id, nomPiece);
                } else if (nomPiece.equalsIgnoreCase("Couloir")) {
                    nouvellePiece = new Couloir(id, nomPiece);
                } else if (nomPiece.equalsIgnoreCase("Jardin")) {
                    nouvellePiece = new Couloir(id, nomPiece);
                } else if (nomPiece.equalsIgnoreCase("Salle de bain")) {
                    nouvellePiece = new SalleDebain(id, nomPiece);
                } else if (nomPiece.equalsIgnoreCase("Salon")) {
                    nouvellePiece = new Salon(id, nomPiece);
                } else {
                    nouvellePiece = new Chambre(id, nomPiece);
                }

                // Ajouter la pièce à la maison
                maison.ajouterPiece(nouvellePiece);
                System.out.println("✅ Pièce créée: " + nomPiece);
            } catch (Exception e) {
                System.err.println("❌ Erreur création pièce " + nomPiece + ": " + e.getMessage());
            }
        }

        // Associer les appareils aux pièces
        associerAppareilsAuxPieces();
    }

    /**
     * Associer les appareils existants aux pièces appropriées
     */
    private void associerAppareilsAuxPieces() {
        System.out.println("🔗 Association des appareils aux pièces...");

        try {
            for (Appareil appareil : maison.getAppareils().obtenirTousLesAppareils()) {
                // Chercher à quelle pièce cet appareil appartient
                String nomPiece = trouverPiecePourAppareil(appareil);

                if (nomPiece != null) {
                    // Mettre à jour l'appareil avec sa pièce
                    appareil.setPiece(nomPiece);
                    System.out.println("✅ Appareil '" + appareil.getNom() + "' associé à: " + nomPiece);
                }
            }

            // Synchroniser avec la base de données
            syncService.synchroniserMaintenant();

        } catch (Exception e) {
            System.err.println("❌ Erreur association appareils: " + e.getMessage());
        }
    }

    /**
     * Trouver la pièce appropriée pour un appareil
     */
    private String trouverPiecePourAppareil(Appareil appareil) {
        String nomAppareil = appareil.getNom().toLowerCase();

        System.out.println("🔍 Recherche pièce pour: " + appareil.getNom());

        // Chercher d'abord par correspondance exacte
        for (Map.Entry<String, String[]> entry : APPAREILS_PAR_PIECE.entrySet()) {
            String nomPiece = entry.getKey();
            String[] appareilsAttendus = entry.getValue();

            for (String appareilAttendu : appareilsAttendus) {
                if (nomAppareil.contains(appareilAttendu.toLowerCase())) {
                    System.out.println("   → Trouvé dans " + nomPiece + " via " + appareilAttendu);
                    return nomPiece;
                }
            }
        }

        // Règles spéciales pour les appareils problématiques
        if (nomAppareil.contains("tv samsung 4k") || nomAppareil.contains("tv samsung")) {
            System.out.println("   → TV Samsung 4K → Couloir");
            return "Couloir";
        }

        if (nomAppareil.contains("lumiere salle de bain")) {
            System.out.println("   → Lumière Salle de Bain → Salle de bain");
            return "Salle de bain";
        }

        if (nomAppareil.contains("lumiere chambre")) {
            // Déterminer si c'est pour parent ou enfant
            if (nomAppareil.contains("parent")) {
                System.out.println("   → Lumière Chambre → Chambre parent");
                return "Chambre parent";
            } else {
                System.out.println("   → Lumière Chambre → Chambre enfant");
                return "Chambre enfant";
            }
        }

        if (nomAppareil.contains("lumiere salon")) {
            System.out.println("   → Lumière Salon → Salon");
            return "Salon";
        }

        if (nomAppareil.contains("tv chambre")) {
            // Déterminer si c'est pour parent ou enfant
            if (nomAppareil.contains("parent")) {
                System.out.println("   → TV Chambre parent → Chambre parent");
                return "Chambre parent";
            } else {
                System.out.println("   → TV Chambre enfant → Chambre enfant");
                return "Chambre enfant";
            }
        }

        if (nomAppareil.contains("clim chambre")) {
            System.out.println("   → Clim Chambre → Chambre parent");
            return "Chambre parent";
        }

        if (nomAppareil.contains("clim salon")) {
            System.out.println("   → Clim Salon → Salon");
            return "Salon";
        }

        if (nomAppareil.contains("lumiere couloir")) {
            System.out.println("   → Lumière Couloir → Couloir");
            return "Couloir";
        }

        if (nomAppareil.contains("lumiere cuisine")) {
            System.out.println("   → Lumière Cuisine → Cuisine");
            return "Cuisine";
        }

        if (nomAppareil.contains("porte cuisine")) {
            System.out.println("   → Porte Cuisine → Cuisine");
            return "Cuisine";
        }

        if (nomAppareil.contains("camera securite") || nomAppareil.contains("camera")) {
            System.out.println("   → Caméra → Jardin");
            return "Jardin";
        }

        // Assignation par défaut basée sur le type d'appareil
        String typeAppareil = appareil.getType().toLowerCase();
        if (typeAppareil.contains("camera")) {
            return "Jardin";
        } else if (typeAppareil.contains("lumiere") && nomAppareil.contains("salle de bain")) {
            return "Salle de bain";
        } else if (typeAppareil.contains("porte")) {
            return "Cuisine";
        }

        System.out.println("   → Pièce par défaut: Couloir");
        return "Couloir";
    }

    public void afficher() {
        stage = new Stage();
        stage.setTitle("🏠 Gestion des Pièces - Smart Home System");

        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: #f8fafc; " +
                "-fx-font-family: 'Segoe UI', system-ui, sans-serif;");
        root.setPrefSize(1200, 800);

        // Synchroniser les appareils avec les pièces
        synchroniserAppareilsAvecPieces();

        creerHeader(root);
        creerContenuPrincipal(root);
        creerFooter(root);

        Scene scene = new Scene(root);
        stage.setScene(scene);
        stage.show();
        stage.centerOnScreen();

        // Démarrer la synchronisation automatique
        syncService.demarrerSynchronisation();
    }

    private void creerHeader(BorderPane root) {
        VBox header = new VBox(15);
        header.setStyle("-fx-background-color: white; -fx-padding: 20px 30px; " +
                "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 10, 0, 0, 3);");

        // Première ligne : Logo et titre
        HBox ligne1 = new HBox(20);
        ligne1.setAlignment(Pos.CENTER_LEFT);

        Label logo = new Label("🏠");
        logo.setStyle("-fx-font-size: 32px;");

        VBox titleBox = new VBox(2);
        Label mainTitle = new Label("Gestion des Pièces - Maison Statique");
        mainTitle.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");

        Label subTitle = new Label("Votre maison contient " + PIECES_FIXES.length + " pièces fixes");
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
        rechercheField.setPromptText("🔍 Rechercher une pièce par nom...");
        rechercheField.setStyle("-fx-background-color: #f1f5f9; -fx-background-radius: 20; " +
                "-fx-padding: 10 20; -fx-pref-width: 300;");
        rechercheField.textProperty().addListener((obs, oldVal, newVal) -> filtrerEtAfficher(newVal.toLowerCase()));

        // Filtre par type
        Label typeLabel = new Label("Filtrer par type:");
        typeLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #64748b;");

        typePieceCombo = new ComboBox<>();
        typePieceCombo.getItems().addAll("Toutes", "Chambre", "Cuisine", "Couloir", "Jardin", "Salle de bain", "Salon",
                "Autre");
        typePieceCombo.setValue("Toutes");
        typePieceCombo.setStyle("-fx-background-color: #f1f5f9; -fx-background-radius: 20; " +
                "-fx-padding: 8 15; -fx-pref-width: 200;");
        typePieceCombo.setOnAction(e -> filtrerEtAfficher(rechercheField.getText().toLowerCase()));

        ligne2.getChildren().addAll(rechercheField, typeLabel, typePieceCombo);

        header.getChildren().addAll(ligne1, ligne2);
        root.setTop(header);
    }

    private void mettreAJourStatistiques() {
        try {
            List<Appareil> tousLesAppareils = maison.getAppareils().obtenirTousLesAppareils();
            int totalAppareils = tousLesAppareils.size();
            int appareilsActifs = (int) tousLesAppareils.stream()
                    .filter(Appareil::estActif).count();

            // Compter uniquement les 7 pièces fixes
            int piecesAffichees = (int) maison.getPieces().obtenirToutesLesPieces().stream()
                    .filter(p -> p != null)
                    .filter(p -> estPieceValide(p.getNom()))
                    .count();

            statistiquesLabel.setText(String.format("📊 %d pièces • %d/%d appareils actifs",
                    piecesAffichees, appareilsActifs, totalAppareils));

        } catch (Exception e) {
            statistiquesLabel.setText("📊 Statistiques non disponibles");
        }
    }

    private boolean estPieceValide(String nomPiece) {
        String nom = nomPiece.toLowerCase();
        // Vérifier si c'est une des 7 pièces fixées
        for (String pieceFixe : PIECES_FIXES) {
            if (nom.equals(pieceFixe.toLowerCase())) {
                return true;
            }
        }
        return false;
    }

    private void creerContenuPrincipal(BorderPane root) {
        VBox content = new VBox(15);
        content.setPadding(new Insets(20));

        HBox controlesRapides = creerControlesRapides();
        ScrollPane scrollPane = creerGrillePieces();

        content.getChildren().addAll(controlesRapides, scrollPane);
        root.setCenter(content);
    }

    private HBox creerControlesRapides() {
        HBox controles = new HBox(10);
        controles.setAlignment(Pos.CENTER_LEFT);

        Label titre = new Label("Actions rapides:");
        titre.setStyle("-fx-font-weight: bold; -fx-text-fill: #64748b;");

        Button btnRafraichir = new Button("🔄 Rafraîchir");
        btnRafraichir.setStyle("-fx-background-color: #3b82f6; -fx-text-fill: white; " +
                "-fx-background-radius: 20; -fx-padding: 8 16; -fx-font-weight: bold; -fx-cursor: hand;");
        btnRafraichir.setOnAction(e -> {
            synchroniserAppareilsAvecPieces();
            filtrerEtAfficher(rechercheField.getText().toLowerCase());
            mettreAJourStatistiques();
            syncService.synchroniserMaintenant();
        });

        controles.getChildren().addAll(titre, btnRafraichir);
        return controles;
    }

    private ScrollPane creerGrillePieces() {
        grillePieces = new FlowPane();
        grillePieces.setHgap(25);
        grillePieces.setVgap(25);
        grillePieces.setPadding(new Insets(10));
        grillePieces.setAlignment(Pos.TOP_CENTER);

        filtrerEtAfficher("");

        ScrollPane scrollPane = new ScrollPane(grillePieces);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background-color: transparent; -fx-border-color: transparent;");

        return scrollPane;
    }

    private void filtrerEtAfficher(String recherche) {
        try {
            List<Piece> pieces = maison.getPieces().obtenirToutesLesPieces().stream()
                    .filter(p -> p != null)
                    .filter(p -> filtreParRecherche(p, recherche))
                    .filter(p -> filtreParType(p, typePieceCombo.getValue()))
                    // FILTRER UNIQUEMENT LES 7 PIÈCES FIXES
                    .filter(p -> {
                        String nom = p.getNom();
                        for (String pieceFixe : PIECES_FIXES) {
                            if (nom.equalsIgnoreCase(pieceFixe)) {
                                return true;
                            }
                        }
                        return false;
                    })
                    .sorted((p1, p2) -> {
                        // Ordonner selon l'ordre fixé
                        for (String nom : PIECES_FIXES) {
                            if (p1.getNom().equalsIgnoreCase(nom))
                                return -1;
                            if (p2.getNom().equalsIgnoreCase(nom))
                                return 1;
                        }
                        return p1.getNom().compareTo(p2.getNom());
                    })
                    .collect(Collectors.toList());

            afficherPieces(pieces);
        } catch (Exception e) {
            afficherPieces(new ArrayList<>());
        }
    }

    private boolean filtreParRecherche(Piece piece, String recherche) {
        if (recherche == null || recherche.isEmpty())
            return true;
        return piece.getNom().toLowerCase().contains(recherche);
    }

    private boolean filtreParType(Piece piece, String type) {
        if (type.equals("Toutes"))
            return true;

        String typePiece = getTypePiece(piece);
        return typePiece.equalsIgnoreCase(type);
    }

    private String getTypePiece(Piece piece) {
        String nomPiece = piece.getNom().toLowerCase();
        if (nomPiece.contains("chambre"))
            return "Chambre";
        if (nomPiece.contains("cuisine"))
            return "Cuisine";
        if (nomPiece.contains("couloir"))
            return "Couloir";
        if (nomPiece.contains("jardin"))
            return "Jardin";
        if (nomPiece.contains("salle de bain"))
            return "Salle de bain";
        if (nomPiece.contains("salon"))
            return "Salon";
        return "Autre";
    }

    private void afficherPieces(List<Piece> pieces) {
        grillePieces.getChildren().clear();

        if (pieces.isEmpty()) {
            Label aucunePiece = new Label("Aucune pièce trouvée");
            aucunePiece.setStyle("-fx-font-size: 16px; -fx-text-fill: #94a3b8; -fx-padding: 40px;");
            grillePieces.getChildren().add(aucunePiece);
            return;
        }

        for (Piece piece : pieces) {
            VBox carte = creerCartePiece(piece);
            grillePieces.getChildren().add(carte);
        }
    }

    private VBox creerCartePiece(Piece piece) {
        VBox carte = new VBox(15);
        carte.setStyle("-fx-background-color: white; -fx-background-radius: 16; " +
                "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 15, 0, 4, 6); " +
                "-fx-padding: 20; -fx-pref-width: 280; -fx-cursor: hand;");

        // En-tête avec icône
        HBox header = new HBox(10);
        header.setAlignment(Pos.CENTER_LEFT);

        Label iconLabel = new Label(getIconePiece(piece));
        iconLabel.setStyle("-fx-font-size: 28px; -fx-padding: 10; " +
                "-fx-background-color: rgba(99, 102, 241, 0.1); " +
                "-fx-background-radius: 12px; -fx-text-fill: #6366f1;");

        VBox infoBox = new VBox(5);
        Label nomLabel = new Label(piece.getNom());
        nomLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");

        String typeLabel = getTypePiece(piece);
        Label typePieceLabel = new Label("Type: " + typeLabel);
        typePieceLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #64748b;");

        List<Appareil> appareilsDeLaPiece = getAppareilsDeLaPiece(piece);
        int nbAppareils = appareilsDeLaPiece.size();
        int appareilsActifs = (int) appareilsDeLaPiece.stream().filter(Appareil::estActif).count();

        Label appareilsLabel = new Label(String.format("%d/%d appareils actifs", appareilsActifs, nbAppareils));
        appareilsLabel.setStyle("-fx-font-size: 13px; -fx-text-fill: #64748b;");

        infoBox.getChildren().addAll(nomLabel, typePieceLabel, appareilsLabel);
        header.getChildren().addAll(iconLabel, infoBox);

        // Consommation d'énergie
        double consommation = calculerConsommationPiece(appareilsDeLaPiece);
        Label consommationLabel = new Label(String.format("⚡ %.3f kWh", consommation));
        consommationLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #f59e0b; -fx-font-weight: bold;");

        // Détails des appareils
        VBox detailsBox = new VBox(5);
        detailsBox.setStyle("-fx-padding: 10 0;");

        if (nbAppareils > 0) {
            Label detailsTitre = new Label("Appareils:");
            detailsTitre.setStyle("-fx-font-weight: bold; -fx-font-size: 12px; -fx-text-fill: #475569;");
            detailsBox.getChildren().add(detailsTitre);

            appareilsDeLaPiece.stream().limit(3).forEach(appareil -> {
                String etatIcon = appareil.estActif() ? "●" : "○";
                Label appLabel = new Label("• " + appareil.getNom() + " " + etatIcon);
                appLabel.setStyle("-fx-font-size: 11px; -fx-text-fill: #64748b;");
                detailsBox.getChildren().add(appLabel);
            });

            if (nbAppareils > 3) {
                Label plusLabel = new Label("... et " + (nbAppareils - 3) + " autres");
                plusLabel.setStyle("-fx-font-size: 11px; -fx-text-fill: #94a3b8; -fx-font-style: italic;");
                detailsBox.getChildren().add(plusLabel);
            }
        } else {
            Label aucunAppareil = new Label("Aucun appareil");
            aucunAppareil.setStyle("-fx-font-size: 12px; -fx-text-fill: #94a3b8; -fx-font-style: italic;");
            detailsBox.getChildren().add(aucunAppareil);
        }

        // Actions
        HBox actions = new HBox(10);
        Button btnVoir = new Button("👁️ Voir");
        btnVoir.setStyle("-fx-background-color: #3b82f6; -fx-text-fill: white; " +
                "-fx-background-radius: 8; -fx-padding: 6 12; -fx-font-size: 12px; -fx-cursor: hand;");
        btnVoir.setOnAction(e -> afficherDetailsPiece(piece));

        Button btnGerer = new Button("⚙️ Gérer");
        btnGerer.setStyle("-fx-background-color: #8b5cf6; -fx-text-fill: white; " +
                "-fx-background-radius: 8; -fx-padding: 6 12; -fx-font-size: 12px; -fx-cursor: hand;");
        btnGerer.setOnAction(e -> gererPiece(piece));

        actions.getChildren().addAll(btnVoir, btnGerer);

        carte.getChildren().addAll(header, consommationLabel, new Separator(), detailsBox, new Separator(), actions);

        // Effet hover
        final String baseStyle = carte.getStyle();
        carte.setOnMouseEntered(e -> carte.setStyle(baseStyle +
                "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.2), 20, 0, 6, 8); " +
                "-fx-translate-y: -3px;"));
        carte.setOnMouseExited(e -> carte.setStyle(baseStyle));

        return carte;
    }

    private String getIconePiece(Piece piece) {
        String nomPiece = piece.getNom().toLowerCase();
        if (nomPiece.contains("chambre"))
            return "🛏️";
        if (nomPiece.contains("cuisine"))
            return "🍳";
        if (nomPiece.contains("jardin"))
            return "🌳";
        if (nomPiece.contains("couloir"))
            return "🚪";
        if (nomPiece.contains("salle de bain"))
            return "🚿";
        if (nomPiece.contains("salon"))
            return "🛋️";
        return "🏠";
    }

    private void afficherDetailsPiece(Piece piece) {
        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle("Détails: " + piece.getNom());
        dialog.setHeaderText("Informations détaillées sur la pièce");

        VBox content = new VBox(15);
        content.setPadding(new Insets(20));
        content.setPrefWidth(400);

        // Informations générales
        HBox infoHeader = new HBox(15);
        infoHeader.setAlignment(Pos.CENTER_LEFT);

        Label iconLabel = new Label(getIconePiece(piece));
        iconLabel.setStyle("-fx-font-size: 36px;");

        VBox infoBox = new VBox(5);
        Label nomLabel = new Label(piece.getNom());
        nomLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");

        Label typeLabel = new Label("Type: " + getTypePiece(piece));
        typeLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #64748b;");

        Label idLabel = new Label("ID: " + piece.getId());
        idLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #94a3b8; -fx-font-family: monospace;");

        List<Appareil> appareilsDeLaPiece = getAppareilsDeLaPiece(piece);
        int nbAppareils = appareilsDeLaPiece.size();
        int appareilsActifs = (int) appareilsDeLaPiece.stream().filter(Appareil::estActif).count();
        double consommation = calculerConsommationPiece(appareilsDeLaPiece);

        Label statsLabel = new Label(String.format("%d appareils • %d actifs • %.3f kWh",
                nbAppareils, appareilsActifs, consommation));
        statsLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #64748b;");

        infoBox.getChildren().addAll(nomLabel, typeLabel, idLabel, statsLabel);
        infoHeader.getChildren().addAll(iconLabel, infoBox);

        // Liste des appareils
        Label listeTitre = new Label("📱 Appareils dans cette pièce:");
        listeTitre.setStyle("-fx-font-weight: bold; -fx-text-fill: #475569;");

        VBox listeAppareils = new VBox(8);
        listeAppareils.setStyle("-fx-padding: 10; -fx-background-color: #f8fafc; -fx-background-radius: 8;");

        if (nbAppareils > 0) {
            for (Appareil appareil : appareilsDeLaPiece) {
                HBox ligneAppareil = new HBox(10);
                ligneAppareil.setAlignment(Pos.CENTER_LEFT);
                ligneAppareil.setStyle("-fx-padding: 5;");

                Label iconApp = new Label(getIconeAppareil(appareil));
                iconApp.setStyle("-fx-font-size: 16px;");

                VBox infoApp = new VBox(2);
                Label nomApp = new Label(appareil.getNom());
                nomApp.setStyle("-fx-font-weight: bold; -fx-text-fill: #2c3e50;");

                Label typeApp = new Label("Type: " + appareil.getType());
                typeApp.setStyle("-fx-font-size: 11px; -fx-text-fill: #64748b;");

                Label etatApp = new Label(appareil.estActif() ? "🟢 Actif" : "🔴 Inactif");
                etatApp.setStyle("-fx-font-size: 11px; -fx-text-fill: " +
                        (appareil.estActif() ? "#10b981" : "#ef4444") + ";");

                Label idApp = new Label("ID: " + appareil.getId());
                idApp.setStyle("-fx-font-size: 10px; -fx-text-fill: #94a3b8; -fx-font-family: monospace;");

                infoApp.getChildren().addAll(nomApp, typeApp, etatApp, idApp);
                ligneAppareil.getChildren().addAll(iconApp, infoApp);
                listeAppareils.getChildren().add(ligneAppareil);
            }
        } else {
            Label aucunLabel = new Label("Aucun appareil dans cette pièce");
            aucunLabel.setStyle("-fx-text-fill: #94a3b8; -fx-font-style: italic; -fx-padding: 10;");
            listeAppareils.getChildren().add(aucunLabel);
        }

        content.getChildren().addAll(infoHeader, new Separator(), listeTitre, listeAppareils);

        ButtonType btnFermer = new ButtonType("Fermer", ButtonBar.ButtonData.CANCEL_CLOSE);
        dialog.getDialogPane().getButtonTypes().add(btnFermer);
        dialog.getDialogPane().setContent(content);

        dialog.showAndWait();
    }

    private String getIconeAppareil(Appareil appareil) {
        String type = appareil.getType().toLowerCase();
        if (type.contains("lumiere"))
            return "💡";
        if (type.contains("climatisation"))
            return "❄️";
        if (type.contains("television"))
            return "📺";
        if (type.contains("camera"))
            return "📷";
        if (type.contains("porte"))
            return "🚪";
        return "⚙️";
    }

    // Variable pour suivre la boîte de dialogue actuelle
    private Dialog<Void> dialogGestionActuelle;
    private VBox contenuDialogActuel;

    private void gererPiece(Piece piece) {
        // Fermer la boîte de dialogue précédente si elle existe
        if (dialogGestionActuelle != null) {
            dialogGestionActuelle.close();
        }

        dialogGestionActuelle = new Dialog<>();
        dialogGestionActuelle.setTitle("Gérer: " + piece.getNom());
        dialogGestionActuelle.setHeaderText("Gérez les appareils de cette pièce");

        contenuDialogActuel = new VBox(15);
        contenuDialogActuel.setPadding(new Insets(20));
        contenuDialogActuel.setPrefWidth(500);

        mettreAJourContenuGestion(piece);

        ButtonType btnFermer = new ButtonType("Fermer", ButtonBar.ButtonData.CANCEL_CLOSE);
        dialogGestionActuelle.getDialogPane().getButtonTypes().add(btnFermer);
        dialogGestionActuelle.getDialogPane().setContent(contenuDialogActuel);

        dialogGestionActuelle.showAndWait();
    }

    private void mettreAJourContenuGestion(Piece piece) {
        contenuDialogActuel.getChildren().clear();

        // Actions rapides
        HBox actionsRapides = new HBox(10);
        actionsRapides.setAlignment(Pos.CENTER);

        List<Appareil> appareilsDeLaPiece = getAppareilsDeLaPiece(piece);

        Button btnAllOn = new Button("⚡ Tout allumer");
        btnAllOn.setStyle("-fx-background-color: #10b981; -fx-text-fill: white; " +
                "-fx-background-radius: 8; -fx-padding: 8 12; -fx-font-weight: bold; -fx-cursor: hand;");
        btnAllOn.setOnAction(e -> {
            int compteur = 0;
            for (Appareil appareil : appareilsDeLaPiece) {
                if (!appareil.estActif()) {
                    appareil.activer();
                    compteur++;
                    syncService.synchroniserAppareilImmediatement(appareil, piece.getNom());
                }
            }

            mettreAJourStatistiques();
            filtrerEtAfficher(rechercheField.getText().toLowerCase());

            // Mettre à jour le contenu SANS fermer la fenêtre
            mettreAJourContenuGestion(piece);

            showAlert(Alert.AlertType.INFORMATION, "Succès",
                    compteur + " appareil(s) allumé(s) dans " + piece.getNom());
        });

        Button btnAllOff = new Button("🔌 Tout éteindre");
        btnAllOff.setStyle("-fx-background-color: #ef4444; -fx-text-fill: white; " +
                "-fx-background-radius: 8; -fx-padding: 8 12; -fx-font-weight: bold; -fx-cursor: hand;");
        btnAllOff.setOnAction(e -> {
            int compteur = 0;
            for (Appareil appareil : appareilsDeLaPiece) {
                if (appareil.estActif()) {
                    appareil.desactiver();
                    compteur++;
                    syncService.synchroniserAppareilImmediatement(appareil, piece.getNom());
                }
            }

            mettreAJourStatistiques();
            filtrerEtAfficher(rechercheField.getText().toLowerCase());

            // CORRECTION : Mettre à jour le contenu SANS fermer la fenêtre
            mettreAJourContenuGestion(piece);

            showAlert(Alert.AlertType.INFORMATION, "Succès",
                    compteur + " appareil(s) éteint(s) dans " + piece.getNom());
        });

        actionsRapides.getChildren().addAll(btnAllOn, btnAllOff);

        // Liste des appareils avec contrôles
        Label listeTitre = new Label("Appareils (" + appareilsDeLaPiece.size() + "):");
        listeTitre.setStyle("-fx-font-weight: bold; -fx-text-fill: #475569;");

        VBox listeAppareils = new VBox(10);

        if (appareilsDeLaPiece.isEmpty()) {
            Label aucunLabel = new Label("Aucun appareil dans cette pièce");
            aucunLabel.setStyle("-fx-text-fill: #94a3b8; -fx-font-style: italic; -fx-padding: 20;");
            listeAppareils.getChildren().add(aucunLabel);
        } else {
            for (Appareil appareil : appareilsDeLaPiece) {
                HBox ligneAppareil = new HBox(15);
                ligneAppareil.setAlignment(Pos.CENTER_LEFT);
                ligneAppareil.setStyle("-fx-padding: 10; -fx-background-color: #f8fafc; -fx-background-radius: 8;");

                Label iconApp = new Label(getIconeAppareil(appareil));
                iconApp.setStyle("-fx-font-size: 20px;");

                VBox infoApp = new VBox(3);
                Label nomApp = new Label(appareil.getNom());
                nomApp.setStyle("-fx-font-weight: bold; -fx-text-fill: #2c3e50;");

                Label typeApp = new Label("Type: " + appareil.getType());
                typeApp.setStyle("-fx-font-size: 11px; -fx-text-fill: #64748b;");

                Label etatApp = new Label(appareil.estActif() ? "🟢 Actif" : "🔴 Inactif");
                etatApp.setStyle("-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: " +
                        (appareil.estActif() ? "#10b981" : "#ef4444") + ";");

                infoApp.getChildren().addAll(nomApp, typeApp, etatApp);

                Button btnToggle = new Button(appareil.estActif() ? "🔴 Éteindre" : "🟢 Allumer");
                btnToggle.setStyle("-fx-background-color: " + (appareil.estActif() ? "#ef4444" : "#10b981") +
                        "; -fx-text-fill: white; -fx-background-radius: 6; -fx-padding: 5 10; -fx-font-size: 11px;");
                btnToggle.setOnAction(ev -> {
                    if (appareil.estActif()) {
                        appareil.desactiver();
                    } else {
                        appareil.activer();
                    }

                    mettreAJourStatistiques();
                    syncService.synchroniserAppareilImmediatement(appareil, piece.getNom());

                    // Mettre à jour le contenu SANS fermer la fenêtre
                    mettreAJourContenuGestion(piece);
                });

                ligneAppareil.getChildren().addAll(iconApp, infoApp, new Region(), btnToggle);
                HBox.setHgrow(ligneAppareil.getChildren().get(2), Priority.ALWAYS);
                listeAppareils.getChildren().add(ligneAppareil);
            }
        }

        contenuDialogActuel.getChildren().addAll(actionsRapides, new Separator(), listeTitre, listeAppareils);
    }

    private void creerFooter(BorderPane root) {
        HBox footer = new HBox(15);
        footer.setPadding(new Insets(20));
        footer.setAlignment(Pos.CENTER_RIGHT);
        footer.setStyle(
                "-fx-background-color: white; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 10, 0, 0, -3);");

        Button btnRafraichir = new Button("🔄 Rafraîchir");
        btnRafraichir.setStyle("-fx-background-color: #3b82f6; -fx-text-fill: white; " +
                "-fx-background-radius: 8; -fx-padding: 10 20; -fx-font-weight: bold; -fx-cursor: hand;");
        btnRafraichir.setOnAction(e -> {
            synchroniserAppareilsAvecPieces();
            filtrerEtAfficher(rechercheField.getText().toLowerCase());
            mettreAJourStatistiques();
        });

        Button btnFermer = new Button("Fermer");
        btnFermer.setStyle("-fx-background-color: #94a3b8; -fx-text-fill: white; " +
                "-fx-background-radius: 8; -fx-padding: 10 20; -fx-font-weight: bold; -fx-cursor: hand;");
        btnFermer.setOnAction(e -> {
            syncService.arreterSynchronisation();
            stage.close();
        });

        footer.getChildren().addAll(btnRafraichir, btnFermer);
        root.setBottom(footer);
    }

    /**
     * Synchroniser les appareils avec les pièces
     */
    private void synchroniserAppareilsAvecPieces() {
        try {
            System.out.println("🔄 Synchronisation appareils ↔ pièces");

            for (Appareil appareil : maison.getAppareils().obtenirTousLesAppareils()) {
                String pieceAppareil = appareil.getPiece();

                if (pieceAppareil == null || pieceAppareil.isEmpty()) {
                    String nomPiece = trouverPiecePourAppareil(appareil);
                    if (nomPiece != null) {
                        appareil.setPiece(nomPiece);
                        System.out.println("✅ Appareil '" + appareil.getNom() + "' assigné à: " + nomPiece);
                    }
                } else {
                    // Vérifier si l'appareil est dans la bonne pièce
                    String bonnePiece = trouverPiecePourAppareil(appareil);
                    if (bonnePiece != null && !bonnePiece.equalsIgnoreCase(pieceAppareil)) {
                        System.out.println("🔄 Correction: " + appareil.getNom() + " de " +
                                pieceAppareil + " → " + bonnePiece);
                        appareil.setPiece(bonnePiece);
                    }
                }
            }

            System.out.println("✅ Synchronisation appareils-pièces terminée");

        } catch (Exception e) {
            System.err.println("❌ Erreur synchronisation appareils-pièces: " + e.getMessage());
        }
    }

    /**
     * Obtenir les appareils d'une pièce spécifique
     */
    private List<Appareil> getAppareilsDeLaPiece(Piece piece) {
        List<Appareil> appareils = new ArrayList<>();
        try {
            for (Appareil appareil : maison.getAppareils().obtenirTousLesAppareils()) {
                String pieceAppareil = appareil.getPiece();
                if (pieceAppareil != null &&
                        pieceAppareil.equalsIgnoreCase(piece.getNom())) {
                    appareils.add(appareil);
                }
            }
        } catch (Exception e) {
            System.err.println("Erreur getAppareilsDeLaPiece: " + e.getMessage());
        }
        return appareils;
    }

    /**
     * Calculer la consommation d'une pièce
     */
    private double calculerConsommationPiece(List<Appareil> appareils) {
        double consommation = 0.0;
        for (Appareil appareil : appareils) {
            if (appareil.estActif()) {
                consommation += appareil.getConsommation();
            }
        }
        return consommation;
    }

    private void showAlert(Alert.AlertType type, String title, String content) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);

        DialogPane dialogPane = alert.getDialogPane();
        dialogPane.setStyle(
                "-fx-background-color: white;" +
                        "-fx-backdrop-filter: blur(20px);" +
                        "-fx-background-radius: 16px;" +
                        "-fx-border-radius: 16px;" +
                        "-fx-effect: dropshadow(gaussian, rgba(0, 0, 0, 0.15), 20, 0, 0, 5);");

        alert.showAndWait();
    }
}