package io.shodo.dragomino.domaine.oeuf;

import io.shodo.dragomino.domaine.common.Terrain;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;
import java.util.Random;

public class BoiteOeufs {

    private static final int BEBES_DRAGONS_PAR_TERRAIN = 7;

    private final Map<Terrain, Deque<Oeuf>> oeufsRestants = new EnumMap<>(Terrain.class);

    public BoiteOeufs() {
        this(new Random());
    }

    BoiteOeufs(Random tirage) {
        for (var terrain : Terrain.values()) {
            oeufsRestants.put(terrain, melanger(terrain, tirage));
        }
    }

    public Oeuf piocherUnOeuf(Terrain terrain) {
        Objects.requireNonNull(terrain, "Le terrain de l'oeuf à piocher est obligatoire");
        var oeuf = oeufsRestants.get(terrain).poll();
        if (oeuf == null) {
            throw new IllegalStateException("Il ne reste plus d'oeuf pour le terrain " + terrain);
        }
        return oeuf;
    }

    private static Deque<Oeuf> melanger(Terrain terrain, Random tirage) {
        var oeufs = new ArrayList<Oeuf>();
        for (int i = 0; i < nombreDOeufs(terrain); i++) {
            var contenu = i < BEBES_DRAGONS_PAR_TERRAIN ? Oeuf.Contenu.BEBE_DRAGON : Oeuf.Contenu.VIDE;
            oeufs.add(new Oeuf(terrain, contenu));
        }
        Collections.shuffle(oeufs, tirage);
        return new ArrayDeque<>(oeufs);
    }

    private static int nombreDOeufs(Terrain terrain) {
        return switch (terrain) {
            case VOLCAN -> 9;
            case ROCHER -> 10;
            case FORET -> 11;
            case PRAIRIE -> 12;
            case NEIGE -> 13;
            case DESERT -> 14;
        };
    }
}
