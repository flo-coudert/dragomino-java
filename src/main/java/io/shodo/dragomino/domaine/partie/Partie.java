package io.shodo.dragomino.domaine.partie;

import io.shodo.dragomino.domaine.personne.Personne;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class Partie {

    private static final int NOMBRE_MINIMUM_DE_JOUEURS = 2;
    private static final int NOMBRE_MAXIMUM_DE_JOUEURS = 4;

    private final Map<Personne, Joueur> joueurs;

    private Partie(Map<Personne, Joueur> joueurs) {
        this.joueurs = joueurs;
    }

    public static Partie creer(List<Personne> personnes) {
        Objects.requireNonNull(personnes, "La liste des personnes est obligatoire");
        if (personnes.size() < NOMBRE_MINIMUM_DE_JOUEURS || personnes.size() > NOMBRE_MAXIMUM_DE_JOUEURS) {
            throw new IllegalArgumentException("Une partie se joue de %d à %d joueurs, reçu : %d"
                    .formatted(NOMBRE_MINIMUM_DE_JOUEURS, NOMBRE_MAXIMUM_DE_JOUEURS, personnes.size()));
        }
        var joueurs = new LinkedHashMap<Personne, Joueur>();
        for (var personne : personnes) {
            if (joueurs.putIfAbsent(personne, Joueur.pour(personne)) != null) {
                throw new IllegalArgumentException("Une personne ne peut participer qu'une fois : " + personne.nom());
            }
        }
        return new Partie(joueurs);
    }

    public List<Joueur> joueurs() {
        return List.copyOf(joueurs.values());
    }

    public Joueur joueurDe(Personne personne) {
        var joueur = joueurs.get(personne);
        if (joueur == null) {
            throw new IllegalArgumentException("Personne inconnue dans cette partie : " + personne.nom());
        }
        return joueur;
    }
}
