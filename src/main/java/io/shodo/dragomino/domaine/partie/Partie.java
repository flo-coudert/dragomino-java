package io.shodo.dragomino.domaine.partie;

import io.shodo.dragomino.domaine.domino.BoiteDominos;
import io.shodo.dragomino.domaine.oeuf.BoiteOeufs;
import io.shodo.dragomino.domaine.personne.Personne;
import io.shodo.dragomino.domaine.plateau.Connexion;
import io.shodo.dragomino.domaine.plateau.Position;
import io.shodo.dragomino.domaine.riviere.Riviere;
import io.shodo.dragomino.domaine.common.Domino;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class Partie {

    private static final int NOMBRE_MINIMUM_DE_JOUEURS = 2;
    private static final int NOMBRE_MAXIMUM_DE_JOUEURS = 4;

    private static final int TAILLE_DE_LA_RIVIERE = 4;

    private final Map<Personne, Joueur> joueurs;
    private Joueur joueurCourant;
    private final BoiteOeufs boiteOeufs = new BoiteOeufs();
    private final BoiteDominos boiteDominos = new BoiteDominos();
    private final Riviere riviere = new Riviere();

    private Partie(Map<Personne, Joueur> joueurs) {
        this.joueurs = joueurs;
        this.riviere.remplirRiviere(boiteDominos.piocher(TAILLE_DE_LA_RIVIERE));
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

    public BoiteOeufs boiteOeufs() {
        return boiteOeufs;
    }

    public BoiteDominos boiteDominos() {
        return boiteDominos;
    }

    public Riviere riviere() {
        return riviere;
    }

    public List<Joueur> joueurs() {
        return List.copyOf(joueurs.values());
    }

    public void designerLePlusJeune(Personne personne) {
        Objects.requireNonNull(personne, "Le plus jeune joueur est obligatoire");
        if (joueurCourant != null) {
            throw new IllegalStateException("Le plus jeune joueur est déjà désigné");
        }
        joueurCourant = joueurDe(personne);
    }

    public Joueur joueurCourant() {
        if (joueurCourant == null) {
            throw new IllegalStateException("Le plus jeune joueur n'est pas encore désigné");
        }
        return joueurCourant;
    }

    /**
     * Le joueur courant prend un domino de la rivière et le pose sur son plateau. Rien ne change si la pose est
     * refusée. Chaque joueur ne prend qu'un domino par manche : quand le dernier a pris le sien, les dominos
     * restants de la rivière sont jetés.
     */
    public List<Connexion> choisirEtPoser(Domino domino, Position positionDuPremier, Position positionDuSecond) {
        var joueur = joueurCourant();
        if (!riviere.getDominos().contains(domino)) {
            throw new IllegalArgumentException("Le domino choisi n'est pas dans la rivière");
        }
        var connexions = joueur.plateau().poser(domino, positionDuPremier, positionDuSecond);
        riviere.choisirUnDomino(domino);
        if (TAILLE_DE_LA_RIVIERE - riviere.getDominos().size() >= joueurs.size()) {
            riviere.vider();
        }
        return connexions;
    }

    public Joueur passerAuJoueurSuivant() {
        var ordre = joueurs();
        var indexSuivant = (ordre.indexOf(joueurCourant()) + 1) % ordre.size();
        joueurCourant = ordre.get(indexSuivant);
        return joueurCourant;
    }

    public Joueur joueurDe(Personne personne) {
        var joueur = joueurs.get(personne);
        if (joueur == null) {
            throw new IllegalArgumentException("Personne inconnue dans cette partie : " + personne.nom());
        }
        return joueur;
    }
}
