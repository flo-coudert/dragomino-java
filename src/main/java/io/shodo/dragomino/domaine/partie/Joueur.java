package io.shodo.dragomino.domaine.partie;

import io.shodo.dragomino.domaine.plateau.Plateau;
import io.shodo.dragomino.domaine.personne.Personne;

import java.util.Objects;

public class Joueur {

    private final Personne personne;
    private final Plateau plateau;

    private Joueur(Personne personne, Plateau plateau) {
        this.personne = personne;
        this.plateau = plateau;
    }

    public static Joueur pour(Personne personne) {
        Objects.requireNonNull(personne, "Un joueur est associé à une personne");
        return new Joueur(personne, new Plateau());
    }

    public Personne personne() {
        return personne;
    }

    public Plateau plateau() {
        return plateau;
    }
}
