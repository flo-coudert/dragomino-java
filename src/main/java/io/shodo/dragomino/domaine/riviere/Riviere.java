package io.shodo.dragomino.domaine.riviere;

import io.shodo.dragomino.domaine.common.Domino;

import java.util.ArrayList;
import java.util.List;

public class Riviere {

    private static final int TAILLE = 4;

    private final List<Domino> dominos = new ArrayList<>();

    public List<Domino> getDominos() {
        return dominos;
    }

    public void remplirRiviere(List<Domino> dominos) {
        if (dominos.size() != TAILLE) {
            throw new IllegalArgumentException("La rivière doit contenir exactement " + TAILLE + " dominos");
        }
        this.dominos.clear();
        this.dominos.addAll(dominos);
    }

    public void vider() {
        dominos.clear();
    }

    public Domino choisirUnDomino(Domino domino) {
        if (dominos.isEmpty()) {
            throw new IllegalStateException("La rivière est vide");
        }
        if (!dominos.remove(domino)) {
            throw new IllegalArgumentException("Le domino choisi n'est pas dans la rivière");
        }
        return domino;
    }
}
