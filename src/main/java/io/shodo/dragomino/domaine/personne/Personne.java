package io.shodo.dragomino.domaine.personne;

import java.util.Objects;

public record Personne(String nom) {

    public Personne {
        Objects.requireNonNull(nom, "Une personne doit avoir un nom");
        if (nom.isBlank()) {
            throw new IllegalArgumentException("Le nom d'une personne ne peut pas être vide");
        }
    }
}
