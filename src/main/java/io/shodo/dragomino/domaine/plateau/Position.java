package io.shodo.dragomino.domaine.plateau;

import java.util.List;

public record Position(int ligne, int colonne) {

    List<Position> voisines() {
        return List.of(
                new Position(ligne - 1, colonne),
                new Position(ligne + 1, colonne),
                new Position(ligne, colonne - 1),
                new Position(ligne, colonne + 1));
    }
}
