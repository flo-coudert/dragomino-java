package io.shodo.dragomino.application;

import io.shodo.dragomino.domaine.partie.Joueur;
import io.shodo.dragomino.domaine.partie.Partie;
import io.shodo.dragomino.domaine.personne.Personne;
import io.shodo.dragomino.domaine.common.Domino;
import io.shodo.dragomino.domaine.plateau.Plateau;
import io.shodo.dragomino.domaine.plateau.Position;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class Dragomino {

    private static final Logger LOGGER = LoggerFactory.getLogger(Dragomino.class);
    private static final int NOMBRE_MINIMUM_DE_JOUEURS = 2;
    private static final int NOMBRE_MAXIMUM_DE_JOUEURS = 4;
    private static final int LARGEUR_CASE = 3;
    private static final String USAGE =
            "Usage : Dragomino [<nom> <nom> [<nom>] [<nom>]]"
                    + "\n(sans argument, les noms sont demandés un par un)";

    private Dragomino() {}

    static void main(String[] args) {
        try {
            var entree = new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8));
            var noms = args.length > 0 ? args : saisirNoms(entree, System.out).toArray(String[]::new);
            var partie = initialiser(noms);
            demanderLePlusJeune(entree, System.out, partie);
            LOGGER.info("{}", resume(partie));
            jouerLaManche(entree, System.out, partie);
        } catch (IllegalArgumentException e) {
            LOGGER.error("Erreur : {}", e.getMessage());
            LOGGER.error(USAGE);
            System.exit(1);
        } catch (IOException e) {
            LOGGER.error("Erreur de lecture de la saisie : {}", e.getMessage());
            System.exit(1);
        }
    }

    static Partie initialiser(String... noms) {
        return Partie.creer(Arrays.stream(noms).map(Personne::new).toList());
    }

    /**
     * Demande les noms un par un. Une ligne vide termine la saisie une fois le minimum atteint ;
     * elle est refusée avant. La saisie s'arrête seule au maximum, ou à la fin du flux.
     */
    static List<String> saisirNoms(BufferedReader entree, PrintStream sortie) throws IOException {
        var noms = new ArrayList<String>();
        while (noms.size() < NOMBRE_MAXIMUM_DE_JOUEURS) {
            var minimumAtteint = noms.size() >= NOMBRE_MINIMUM_DE_JOUEURS;
            sortie.printf("Nom du joueur %d%s : ", noms.size() + 1, minimumAtteint ? " (vide pour terminer)" : "");
            sortie.flush();
            var ligne = entree.readLine();
            if (ligne == null) {
                break;
            }
            var nom = ligne.strip();
            if (!nom.isEmpty()) {
                noms.add(nom);
            } else if (minimumAtteint) {
                break;
            } else {
                sortie.printf("Un nom est requis (%d joueurs minimum).%n", NOMBRE_MINIMUM_DE_JOUEURS);
            }
        }
        return noms;
    }

    /** Propose les joueurs numérotés et demande le numéro du plus jeune, jusqu'à obtenir un choix valide. */
    static void demanderLePlusJeune(BufferedReader entree, PrintStream sortie, Partie partie) throws IOException {
        var joueurs = partie.joueurs();
        sortie.println("Qui est le plus jeune joueur ?");
        for (int i = 0; i < joueurs.size(); i++) {
            sortie.printf("%d. %s%n", i + 1, joueurs.get(i).personne().nom());
        }
        while (true) {
            sortie.printf("Numéro du plus jeune joueur (1-%d) : ", joueurs.size());
            sortie.flush();
            var ligne = entree.readLine();
            if (ligne == null) {
                throw new IllegalArgumentException("Le plus jeune joueur n'a pas été désigné");
            }
            var choix = ligne.strip();
            try {
                var numero = Integer.parseInt(choix);
                if (numero >= 1 && numero <= joueurs.size()) {
                    partie.designerLePlusJeune(joueurs.get(numero - 1).personne());
                    return;
                }
            } catch (NumberFormatException e) {
                // traité comme un choix invalide ci-dessous
            }
            sortie.printf("Choix invalide : %s%n", choix);
        }
    }

    /** Enchaîne les tours, dans l'ordre de déclaration à partir du plus jeune, jusqu'à épuisement de la rivière. */
    static void jouerLaManche(BufferedReader entree, PrintStream sortie, Partie partie) throws IOException {
        while (!partie.riviere().getDominos().isEmpty()) {
            jouerUnTour(entree, sortie, partie);
            if (!partie.riviere().getDominos().isEmpty()) {
                partie.passerAuJoueurSuivant();
            }
        }
    }

    /**
     * Le joueur courant choisit un domino de la rivière (par son numéro), puis indique où poser ses deux terrains
     * (ligne et colonne de chacun). Le choix du domino est conservé tant que la pose est refusée.
     */
    static void jouerUnTour(BufferedReader entree, PrintStream sortie, Partie partie) throws IOException {
        var joueur = partie.joueurCourant();
        var riviere = List.copyOf(partie.riviere().getDominos());
        sortie.printf("Tour de %s.%n", joueur.personne().nom());
        afficherPlateau(sortie, joueur, "début");
        sortie.println("Dominos de la rivière :");
        for (int i = 0; i < riviere.size(); i++) {
            sortie.printf("%d. %s%n", i + 1, decrire(riviere.get(i)));
        }
        var choisi = riviere.get(lireNumero(entree, sortie, "Numéro du domino à prendre", riviere.size()) - 1);
        sortie.printf("Domino choisi : %s%n", decrire(choisi));
        while (true) {
            var premier = lirePosition(entree, sortie, "Position du premier terrain " + choisi.premier());
            var second = lirePosition(entree, sortie, "Position du second terrain " + choisi.second());
            try {
                partie.choisirEtPoser(choisi, premier, second);
                afficherPlateau(sortie, joueur, "fin");
                return;
            } catch (IllegalArgumentException e) {
                sortie.printf("Pose refusée : %s%n", e.getMessage());
            }
        }
    }

    private static void afficherPlateau(PrintStream sortie, Joueur joueur, String moment) {
        sortie.printf("Plateau de %s (%s du tour) :%n%s%n", joueur.personne().nom(), moment,
                dessiner(joueur.plateau()));
    }

    /**
     * Une ligne par rangée du plateau, chaque case notée par les 3 premières lettres de son terrain.
     * Les numéros de colonnes sont en en-tête et les numéros de lignes en début de rangée : ce sont ceux à saisir
     * pour poser un terrain.
     */
    static String dessiner(Plateau plateau) {
        var terrains = plateau.terrains();
        var lignes = terrains.keySet().stream().mapToInt(Position::ligne).summaryStatistics();
        var colonnes = terrains.keySet().stream().mapToInt(Position::colonne).summaryStatistics();
        var largeurNumeroDeLigne = IntStream.rangeClosed(lignes.getMin(), lignes.getMax())
                .map(ligne -> String.valueOf(ligne).length())
                .max()
                .orElse(1);
        var entete = " ".repeat(largeurNumeroDeLigne) + " "
                + IntStream.rangeClosed(colonnes.getMin(), colonnes.getMax())
                        .mapToObj(colonne -> centrer(String.valueOf(colonne)))
                        .collect(Collectors.joining(" "));
        var rangees = IntStream.rangeClosed(lignes.getMin(), lignes.getMax())
                .mapToObj(ligne -> ("%" + largeurNumeroDeLigne + "s ").formatted(ligne)
                        + IntStream.rangeClosed(colonnes.getMin(), colonnes.getMax())
                                .mapToObj(colonne -> Optional.ofNullable(terrains.get(new Position(ligne, colonne)))
                                        .map(terrain -> terrain.name().substring(0, LARGEUR_CASE))
                                        .orElse("···"))
                                .collect(Collectors.joining(" ")));
        return Stream.concat(Stream.of(entete.stripTrailing()), rangees).collect(Collectors.joining("\n"));
    }

    /** Centre le texte dans la largeur d'une case, pour l'aligner avec les terrains en dessous. */
    private static String centrer(String texte) {
        var gauche = Math.max(0, (LARGEUR_CASE - texte.length()) / 2);
        return ("%-" + LARGEUR_CASE + "s").formatted(" ".repeat(gauche) + texte);
    }

    private static int lireNumero(BufferedReader entree, PrintStream sortie, String question, int maximum)
            throws IOException {
        while (true) {
            var choix = lireLigne(entree, sortie, "%s (1-%d) : ".formatted(question, maximum));
            try {
                var numero = Integer.parseInt(choix);
                if (numero >= 1 && numero <= maximum) {
                    return numero;
                }
            } catch (NumberFormatException e) {
                // traité comme un choix invalide ci-dessous
            }
            sortie.printf("Choix invalide : %s%n", choix);
        }
    }

    private static Position lirePosition(BufferedReader entree, PrintStream sortie, String question)
            throws IOException {
        while (true) {
            var saisie = lireLigne(entree, sortie, question + " (ligne colonne) : ");
            var morceaux = saisie.split("\\s+");
            try {
                if (morceaux.length == 2) {
                    return new Position(Integer.parseInt(morceaux[0]), Integer.parseInt(morceaux[1]));
                }
            } catch (NumberFormatException e) {
                // traité comme une position invalide ci-dessous
            }
            sortie.printf("Position invalide : %s%n", saisie);
        }
    }

    private static String lireLigne(BufferedReader entree, PrintStream sortie, String invite) throws IOException {
        sortie.print(invite);
        sortie.flush();
        var ligne = entree.readLine();
        if (ligne == null) {
            throw new IllegalArgumentException("Fin de la saisie avant la fin du tour");
        }
        return ligne.strip();
    }

    static String resume(Partie partie) {
        var joueurs = partie.joueurs();
        var lignes = joueurs.stream().map(Dragomino::decrire).collect(Collectors.joining("\n"));
        var riviere = partie.riviere().getDominos().stream().map(Dragomino::decrire).collect(Collectors.joining(", "));
        var ordre = ordreDesTours(partie);
        return "Partie initialisée avec %d joueurs :\n%s\nRivière : %s\nPremier joueur : %s\nOrdre des tours : %s"
                .formatted(joueurs.size(), lignes, riviere, partie.joueurCourant().personne().nom(), ordre);
    }

    private static String ordreDesTours(Partie partie) {
        var joueurs = partie.joueurs();
        var depart = joueurs.indexOf(partie.joueurCourant());
        return IntStream.range(0, joueurs.size())
                .mapToObj(i -> joueurs.get((depart + i) % joueurs.size()).personne().nom())
                .collect(Collectors.joining(", "));
    }

    private static String decrire(Joueur joueur) {
        var dominos = joueur.plateau().dominos().stream().map(Dragomino::decrire).collect(Collectors.joining(", "));
        return "- %s : %s".formatted(joueur.personne().nom(), dominos);
    }

    private static String decrire(Domino domino) {
        return domino.premier() + "/" + domino.second();
    }
}
