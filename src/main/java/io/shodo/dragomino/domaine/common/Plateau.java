package io.shodo.dragomino.domaine.common;

import java.util.List;

public class Plateau {

    private final List<Domino> dominos = List.of(Domino.DE_DEPART);

    public List<Domino> dominos() {
        return dominos;
    }
}
