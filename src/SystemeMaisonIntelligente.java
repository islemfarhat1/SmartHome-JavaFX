import dao.AppareilDAO;
import dao.DatabaseManager;
import dao.PieceDAO;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

import modele.Maison;
import modele.appareils.*;
import modele.pieces.*;
import modele.utilisateurs.*;
import controleur.*;
import service.SynchronisationAppareilsService;
import vue.DashboardPrincipal;
import vue.FenetreConnexion;

public class SystemeMaisonIntelligente extends Application {
    private Maison maison;
    private MaisonControleur maisonControleur;
    private Stage primaryStage;
    private DashboardPrincipal dashboard;

    @Override
    public void start(Stage primaryStage) {
        this.primaryStage = primaryStage;

        System.out.println("🚀 Démarrage de l'application...");

        FenetreConnexion fenetreConnexion = new FenetreConnexion(() -> {
            System.out.println("✅ Callback exécuté - Ouverture du dashboard...");
            demarrerApplicationPrincipale();
        });

        fenetreConnexion.show();
    }



    // ⭐ CORRECTION : UNE SEULE MÉTHODE initialiserMaison()
    private void initialiserMaison() throws Exception {
        maison = new Maison("maison1", "Ma Maison Intelligente");
        maisonControleur = new MaisonControleur(maison);

        Salon salon = new Salon("salon1", "Salon Principal");
        Chambre chambre = new Chambre("chambre1", "Chambre Principale");
        Cuisine cuisine = new Cuisine("cuisine1", "Cuisine Moderne");
        SalleDebain sdb = new SalleDebain("sdb1", "Salle de Bain");
        Couloir couloir = new Couloir("couloir1", "Couloir Central");

        maison.getPieces().ajouterPiece(salon);
        maison.getPieces().ajouterPiece(chambre);
        maison.getPieces().ajouterPiece(cuisine);
        maison.getPieces().ajouterPiece(sdb);
        maison.getPieces().ajouterPiece(couloir);

        Lumiere lumSalon = new Lumiere("lum_salon", "Lumière Salon", "Salon");
        Lumiere lumChambre = new Lumiere("lum_chambre", "Lumière Chambre", "Chambre");
        Lumiere lumCuisine = new Lumiere("lum_cuisine", "Lumière Cuisine", "Cuisine");
        Lumiere lumSDB = new Lumiere("lum_sdb", "Lumière Salle de Bain", "Salle de Bain");
        Lumiere lumCouloir = new Lumiere("lum_couloir", "Lumière Couloir", "Couloir");

        Television tvSalon = new Television("tv_salon", "TV Samsung 4K", "Salon");
        Climatisation climSalon = new Climatisation("clim_salon", "Clim Salon", "Salon");
        Climatisation climChambre = new Climatisation("clim_chambre", "Clim Chambre", "Chambre");
        Television tvChambre = new Television("tv_chambre", "TV Chambre", "Chambre");

        PorteIntelligente porteCuisine = new PorteIntelligente("porte_cuisine", "Porte Cuisine");
        Camera cameraCouloir = new Camera("cam_couloir", "Caméra Sécurité");
        lumSalon.activer();
        lumChambre.activer();
        lumChambre.setLuminosite(75);
        lumCuisine.activer();
        lumSDB.activer();
        lumCouloir.activer();
        climSalon.activer();
        climSalon.setTemperatureConsigne(22.0);
        climChambre.activer();
        climChambre.setMode(Climatisation.Mode.CHAUFFER);
        climChambre.setTemperatureConsigne(20.0);
        cameraCouloir.activer();

        salon.ajouterAppareil(lumSalon);
        salon.ajouterAppareil(tvSalon);
        salon.ajouterAppareil(climSalon);
        chambre.ajouterAppareil(lumChambre);
        chambre.ajouterAppareil(climChambre);
        chambre.ajouterAppareil(tvChambre);
        cuisine.ajouterAppareil(lumCuisine);
        cuisine.ajouterAppareil(porteCuisine);
        sdb.ajouterAppareil(lumSDB);
        couloir.ajouterAppareil(cameraCouloir);
        couloir.ajouterAppareil(lumCouloir);

        for (Piece piece : maison.getPieces().obtenirToutesLesPieces()) {
            for (Appareil appareil : piece.getAppareils()) {
                try {
                    maison.getAppareils().ajouterAppareil(appareil);
                } catch (Exception e) {
                    System.err.println("Erreur ajout appareil " + appareil.getNom() + ": " + e.getMessage());
                }
            }
        }

        Parent admin = new Parent("user1", "Administrator", "admin@maison.local");
        Enfant enfant = new Enfant("user3", "Enfant", "enfant@maison.local");

        maison.getUtilisateurs().ajouterUtilisateur(admin);
        maison.getUtilisateurs().ajouterUtilisateur(enfant);
        maison.getUtilisateurs().definirUtilisateurActif("user1");

        System.out.println("✅ Maison initialisée avec succès:");
        System.out.println("   - " + maison.getPieces().obtenirToutesLesPieces().size() + " pièces");
        System.out.println("   - " + maison.getAppareils().obtenirTousLesAppareils().size() + " appareils");

        int appareilsActifs = 0;
        try {
            appareilsActifs = maison.getAppareils().obtenirAppareilsActifs().size();
        } catch (Exception e) {
            for (Appareil app : maison.getAppareils().obtenirTousLesAppareils()) {
                if (app.estActif()) {
                    appareilsActifs++;
                }
            }
        }
        System.out.println("   - " + appareilsActifs + " appareils actifs");
        System.out.println("   - " + maison.getUtilisateurs().obtenirTousLesUtilisateurs().size() + " utilisateurs");
    }

    private void showErrorScreen(Stage primaryStage, String errorMessage) {
        try {
            javafx.scene.layout.BorderPane errorRoot = new javafx.scene.layout.BorderPane();
            errorRoot.setStyle("-fx-background-color: #f8f9fa; -fx-padding: 40;");

            javafx.scene.layout.VBox errorContent = new javafx.scene.layout.VBox(20);
            errorContent.setAlignment(javafx.geometry.Pos.CENTER);

            javafx.scene.control.Label errorIcon = new javafx.scene.control.Label("❌");
            errorIcon.setStyle("-fx-font-size: 48px;");

            javafx.scene.control.Label errorTitle = new javafx.scene.control.Label("Erreur d'Initialisation");
            errorTitle.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: #e74c3c;");

            javafx.scene.control.Label errorDesc = new javafx.scene.control.Label("Impossible de démarrer l'application");
            errorDesc.setStyle("-fx-font-size: 14px; -fx-text-fill: #7f8c8d;");

            javafx.scene.control.Label errorDetails = new javafx.scene.control.Label(errorMessage);
            errorDetails.setStyle("-fx-font-size: 12px; -fx-text-fill: #95a5a6;");
            errorDetails.setWrapText(true);

            javafx.scene.control.Button retryBtn = new javafx.scene.control.Button("🔄 Réessayer");
            retryBtn.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 10 20;");
            retryBtn.setOnAction(e -> demarrerApplicationPrincipale());

            errorContent.getChildren().addAll(errorIcon, errorTitle, errorDesc, errorDetails, retryBtn);
            errorRoot.setCenter(errorContent);

            Scene errorScene = new Scene(errorRoot, 600, 400);
            primaryStage.setScene(errorScene);
            primaryStage.setTitle("Erreur - Smart Home");
            primaryStage.show();
        } catch (Exception e) {
            System.err.println("Erreur critique: " + errorMessage);
            primaryStage.close();
        }
    }

    public static void main(String[] args) {
        System.out.println("🚀 Démarrage de l'application Smart Home...");
        launch(args);
    }
    private void demarrerApplicationPrincipale() {
        try {
            // 1. Initialiser la base de données
            System.out.println("🗄️ Initialisation de la base de données...");
            DatabaseManager.initialize();
            System.out.println("✅ Base de données initialisée");

            // 2. Vérifier la structure des tables
            DatabaseManager.verifierStructureTable(STYLESHEET_MODENA);
            PieceDAO.verifierTablePieces();

            // 3. Initialiser la maison en mémoire
            System.out.println("🏠 Initialisation de la maison...");
            initialiserMaison();

            // ⭐ 4. SYNCHRONISER IMMÉDIATEMENT AVEC LA BASE DE DONNÉES
            System.out.println("🔄 Synchronisation avec la base de données...");
            SynchronisationAppareilsService syncService =
                    new SynchronisationAppareilsService(maison);

            syncService.synchroniserMaintenant(); // ← CRUCIAL !

            System.out.println("✅ Données synchronisées avec la BD");

            // 5. Vérifier que tout est bien sauvegardé
            System.out.println("\n📊 Vérification de la sauvegarde:");
            PieceDAO.verifierTablePieces();
            AppareilDAO.afficherTousLesAppareils();

            // 6. Créer le dashboard
            System.out.println("\n📊 Création du dashboard...");
            dashboard = new DashboardPrincipal(maison, maisonControleur);
            Scene scene = new Scene(dashboard, 1400, 900);

            // 7. Charger le CSS
            System.out.println("🎨 Chargement du CSS...");
            try {
                scene.getStylesheets().add(
                        getClass().getResource("/resources/styles.css").toExternalForm()
                );
            } catch (Exception e) {
                System.err.println("⚠️ Fichier CSS non trouvé");
            }

            // 8. Afficher la fenêtre
            primaryStage.setTitle("Smart Home - Dashboard Moderne");
            primaryStage.setScene(scene);
            primaryStage.show();

            System.out.println("✅ Dashboard affiché avec succès !");

            // 9. Gérer la fermeture propre
            primaryStage.setOnCloseRequest(event -> {
                System.out.println("🛑 Fermeture de l'application...");
                if (dashboard != null) {
                    dashboard.stopAutoRefresh();
                }
                // Arrêter le service de synchronisation
                syncService.arreterSynchronisation();
                System.out.println("✅ Application fermée proprement");
            });

        } catch (Exception e) {
            System.err.println("❌ ERREUR dans demarrerApplicationPrincipale:");
            e.printStackTrace();
            showErrorScreen(primaryStage, e.getMessage());
        }
    }
}