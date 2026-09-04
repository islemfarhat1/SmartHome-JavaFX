package modele.collections;

import  modele.pieces.Piece;
import  modele.exceptions.PieceIntrouvableException;
import java.io.Serializable;
import java.util.*;
import java.util.stream.Collectors;

public class CollectionPieces implements Serializable {
    private final Map<String, Piece> pieces;

    public CollectionPieces() {
        this.pieces = new HashMap<>();
    }

    public void ajouterPiece(Piece piece) throws PieceIntrouvableException {
        if (pieces.containsKey(piece.getId())) {
            throw new PieceIntrouvableException("Pièce avec l'ID " + piece.getId() + " existe déjà");
        }
        pieces.put(piece.getId(), piece);
    }

    public void supprimerPiece(String idPiece) throws PieceIntrouvableException {
        if (!pieces.containsKey(idPiece)) {
            throw new PieceIntrouvableException("Pièce avec l'ID " + idPiece + " introuvable");
        }
        pieces.remove(idPiece);
    }

    public Piece obtenirPiece(String idPiece) throws PieceIntrouvableException {
        Piece piece = pieces.get(idPiece);
        if (piece == null) {
            throw new PieceIntrouvableException("Pièce avec l'ID " + idPiece + " introuvable");
        }
        return piece;
    }

    public List<Piece> obtenirToutesLesPieces() {
        return new ArrayList<>(pieces.values());
    }

    public double obtenirConsommationTotale() {
        return pieces.values().stream()
                .mapToDouble(Piece::obtenirConsommationEnergieSimulee)
                .sum();
    }

    public List<Piece> obtenirPiecesParNom(String nom) {
        return pieces.values().stream()
                .filter(p -> p.getNom().toLowerCase().contains(nom.toLowerCase()))
                .collect(Collectors.toList());
    }
}
