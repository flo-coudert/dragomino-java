package io.shodo.dragomino.domaine.domino;

import static io.shodo.dragomino.domaine.common.Terrain.DESERT;
import static io.shodo.dragomino.domaine.common.Terrain.FORET;
import static io.shodo.dragomino.domaine.common.Terrain.NEIGE;
import static io.shodo.dragomino.domaine.common.Terrain.PRAIRIE;
import static io.shodo.dragomino.domaine.common.Terrain.ROCHER;
import static io.shodo.dragomino.domaine.common.Terrain.VOLCAN;

import io.shodo.dragomino.domaine.common.Domino;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.List;
import java.util.Random;

public class BoiteDominos {

    private static final List<Domino> DOMINOS = composer();

    private final Deque<Domino> restants;

    public BoiteDominos() {
        this(new Random());
    }

    BoiteDominos(Random tirage) {
        var melanges = new ArrayList<>(DOMINOS);
        Collections.shuffle(melanges, tirage);
        restants = new ArrayDeque<>(melanges);
    }

    public List<Domino> piocher(int nombre) {
        if (nombre < 0) {
            throw new IllegalArgumentException("Le nombre de dominos à piocher ne peut pas être négatif : " + nombre);
        }
        if (nombre > restants.size()) {
            throw new IllegalStateException(
                    "Il ne reste que %d dominos, impossible d'en piocher %d".formatted(restants.size(), nombre));
        }
        var pioches = new ArrayList<Domino>(nombre);
        for (int i = 0; i < nombre; i++) {
            pioches.add(restants.poll());
        }
        return List.copyOf(pioches);
    }

    public int restants() {
        return restants.size();
    }

    // Les 28 dominos du jeu, dans l'ordre numéroté de la planche (la boîte les mélange) officielle
    private static List<Domino> composer() {
        return List.of(
                new Domino(DESERT, VOLCAN),
                new Domino(DESERT, DESERT),
                new Domino(DESERT, ROCHER),
                new Domino(DESERT, VOLCAN),
                new Domino(NEIGE, NEIGE),
                new Domino(DESERT, FORET),
                new Domino(NEIGE, ROCHER),
                new Domino(NEIGE, VOLCAN),
                new Domino(DESERT, PRAIRIE),
                new Domino(DESERT, FORET),
                new Domino(NEIGE, ROCHER),
                new Domino(NEIGE, VOLCAN),
                new Domino(DESERT, PRAIRIE),
                new Domino(NEIGE, FORET),
                new Domino(PRAIRIE, ROCHER),
                new Domino(PRAIRIE, VOLCAN),
                new Domino(DESERT, PRAIRIE),
                new Domino(NEIGE, FORET),
                new Domino(PRAIRIE, ROCHER),
                new Domino(FORET, VOLCAN),
                new Domino(NEIGE, PRAIRIE),
                new Domino(PRAIRIE, FORET),
                new Domino(FORET, ROCHER),
                new Domino(FORET, VOLCAN),
                new Domino(NEIGE, PRAIRIE),
                new Domino(PRAIRIE, FORET),
                new Domino(FORET, ROCHER),
                new Domino(ROCHER, VOLCAN));
    }
}
