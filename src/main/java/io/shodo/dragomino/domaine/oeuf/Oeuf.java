package io.shodo.dragomino.domaine.oeuf;

import io.shodo.dragomino.domaine.common.Terrain;

import java.util.Objects;

public record Oeuf(Terrain terrain, Contenu contenu) {

    public enum Contenu {
        VIDE, BEBE_DRAGON
    }

    public Oeuf {
        Objects.requireNonNull(terrain, "Un oeuf a un type de terrain");
        Objects.requireNonNull(contenu, "Un oeuf est vide ou contient un bébé dragon");
    }
}
