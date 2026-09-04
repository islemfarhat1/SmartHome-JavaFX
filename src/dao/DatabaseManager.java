package dao;

import java.sql.*;

public class DatabaseManager {
    private static final String URL = "jdbc:sqlite:smarthome.db";
    private static Connection connection;

    static {
        initialize();
    }

    public static Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            connection = DriverManager.getConnection(URL);
        }
        return connection;
    }

    public static void initialize() {
        System.out.println("[SQLite] Initialisation de la base de données...");

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {

            stmt.execute("""
                CREATE TABLE IF NOT EXISTS utilisateurs (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    username TEXT UNIQUE NOT NULL,
                    email TEXT UNIQUE NOT NULL,
                    password TEXT NOT NULL,
                    role TEXT NOT NULL,
                    date_creation TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                )
            """);

            stmt.execute("""
                CREATE TABLE IF NOT EXISTS historique_ia (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    username TEXT NOT NULL,
                    question TEXT NOT NULL,
                    reponse TEXT NOT NULL,
                    mode_maison TEXT,
                    timestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                )
            """);

            stmt.execute("""
                CREATE TABLE IF NOT EXISTS statistiques (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    date DATE DEFAULT CURRENT_DATE,
                    consommation_kwh REAL,
                    appareils_actifs INTEGER,
                    score_ia INTEGER,
                    mode_actuel TEXT
                )
            """);

            stmt.execute("""
                CREATE TABLE IF NOT EXISTS pieces (
                    id TEXT PRIMARY KEY,
                    nom TEXT NOT NULL,
                    type TEXT NOT NULL,
                    superficie REAL DEFAULT 0.0,
                    derniere_maj TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                )
            """);

            stmt.execute("""
                CREATE TABLE IF NOT EXISTS appareils (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    nom TEXT NOT NULL,
                    type TEXT NOT NULL,
                    piece TEXT NOT NULL,
                    etat TEXT DEFAULT 'ÉTEINT',
                    consommation REAL DEFAULT 0.0,
                    mode TEXT,
                    parametres TEXT,
                    derniere_maj TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                )
            """);

            stmt.execute("""
                CREATE TABLE IF NOT EXISTS historique_appareils (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    appareil_id INTEGER,
                    utilisateur_id INTEGER,
                    action TEXT NOT NULL,
                    ancien_etat TEXT,
                    nouvel_etat TEXT,
                    timestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                    FOREIGN KEY (appareil_id) REFERENCES appareils(id),
                    FOREIGN KEY (utilisateur_id) REFERENCES utilisateurs(id)
                )
            """);

            ResultSet rs = stmt.executeQuery("SELECT COUNT(*) as count FROM utilisateurs");
            if (rs.next() && rs.getInt("count") == 0) {
                stmt.execute("""
                    INSERT INTO utilisateurs (username, email, password, role) 
                    VALUES ('admin', 'admin@smarthome.com', 'admin123', 'ADMIN')
                """);
                System.out.println("[SQLite] ✅ Admin par défaut créé");
            }

            System.out.println("[SQLite] ✅ Base de données initialisée avec succès");

            // Afficher les tables créées
            afficherTables();

        } catch (SQLException e) {
            System.err.println("[SQLite] ❌ Erreur: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public static void afficherTables() {
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {

            System.out.println("\n📋 TABLES DISPONIBLES:");
            System.out.println("=======================");

            ResultSet rs = stmt.executeQuery(
                    "SELECT name FROM sqlite_master WHERE type='table' ORDER BY name"
            );

            while (rs.next()) {
                String tableName = rs.getString("name");
                System.out.print("• " + tableName + " - ");

                try {
                    ResultSet rsCount = stmt.executeQuery(
                            "SELECT COUNT(*) as count FROM " + tableName
                    );
                    if (rsCount.next()) {
                        System.out.println(rsCount.getInt("count") + " lignes");
                    }
                    rsCount.close();
                } catch (SQLException e) {
                    System.out.println("erreur comptage");
                }
            }

        } catch (SQLException e) {
            System.out.println("[SQLite] Erreur affichage tables");
        }
    }

    public static void afficherStatistiques() {
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {

            System.out.println("\n📊 STATISTIQUES BD SQLite:");
            System.out.println("==========================");

            // Compter les utilisateurs
            ResultSet rs = stmt.executeQuery("SELECT COUNT(*) as count FROM utilisateurs");
            System.out.println("👥 Utilisateurs enregistrés: " + rs.getInt("count"));

            // Compter les appareils
            rs = stmt.executeQuery("SELECT COUNT(*) as count FROM appareils");
            System.out.println("💡 Appareils: " + rs.getInt("count"));

            // Appareils actifs
            rs = stmt.executeQuery(
                    "SELECT COUNT(*) as actifs FROM appareils WHERE etat LIKE '%ALLUM%'"
            );
            System.out.println("✅ Appareils actifs: " + rs.getInt("actifs"));

            // Compter les messages IA
            rs = stmt.executeQuery("SELECT COUNT(*) as count FROM historique_ia");
            System.out.println("💬 Messages IA sauvegardés: " + rs.getInt("count"));

            // Dernières interactions
            System.out.println("\n🔄 Dernières interactions IA:");
            rs = stmt.executeQuery("""
                SELECT username, question, timestamp 
                FROM historique_ia 
                ORDER BY timestamp DESC 
                LIMIT 3
                """);

            while (rs.next()) {
                String timestamp = rs.getString("timestamp").substring(11, 16);
                System.out.println("  • " + rs.getString("username") +
                        " (" + timestamp + "): " +
                        rs.getString("question").substring(0, Math.min(30, rs.getString("question").length())) + "...");
            }

        } catch (SQLException e) {
            System.out.println("[SQLite] Aucune donnée à afficher pour l'instant");
        }
    }

    public static void testerConnexion() {
        System.out.println("\n🧪 TEST DE CONNEXION BD");
        System.out.println("======================");

        try {
            Connection conn = getConnection();
            System.out.println("✅ Connexion réussie: " + conn.getMetaData().getURL());

            // Tester chaque table
            String[] tables = {"utilisateurs", "pieces", "appareils", "historique_ia"};

            for (String table : tables) {
                try {
                    Statement stmt = conn.createStatement();
                    ResultSet rs = stmt.executeQuery("SELECT COUNT(*) as count FROM " + table);
                    if (rs.next()) {
                        System.out.println("📊 " + table + ": " + rs.getInt("count") + " lignes");
                    }
                    stmt.close();
                } catch (SQLException e) {
                    System.out.println("❌ Table " + table + ": " + e.getMessage());
                }
            }

            conn.close();
            System.out.println("\n🎉 TEST RÉUSSI - BD OPÉRATIONNELLE");

        } catch (SQLException e) {
            System.err.println("❌ Erreur connexion: " + e.getMessage());
        }
    }

    public static void reinitialiserBD() {
        System.out.println("\n⚠️ RÉINITIALISATION DE LA BASE DE DONNÉES");
        System.out.println("=========================================");

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {

            // Supprimer toutes les tables
            String[] tables = {
                    "historique_appareils", "appareils", "pieces",
                    "historique_ia", "statistiques", "utilisateurs"
            };

            for (String table : tables) {
                try {
                    stmt.execute("DROP TABLE IF EXISTS " + table);
                    System.out.println("🗑️ Table " + table + " supprimée");
                } catch (SQLException e) {
                }
            }

            System.out.println("\n🔄 Recréation des tables...");
            initialize();

            System.out.println("\n✅ Base de données réinitialisée avec succès");

        } catch (SQLException e) {
            System.err.println("❌ Erreur réinitialisation: " + e.getMessage());
        }
    }

    public static void peuplerDonneesTest() {
        System.out.println("\n🧪 PEUPLEMENT DE LA BD AVEC DONNÉES DE TEST");
        System.out.println("===========================================");

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {

            conn.setAutoCommit(false); // Début de transaction

            // 1. Ajouter des pièces
            System.out.println("1. Ajout des pièces...");
            String[][] pieces = {
                    {"salon1", "Salon Principal", "SALON", "25.0"},
                    {"cuisine1", "Cuisine Principale", "CUISINE", "15.0"},
                    {"chambre1", "Chambre Principale", "CHAMBRE", "18.0"},
                    {"sdb1", "Salle de Bain", "SALLE_DE_BAIN", "8.0"},
                    {"couloir1", "Couloir", "COULOIR", "10.0"}
            };

            for (String[] piece : pieces) {
                stmt.execute(String.format(
                        "INSERT OR IGNORE INTO pieces (id, nom, type, superficie) VALUES ('%s', '%s', '%s', %s)",
                        piece[0], piece[1], piece[2], piece[3]
                ));
            }

            // 2. Ajouter des appareils
            System.out.println("2. Ajout des appareils...");
            String[][] appareils = {
                    // nom, type, piece, etat, consommation
                    {"Lampe Salon", "LUMIERE", "Salon Principal", "ALLUMÉ", "75.5"},
                    {"TV 4K", "TV", "Salon Principal", "ALLUMÉ", "120.0"},
                    {"Climatisation Salon", "CLIMATISATION", "Salon Principal", "ÉTEINT", "1500.0"},
                    {"Lumière Cuisine", "LUMIERE", "Cuisine Principale", "ALLUMÉ", "100.0"},
                    {"Réfrigérateur", "ELECTROMENAGER", "Cuisine Principale", "ALLUMÉ", "250.0"},
                    {"Lampe de Chevet", "LUMIERE", "Chambre Principale", "ALLUMÉ", "60.0"},
                    {"Caméra Sécurité", "SECURITE", "Couloir", "ALLUMÉ", "15.0"},
                    {"Routeur WiFi", "RESEAU", "Salon Principal", "ALLUMÉ", "12.0"}
            };

            for (String[] appareil : appareils) {
                stmt.execute(String.format(
                        "INSERT OR IGNORE INTO appareils (nom, type, piece, etat, consommation) VALUES ('%s', '%s', '%s', '%s', %s)",
                        appareil[0], appareil[1], appareil[2], appareil[3], appareil[4]
                ));
            }

            // 3. Ajouter historique IA de test
            System.out.println("3. Ajout historique IA...");
            stmt.execute("""
                INSERT OR IGNORE INTO historique_ia (username, question, reponse, mode_maison) VALUES
                ('admin', 'Bonjour', 'Bonsoir ! Mode NORMAL • 8/11 appareils actifs', 'NORMAL'),
                ('admin', 'Consommation?', 'Consommation actuelle : 1,92 kWh\\n8/11 appareils allumés\\nNiveau : modérée', 'NORMAL'),
                ('user', 'Lumière salon?', 'Lampe Salon: Allumée (75.5W)', 'NORMAL')
            """);

            conn.commit(); // Valider la transaction
            System.out.println("\n✅ Données de test ajoutées avec succès");

            // Afficher les résultats
            afficherStatistiques();

        } catch (SQLException e) {
            System.err.println("❌ Erreur peuplement: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // Méthode pour vérifier la structure d'une table
    public static void verifierStructureTable(String tableName) {
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {

            System.out.println("\n🔍 STRUCTURE TABLE " + tableName.toUpperCase() + ":");
            System.out.println("=".repeat(40));

            ResultSet rs = stmt.executeQuery("PRAGMA table_info(" + tableName + ")");

            while (rs.next()) {
                String colName = rs.getString("name");
                String colType = rs.getString("type");
                String notNull = rs.getInt("notnull") == 1 ? "NOT NULL" : "NULL";
                String pk = rs.getInt("pk") == 1 ? "PRIMARY KEY" : "";

                System.out.printf("  • %-20s %-15s %-10s %s%n",
                        colName, colType, notNull, pk);
            }

            System.out.println("=".repeat(40) + "\n");

        } catch (SQLException e) {
            System.err.println("❌ Erreur vérification table " + tableName + ": " + e.getMessage());
        }
    }

    // Méthode pour migrer la table appareils (si nécessaire)
    public static void migrerTableAppareils() {
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {

            // Vérifier si la table a la colonne 'piece_id'
            ResultSet rs = conn.getMetaData().getColumns(null, null, "appareils", "piece_id");
            if (rs.next()) {
                System.out.println("🔄 Migration de la table appareils...");

                // 1. Créer une table temporaire avec la nouvelle structure
                stmt.execute("""
                    CREATE TABLE IF NOT EXISTS appareils_new (
                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                        nom TEXT NOT NULL UNIQUE,
                        type TEXT NOT NULL,
                        piece TEXT NOT NULL,
                        etat TEXT DEFAULT 'ÉTEINT',
                        consommation REAL DEFAULT 0.0,
                        parametres TEXT,
                        derniere_maj TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                    )
                """);

                // 2. Copier les données
                stmt.execute("""
                    INSERT INTO appareils_new (nom, type, piece, etat, consommation, parametres)
                    SELECT nom, type, 
                           CASE 
                             WHEN piece_id IS NULL THEN 'Non assigné'
                             ELSE 'Piece_' || piece_id 
                           END as piece,
                           etat, consommation, parametres
                    FROM appareils
                """);

                // 3. Remplacer l'ancienne table
                stmt.execute("DROP TABLE IF EXISTS appareils");
                stmt.execute("ALTER TABLE appareils_new RENAME TO appareils");

                System.out.println("✅ Migration terminée");
            } else {
                System.out.println("✅ Table appareils déjà à jour");
            }

        } catch (SQLException e) {
            System.err.println("❌ Erreur migration: " + e.getMessage());
        }
    }
}