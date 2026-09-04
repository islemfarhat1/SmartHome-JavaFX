package service;

import dao.DatabaseManager;
import modele.Maison;
import modele.appareils.*;
import modele.pieces.Piece;
import modele.pieces.Salon;
import modele.pieces.Cuisine;
import modele.pieces.Chambre;
import modele.pieces.SalleDebain;
import modele.pieces.Couloir;
import java.sql.*;
import java.util.Timer;
import java.util.TimerTask;

public class SynchronisationAppareilsService {

    private final Maison maison;
    private Timer timer;
    private boolean actif = false;

    public SynchronisationAppareilsService(Maison maison) {
        this.maison = maison;
        initialiserTables();
    }

    /**
     * INITIALISER LES TABLES
     */
    private void initialiserTables() {
        try (Connection conn = DatabaseManager.getConnection();
             Statement stmt = conn.createStatement()) {

            // Créer la table des pièces
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS pieces (
                    id TEXT PRIMARY KEY,
                    nom TEXT NOT NULL,
                    type TEXT NOT NULL,
                    superficie REAL DEFAULT 0.0,
                    derniere_maj TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                )
            """);

            // Créer la table des appareils
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS appareils (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    nom TEXT NOT NULL,
                    type TEXT NOT NULL,
                    piece_id TEXT,
                    etat TEXT DEFAULT 'ÉTEINT',
                    consommation REAL DEFAULT 0.0,
                    parametres TEXT,
                    derniere_maj TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                    FOREIGN KEY (piece_id) REFERENCES pieces(id) ON DELETE CASCADE
                )
            """);

            System.out.println("✅ [Sync] Tables de base de données prêtes");

        } catch (SQLException e) {
            System.err.println("❌ [Sync] Erreur initialisation tables: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * DÉMARRER LA SYNCHRONISATION AUTOMATIQUE
     */
    public void demarrerSynchronisation() {
        if (actif) {
            System.out.println("⚠️ [Sync] Déjà en cours");
            return;
        }

        actif = true;
        timer = new Timer("SyncAppareils", true);

        // Synchronisation immédiate
        synchroniserMaintenant();

        // Puis toutes les 5 secondes
        timer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                synchroniserMaintenant();
            }
        }, 5000, 5000);

        System.out.println("🔄 [Sync] Synchronisation démarrée (toutes les 5s)");
    }

    /**
     * ARRÊTER LA SYNCHRONISATION
     */
    public void arreterSynchronisation() {
        if (timer != null) {
            timer.cancel();
            timer = null;
        }
        actif = false;
        System.out.println("⏹️ [Sync] Synchronisation arrêtée");
    }

    /**
     * SYNCHRONISER MANUELLEMENT (TOUT)
     */
    public void synchroniserMaintenant() {
        System.out.println("🔄 [Sync] Synchronisation manuelle déclenchée");
        synchroniserPieces();
        synchroniserAppareils();
        nettoyerAppareils();
    }

    /**
     * SYNCHRONISER LES PIÈCES
     */
    public void synchroniserPieces() {
        try (Connection conn = DatabaseManager.getConnection()) {
            conn.setAutoCommit(false);

            int total = 0, nouveaux = 0, miseAJour = 0;

            // Parcourir toutes les pièces de la maison
            for (Piece piece : maison.getPieces().obtenirToutesLesPieces()) {
                total++;

                // Vérifier si la pièce existe déjà en BD
                if (pieceExiste(conn, piece.getId())) {
                    // Mettre à jour
                    mettreAJourPiece(conn, piece);
                    miseAJour++;
                } else {
                    // Créer
                    creerPiece(conn, piece);
                    nouveaux++;
                }
            }

            conn.commit();

            if (nouveaux > 0 || miseAJour > 0) {
                System.out.println(String.format(
                        "🏠 [Sync Pieces] %d pièces traitées | %d nouvelles | %d mises à jour",
                        total, nouveaux, miseAJour
                ));
            }

        } catch (SQLException e) {
            System.err.println("❌ [Sync] Erreur synchronisation pièces: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * SYNCHRONISER LES APPAREILS
     */
    public void synchroniserAppareils() {
        try (Connection conn = DatabaseManager.getConnection()) {
            conn.setAutoCommit(false);

            int total = 0, nouveaux = 0, miseAJour = 0;

            // Parcourir toutes les pièces de la maison
            for (Piece piece : maison.getPieces().obtenirToutesLesPieces()) {

                // Parcourir tous les appareils de chaque pièce
                for (Appareil appareil : piece.getAppareils()) {
                    total++;

                    // Vérifier si l'appareil existe déjà en BD
                    if (appareilExiste(conn, appareil.getNom())) {
                        // Mettre à jour
                        mettreAJourAppareil(conn, appareil, piece.getId());
                        miseAJour++;
                    } else {
                        // Créer
                        creerAppareil(conn, appareil, piece.getId());
                        nouveaux++;
                    }
                }
            }

            conn.commit();

            if (nouveaux > 0 || miseAJour > 0) {
                System.out.println(String.format(
                        "📱 [Sync Appareils] %d appareils traités | %d nouveaux | %d mis à jour",
                        total, nouveaux, miseAJour
                ));
            }

        } catch (SQLException e) {
            System.err.println("❌ [Sync] Erreur synchronisation appareils: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * VÉRIFIER SI UNE PIÈCE EXISTE
     */
    private boolean pieceExiste(Connection conn, String id) throws SQLException {
        String sql = "SELECT COUNT(*) FROM pieces WHERE id = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, id);
            ResultSet rs = pstmt.executeQuery();
            return rs.next() && rs.getInt(1) > 0;
        }
    }

    /**
     * CRÉER UNE NOUVELLE PIÈCE EN BD
     */
    private void creerPiece(Connection conn, Piece piece) throws SQLException {
        String sql = "INSERT INTO pieces (id, nom, type, superficie) VALUES (?, ?, ?, ?)";

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, piece.getId());
            pstmt.setString(2, piece.getNom());
            pstmt.setString(3, getTypePieceBD(piece));
            pstmt.setDouble(4, 0.0); // Surface par défaut

            pstmt.executeUpdate();
        }
    }

    /**
     * METTRE À JOUR UNE PIÈCE EXISTANTE
     */
    private void mettreAJourPiece(Connection conn, Piece piece) throws SQLException {
        String sql = "UPDATE pieces SET nom = ?, type = ?, superficie = ? WHERE id = ?";

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, piece.getNom());
            pstmt.setString(2, getTypePieceBD(piece));
            pstmt.setDouble(3, 0.0); // Surface par défaut
            pstmt.setString(4, piece.getId());

            pstmt.executeUpdate();
        }
    }

    /**
     * VÉRIFIER SI UN APPAREIL EXISTE
     */
    private boolean appareilExiste(Connection conn, String nom) throws SQLException {
        String sql = "SELECT COUNT(*) FROM appareils WHERE nom = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, nom);
            ResultSet rs = pstmt.executeQuery();
            return rs.next() && rs.getInt(1) > 0;
        }
    }

    /**
     * CRÉER UN NOUVEL APPAREIL EN BD
     */
    private void creerAppareil(Connection conn, Appareil appareil, String pieceId) throws SQLException {
        String sql = """
        INSERT INTO appareils (nom, type, piece, etat, consommation, parametres)
        VALUES (?, ?, ?, ?, ?, ?)
    """;  // Changé piece_id en piece

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, appareil.getNom());
            pstmt.setString(2, appareil.getType());
            pstmt.setString(3, pieceId);  // pieceId est déjà un String
            pstmt.setString(4, appareil.estActif() ? "ALLUMÉ" : "ÉTEINT");
            pstmt.setDouble(5, appareil.getConsommation());
            pstmt.setString(6, extraireParametres(appareil));

            pstmt.executeUpdate();

        System.out.println("✅ [Sync] Appareil créé en BD: " + appareil.getNom() +
                " (Pièce: " + pieceId + ")");
    }
    }

    /**
     * METTRE À JOUR UN APPAREIL EXISTANT
     */
    private void mettreAJourAppareil(Connection conn, Appareil appareil, String pieceId) throws SQLException {
        String sql = """
        UPDATE appareils 
        SET etat = ?, 
            consommation = ?, 
            piece = ?,  
            parametres = ?,
            derniere_maj = CURRENT_TIMESTAMP
        WHERE nom = ?
    """;

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, appareil.estActif() ? "ALLUMÉ" : "ÉTEINT");
            pstmt.setDouble(2, appareil.getConsommation());
            pstmt.setString(3, pieceId);  // pieceId est déjà un String
            pstmt.setString(4, extraireParametres(appareil));
            pstmt.setString(5, appareil.getNom());

            int rows = pstmt.executeUpdate();

            if (rows > 0) {
                System.out.println("✅ [Sync] Appareil mis à jour en BD: " + appareil.getNom() +
                        " (Pièce: " + pieceId + ")");
            }
    }}


    /**
     * OBTENIR LE TYPE DE PIÈCE POUR LA BD
     */
    private String getTypePieceBD(Piece piece) {
        if (piece instanceof Salon) return "SALON";
        if (piece instanceof Cuisine) return "CUISINE";
        if (piece instanceof Chambre) return "CHAMBRE";
        if (piece instanceof SalleDebain) return "SALLE_DE_BAIN";
        if (piece instanceof Couloir) return "COULOIR";
        return "AUTRE";
    }

    /**
     * EXTRAIRE LES PARAMÈTRES D'UN APPAREIL
     */
    private String extraireParametres(Appareil appareil) {
        StringBuilder params = new StringBuilder();

        if (appareil instanceof Lumiere) {
            Lumiere l = (Lumiere) appareil;
            params.append("luminosite=").append(l.getLuminosite()).append("%");
        } else if (appareil instanceof Climatisation) {
            Climatisation c = (Climatisation) appareil;
            params.append("temperature=").append(c.getTemperatureConsigne())
                    .append("°C, mode=").append(c.getMode());
        } else if (appareil instanceof Television) {
            Television tv = (Television) appareil;
            params.append("canal=").append(tv.getChannel())
                    .append(", volume=").append(tv.getVolume());
        } else if (appareil instanceof Camera) {
            Camera cam = (Camera) appareil;
            params.append("enregistrement=").append(cam.estEnEnregistrement());
        } else if (appareil instanceof PorteIntelligente) {
            PorteIntelligente p = (PorteIntelligente) appareil;
            params.append("verrouillee=").append(p.isVerrouillee())
                    .append(", type=").append(p.getTypeVerrou());
        }

        return params.toString();
    }

    /**
     * NETTOYER LA BASE DE DONNÉES
     */
    public void nettoyerAppareils() {
        try (Connection conn = DatabaseManager.getConnection()) {
            conn.setAutoCommit(false);

            // Récupérer tous les noms d'appareils en mémoire
            java.util.Set<String> nomsEnMemoire = new java.util.HashSet<>();
            for (Piece piece : maison.getPieces().obtenirToutesLesPieces()) {
                for (Appareil app : piece.getAppareils()) {
                    nomsEnMemoire.add(app.getNom());
                }
            }

            // Supprimer les appareils en BD qui ne sont plus en mémoire
            String sql = "SELECT nom FROM appareils";
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery(sql)) {

                int supprimes = 0;
                while (rs.next()) {
                    String nom = rs.getString("nom");
                    if (!nomsEnMemoire.contains(nom)) {
                        supprimerAppareil(conn, nom);
                        supprimes++;
                    }
                }

                conn.commit();

                if (supprimes > 0) {
                    System.out.println("🗑️ [Sync] " + supprimes + " appareils supprimés de la BD");
                }
            }

        } catch (SQLException e) {
            System.err.println("❌ [Sync] Erreur nettoyage: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * SUPPRIMER UN APPAREIL
     */
    private void supprimerAppareil(Connection conn, String nom) throws SQLException {
        String sql = "DELETE FROM appareils WHERE nom = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, nom);
            pstmt.executeUpdate();
        }
    }

    /**
     * SYNCHRONISER UN APPAREIL IMMÉDIATEMENT
     */
    public void synchroniserAppareilImmediatement(Appareil appareil, String pieceNom) {
        try (Connection conn = DatabaseManager.getConnection()) {
            conn.setAutoCommit(false);

            // Trouver l'ID de la pièce
            String pieceId = null;
            for (Piece piece : maison.getPieces().obtenirToutesLesPieces()) {
                if (piece.getNom().equals(pieceNom)) {
                    pieceId = piece.getId();
                    break;
                }
            }

            if (pieceId != null) {
                if (appareilExiste(conn, appareil.getNom())) {
                    mettreAJourAppareil(conn, appareil, pieceId);
                    System.out.println("⚡ [Sync IMMÉDIATE] " + appareil.getNom() + " mis à jour");
                } else {
                    creerAppareil(conn, appareil, pieceId);
                    System.out.println("⚡ [Sync IMMÉDIATE] " + appareil.getNom() + " créé");
                }
            }

            conn.commit();

        } catch (SQLException e) {
            System.err.println("❌ [Sync] Erreur immédiate: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * SUPPRIMER UNE PIÈCE ET SES APPAREILS
     */
    public void supprimerPiece(String pieceId) {
        try (Connection conn = DatabaseManager.getConnection()) {
            conn.setAutoCommit(false);

            // Supprimer les appareils de la pièce
            String sqlAppareils = "DELETE FROM appareils WHERE piece_id = ?";
            try (PreparedStatement pstmt = conn.prepareStatement(sqlAppareils)) {
                pstmt.setString(1, pieceId);
                int appareilsSupprimes = pstmt.executeUpdate();
                System.out.println("🗑️ [Sync] " + appareilsSupprimes + " appareils supprimés pour la pièce " + pieceId);
            }

            // Supprimer la pièce
            String sqlPiece = "DELETE FROM pieces WHERE id = ?";
            try (PreparedStatement pstmt = conn.prepareStatement(sqlPiece)) {
                pstmt.setString(1, pieceId);
                pstmt.executeUpdate();
                System.out.println("🗑️ [Sync] Pièce " + pieceId + " supprimée de la BD");
            }

            conn.commit();

        } catch (SQLException e) {
            System.err.println("❌ [Sync] Erreur suppression pièce: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * ÉTAT DU SERVICE
     */
    public boolean estActif() {
        return actif;
    }
}