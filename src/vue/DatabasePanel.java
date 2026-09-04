// DatabasePanel.java (à ajouter à votre dashboard)
package vue;

import dao.DatabaseManager;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.geometry.*;

public class DatabasePanel extends VBox {

    public DatabasePanel() {
        setSpacing(15);
        setPadding(new Insets(20));
        setStyle("-fx-background-color: #f8fafc; -fx-border-color: #e2e8f0; -fx-border-radius: 10;");

        // Titre
        Label title = new Label("📊 Base de Données SQLite");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        // Description
        Label desc = new Label("Votre système utilise maintenant SQLite pour stocker :\n" +
                "• Les comptes utilisateurs\n" +
                "• L'historique des conversations IA\n" +
                "• Les statistiques d'utilisation");
        desc.setStyle("-fx-font-size: 14px;");
        desc.setWrapText(true);

        // Bouton pour afficher les stats
        Button btnStats = new Button("Afficher les statistiques");
        btnStats.setStyle("-fx-background-color: #4f46e5; -fx-text-fill: white; -fx-font-weight: bold;");
        btnStats.setOnAction(e -> afficherStats());

        // Fichier info
        Label fileInfo = new Label("📁 Fichier: smarthome.db (SQLite)");
        fileInfo.setStyle("-fx-font-size: 13px; -fx-text-fill: #64748b;");

        getChildren().addAll(title, desc, btnStats, fileInfo);
    }

    private void afficherStats() {
        new Thread(() -> {
            DatabaseManager.afficherStatistiques();
        }).start();

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Base de données SQLite");
        alert.setHeaderText("✅ Base de données active");
        alert.setContentText("Les données sont maintenant sauvegardées dans smarthome.db\n" +
                "Vérifiez la console pour les statistiques.");
        alert.show();
    }
}