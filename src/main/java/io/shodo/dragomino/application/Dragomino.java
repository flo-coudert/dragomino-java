package io.shodo.dragomino.application;

import io.shodo.dragomino.domaine.partie.Joueur;
import io.shodo.dragomino.domaine.partie.Partie;
import io.shodo.dragomino.domaine.personne.Personne;
import io.shodo.dragomino.domaine.common.Domino;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class Dragomino {

    private static final Logger LOGGER = LoggerFactory.getLogger(Dragomino.class);
    private static final int NOMBRE_MINIMUM_DE_JOUEURS = 2;
    private static final int NOMBRE_MAXIMUM_DE_JOUEURS = 4;
    private static final String USAGE =
            "Usage : Dragomino [<nom> <nom> [<nom>] [<nom>]]"
                    + "\n(sans argument, les noms sont demandés un par un)";

    private Dragomino() {}

    static void main(String[] args) {
        try {
            var noms = args.length > 0 ? args : saisirNoms();
            LOGGER.info("{}", resume(initialiser(noms)));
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

    private static String[] saisirNoms() throws IOException {
        var lecteur = new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8));
        return saisirNoms(lecteur, System.out).toArray(String[]::new);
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

    static String resume(Partie partie) {
        var joueurs = partie.joueurs();
        var lignes = joueurs.stream().map(Dragomino::decrire).collect(Collectors.joining("\n"));
        return "Partie initialisée avec %d joueurs :\n%s".formatted(joueurs.size(), lignes);
    }

    private static String decrire(Joueur joueur) {
        var dominos = joueur.plateau().dominos().stream().map(Dragomino::decrire).collect(Collectors.joining(", "));
        return "- %s : %s".formatted(joueur.personne().nom(), dominos);
    }

    private static String decrire(Domino domino) {
        return domino.premier() + "/" + domino.second();
    }
}
