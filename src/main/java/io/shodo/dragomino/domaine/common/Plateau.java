package io.shodo.dragomino.domaine.common;

import java.util.List;

public class Plateau {

    private final List<Tuile> tuiles = List.of(Tuile.DE_DEPART);

    public List<Tuile> tuiles() {
        return tuiles;
    }
}
