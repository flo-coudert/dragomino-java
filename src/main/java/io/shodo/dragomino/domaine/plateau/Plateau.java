package io.shodo.dragomino.domaine.plateau;

import io.shodo.dragomino.domaine.common.Domino;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class Plateau {

    private final List<Domino> dominos = new ArrayList<>(List.of(Domino.DE_DEPART));

    public List<Domino> dominos() {
        return Collections.unmodifiableList(dominos);
    }

    public void poser(Domino domino) {
        dominos.add(Objects.requireNonNull(domino, "Le domino à poser est obligatoire"));
    }
}
