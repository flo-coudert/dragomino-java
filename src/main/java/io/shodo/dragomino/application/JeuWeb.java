package io.shodo.dragomino.application;

import io.shodo.dragomino.domaine.common.Domino;
import io.shodo.dragomino.domaine.partie.Joueur;
import io.shodo.dragomino.domaine.partie.Partie;
import io.shodo.dragomino.domaine.personne.Personne;
import io.shodo.dragomino.domaine.plateau.Plateau;
import io.shodo.dragomino.domaine.plateau.Position;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * La partie en cours telle que la voit la webapp : une seule partie, jouée sur un même écran.
 * Les règles restent dans le domaine, cette classe ne fait que suivre la phase (désignation du plus jeune, manche,
 * fin) et exposer l'état en JSON. Toutes les erreurs de règle remontent en {@link IllegalArgumentException}.
 */
final class JeuWeb {

    enum Phase {
        AUCUNE,
        PLUS_JEUNE,
        EN_COURS,
        TERMINEE
    }

    /** Une pose réussie, conservée pour pouvoir rejouer le plateau d'un joueur sur une copie. */
    private record Pose(Domino domino, Position premier, Position second) {}

    private static final int[][] VOISINS = {{0, 1}, {1, 0}, {0, -1}, {-1, 0}};

    private Partie partie;
    private boolean plusJeuneDesigne;
    private final List<List<Pose>> poses = new ArrayList<>();

    synchronized void demarrer(List<String> noms) {
        partie = Partie.creer(noms.stream().map(String::strip).map(Personne::new).toList());
        plusJeuneDesigne = false;
        poses.clear();
        partie.joueurs().forEach(joueur -> poses.add(new ArrayList<>()));
    }

    synchronized void reinitialiser() {
        partie = null;
        plusJeuneDesigne = false;
        poses.clear();
    }

    /** Désigne le plus jeune joueur par son numéro (à partir de 1), ce qui lance la manche. */
    synchronized void designerLePlusJeune(int numero) {
        if (phase() != Phase.PLUS_JEUNE) {
            throw new IllegalStateException("Le plus jeune joueur ne peut pas être désigné maintenant");
        }
        var joueurs = partie.joueurs();
        if (numero < 1 || numero > joueurs.size()) {
            throw new IllegalArgumentException("Joueur inconnu : " + numero);
        }
        partie.designerLePlusJeune(joueurs.get(numero - 1).personne());
        plusJeuneDesigne = true;
    }

    /**
     * Le joueur courant prend le domino de la rivière portant ce numéro (à partir de 1) et pose ses deux terrains.
     * Si la pose est refusée, rien ne change. Sinon la main passe au joueur suivant tant que la rivière n'est pas vide.
     */
    synchronized void jouer(int numeroDomino, Position premier, Position second) {
        if (phase() != Phase.EN_COURS) {
            throw new IllegalStateException("Aucune manche n'est en cours");
        }
        var riviere = List.copyOf(partie.riviere().getDominos());
        if (numeroDomino < 1 || numeroDomino > riviere.size()) {
            throw new IllegalArgumentException("Domino inconnu : " + numeroDomino);
        }
        var domino = riviere.get(numeroDomino - 1);
        var indice = partie.joueurs().indexOf(partie.joueurCourant());
        partie.choisirEtPoser(domino, premier, second);
        poses.get(indice).add(new Pose(domino, premier, second));
        if (!partie.riviere().getDominos().isEmpty()) {
            partie.passerAuJoueurSuivant();
        }
    }

    /**
     * Les poses que le domino de la rivière portant ce numéro (à partir de 1) peut faire sur le plateau du joueur
     * courant, en JSON. Les règles ne sont pas redites ici : chaque pose candidate est essayée sur une copie du
     * plateau, rejouée depuis le début, et seul ce que le domaine accepte est gardé.
     */
    synchronized String posesPossibles(int numeroDomino) {
        if (phase() != Phase.EN_COURS) {
            throw new IllegalStateException("Aucune manche n'est en cours");
        }
        var riviere = List.copyOf(partie.riviere().getDominos());
        if (numeroDomino < 1 || numeroDomino > riviere.size()) {
            throw new IllegalArgumentException("Domino inconnu : " + numeroDomino);
        }
        var domino = riviere.get(numeroDomino - 1);
        var indice = partie.joueurs().indexOf(partie.joueurCourant());
        var occupees = partie.joueurCourant().plateau().terrains().keySet();
        var lignes = occupees.stream().mapToInt(Position::ligne).summaryStatistics();
        var colonnes = occupees.stream().mapToInt(Position::colonne).summaryStatistics();
        var possibles = new ArrayList<String>();
        // Un domino doit toucher le plateau : sa première moitié est au plus à 1 case, la seconde à 2.
        for (int ligne = lignes.getMin() - 2; ligne <= lignes.getMax() + 2; ligne++) {
            for (int colonne = colonnes.getMin() - 2; colonne <= colonnes.getMax() + 2; colonne++) {
                var premier = new Position(ligne, colonne);
                for (var voisin : VOISINS) {
                    var second = new Position(ligne + voisin[0], colonne + voisin[1]);
                    if (!occupees.contains(premier) && !occupees.contains(second)
                            && estPosable(indice, domino, premier, second)) {
                        possibles.add("{\"ligne1\":%d,\"colonne1\":%d,\"ligne2\":%d,\"colonne2\":%d}".formatted(
                                premier.ligne(), premier.colonne(), second.ligne(), second.colonne()));
                    }
                }
            }
        }
        return "{\"poses\":[" + String.join(",", possibles) + "]}";
    }

    private boolean estPosable(int indiceJoueur, Domino domino, Position premier, Position second) {
        var copie = new Plateau();
        poses.get(indiceJoueur).forEach(pose -> copie.poser(pose.domino(), pose.premier(), pose.second()));
        try {
            copie.poser(domino, premier, second);
            return true;
        } catch (IllegalArgumentException | IllegalStateException e) {
            return false;
        }
    }

    synchronized Phase phase() {
        if (partie == null) {
            return Phase.AUCUNE;
        }
        if (!plusJeuneDesigne) {
            return Phase.PLUS_JEUNE;
        }
        return partie.riviere().getDominos().isEmpty() ? Phase.TERMINEE : Phase.EN_COURS;
    }

    /**
     * L'état complet en JSON. {@code courant} est l'indice (à partir de 0) du joueur dont c'est le tour. Ce champ et
     * la rivière n'existent qu'une fois le plus jeune désigné.
     */
    synchronized String etat() {
        var phase = phase();
        if (phase == Phase.AUCUNE) {
            return "{\"phase\":\"AUCUNE\"}";
        }
        var joueurs = partie.joueurs();
        var json = new StringBuilder("{\"phase\":").append(texte(phase.name()));
        json.append(",\"joueurs\":[")
                .append(joueurs.stream().map(JeuWeb::json).collect(Collectors.joining(",")))
                .append(']');
        if (plusJeuneDesigne) {
            json.append(",\"courant\":").append(joueurs.indexOf(partie.joueurCourant()));
            json.append(",\"riviere\":[")
                    .append(partie.riviere().getDominos().stream().map(JeuWeb::json).collect(Collectors.joining(",")))
                    .append(']');
        }
        return json.append('}').toString();
    }

    private static String json(Joueur joueur) {
        var cases = joueur.plateau().terrains().entrySet().stream()
                .map(entree -> "{\"ligne\":%d,\"colonne\":%d,\"terrain\":%s}".formatted(
                        entree.getKey().ligne(), entree.getKey().colonne(), texte(entree.getValue().name())))
                .collect(Collectors.joining(","));
        return "{\"nom\":%s,\"plateau\":[%s]}".formatted(texte(joueur.personne().nom()), cases);
    }

    private static String json(Domino domino) {
        return "{\"premier\":%s,\"second\":%s}".formatted(
                texte(domino.premier().name()), texte(domino.second().name()));
    }

    /** Une chaîne JSON, guillemets compris. */
    static String texte(String valeur) {
        var json = new StringBuilder("\"");
        for (var caractere : valeur.toCharArray()) {
            switch (caractere) {
                case '"' -> json.append("\\\"");
                case '\\' -> json.append("\\\\");
                case '\n' -> json.append("\\n");
                case '\r' -> json.append("\\r");
                case '\t' -> json.append("\\t");
                default -> {
                    if (caractere < 0x20) {
                        json.append("\\u%04x".formatted((int) caractere));
                    } else {
                        json.append(caractere);
                    }
                }
            }
        }
        return json.append('"').toString();
    }
}
