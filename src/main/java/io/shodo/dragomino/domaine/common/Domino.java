package io.shodo.dragomino.domaine.common;

import java.util.Objects;

public record Domino(Terrain premier, Terrain second) {

    public static final Domino DE_DEPART = new Domino(Terrain.DESERT, Terrain.NEIGE);

    public Domino {
        Objects.requireNonNull(premier, "Une domino doit avoir un premier paysage");
        Objects.requireNonNull(second, "Une domino doit avoir un second paysage");
    }
}
