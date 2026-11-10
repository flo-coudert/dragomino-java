package io.shodo.dragomino.domaine.common;

import java.util.Objects;

public record Tuile(Paysage premier, Paysage second) {

    public static final Tuile DE_DEPART = new Tuile(Paysage.DESERT, Paysage.VOLCAN);

    public Tuile {
        Objects.requireNonNull(premier, "Une tuile doit avoir un premier paysage");
        Objects.requireNonNull(second, "Une tuile doit avoir un second paysage");
    }
}
