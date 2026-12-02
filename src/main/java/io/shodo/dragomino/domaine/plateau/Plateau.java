package io.shodo.dragomino.domaine.plateau;

import io.shodo.dragomino.domaine.common.Domino;
import io.shodo.dragomino.domaine.common.Terrain;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

public class Plateau {

    private final List<Domino> dominos = new ArrayList<>();
    private final Map<Position, Terrain> grille = new HashMap<>();

    public Plateau() {
        dominos.add(Domino.DE_DEPART);
        grille.put(new Position(0, 0), Domino.DE_DEPART.premier());
        grille.put(new Position(0, 1), Domino.DE_DEPART.second());
    }

    public List<Domino> dominos() {
        return Collections.unmodifiableList(dominos);
    }

    public Map<Position, Terrain> terrains() {
        return Collections.unmodifiableMap(grille);
    }

    public Optional<Terrain> terrainEn(Position position) {
        return Optional.ofNullable(grille.get(position));
    }

    public List<Connexion> poser(Domino domino, Position positionDuPremier, Position positionDuSecond) {
        Objects.requireNonNull(domino, "Le domino à poser est obligatoire");
        Objects.requireNonNull(positionDuPremier, "La position du premier terrain est obligatoire");
        Objects.requireNonNull(positionDuSecond, "La position du second terrain est obligatoire");
        if (!positionDuPremier.voisines().contains(positionDuSecond)) {
            throw new IllegalArgumentException("Les deux terrains d'un domino doivent être sur des cases côte à côte");
        }
        if (estOccupee(positionDuPremier) || estOccupee(positionDuSecond)) {
            throw new IllegalArgumentException("Un domino ne peut pas être posé sur une case occupée");
        }
        if (!estColleAuPlateau(positionDuPremier) && !estColleAuPlateau(positionDuSecond)) {
            throw new IllegalArgumentException("Un domino doit être collé à un terrain du plateau");
        }
        var connexions = new ArrayList<Connexion>();
        connexions.addAll(connexionsDe(domino.premier(), positionDuPremier));
        connexions.addAll(connexionsDe(domino.second(), positionDuSecond));
        dominos.add(domino);
        grille.put(positionDuPremier, domino.premier());
        grille.put(positionDuSecond, domino.second());
        return connexions;
    }

    private List<Connexion> connexionsDe(Terrain terrain, Position position) {
        return position.voisines().stream()
                .filter(voisine -> terrainEn(voisine).filter(terrain::equals).isPresent())
                .map(voisine -> new Connexion(terrain))
                .toList();
    }

    private boolean estOccupee(Position position) {
        return grille.containsKey(position);
    }

    private boolean estColleAuPlateau(Position position) {
        return position.voisines().stream().anyMatch(this::estOccupee);
    }
}
