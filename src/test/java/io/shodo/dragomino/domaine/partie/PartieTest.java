package io.shodo.dragomino.domaine.partie;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static org.assertj.core.api.Assertions.assertThatIllegalStateException;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;

import java.util.List;
import java.util.stream.IntStream;

import io.shodo.dragomino.domaine.common.Domino;
import io.shodo.dragomino.domaine.common.Terrain;
import io.shodo.dragomino.domaine.personne.Personne;
import io.shodo.dragomino.domaine.plateau.Position;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class PartieTest {

    private static List<Personne> personnes(int nombre) {
        return IntStream.rangeClosed(1, nombre).mapToObj(i -> new Personne("Personne " + i)).toList();
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 1, 5})
    void une_partie_exige_entre_2_et_4_personnes(int nombre) {
        assertThatIllegalArgumentException().isThrownBy(() -> Partie.creer(personnes(nombre)));
    }

    @ParameterizedTest
    @ValueSource(ints = {2, 3, 4})
    void une_partie_accepte_de_2_a_4_personnes(int nombre) {
        assertThat(Partie.creer(personnes(nombre)).joueurs()).hasSize(nombre);
    }

    @Test
    void chaque_personne_devient_un_joueur_avec_son_propre_plateau_initial() {
        var alice = new Personne("Alice");
        var bob = new Personne("Bob");

        var partie = Partie.creer(List.of(alice, bob));

        assertThat(partie.joueurs()).extracting(Joueur::personne).containsExactly(alice, bob);
        assertThat(partie.joueurs()).allSatisfy(joueur -> assertThat(joueur.plateau().dominos())
                .containsExactly(Domino.DE_DEPART));
        assertThat(partie.joueurDe(alice).plateau()).isNotSameAs(partie.joueurDe(bob).plateau());
    }

    @Test
    void une_partie_possede_ses_oeufs() {
        var partie = Partie.creer(personnes(2));

        assertThat(partie.boiteOeufs().piocherUnOeuf(Terrain.VOLCAN).terrain()).isEqualTo(Terrain.VOLCAN);
    }

    @Test
    void deux_parties_ne_partagent_pas_leurs_oeufs() {
        var premiere = Partie.creer(personnes(2));
        var seconde = Partie.creer(personnes(2));

        assertThat(premiere.boiteOeufs()).isNotSameAs(seconde.boiteOeufs());
        IntStream.range(0, 9).forEach(i -> premiere.boiteOeufs().piocherUnOeuf(Terrain.VOLCAN));
        assertThatIllegalStateException().isThrownBy(() -> premiere.boiteOeufs().piocherUnOeuf(Terrain.VOLCAN));
        assertThat(seconde.boiteOeufs().piocherUnOeuf(Terrain.VOLCAN).terrain()).isEqualTo(Terrain.VOLCAN);
    }

    @Test
    void la_riviere_est_remplie_de_4_dominos_au_depart() {
        var partie = Partie.creer(personnes(2));

        assertThat(partie.riviere().getDominos()).hasSize(4);
        assertThat(partie.boiteDominos().restants()).isEqualTo(24);
    }

    @Test
    void deux_parties_ne_partagent_pas_leur_riviere() {
        var premiere = Partie.creer(personnes(2));
        var seconde = Partie.creer(personnes(2));

        assertThat(premiere.riviere()).isNotSameAs(seconde.riviere());
    }

    @Test
    void une_personne_ne_peut_pas_apparaitre_deux_fois() {
        var alice = new Personne("Alice");

        assertThatIllegalArgumentException().isThrownBy(() -> Partie.creer(List.of(alice, alice)));
    }

    @Test
    void le_joueur_d_une_personne_inconnue_est_refuse() {
        var partie = Partie.creer(personnes(2));

        assertThatIllegalArgumentException().isThrownBy(() -> partie.joueurDe(new Personne("Intrus")));
    }

    @Test
    void une_liste_de_personnes_nulle_est_refusee() {
        assertThatNullPointerException().isThrownBy(() -> Partie.creer(null));
    }

    @Test
    void avant_la_designation_du_plus_jeune_il_n_y_a_pas_de_joueur_courant() {
        var partie = Partie.creer(personnes(3));

        assertThatIllegalStateException().isThrownBy(partie::joueurCourant);
        assertThatIllegalStateException().isThrownBy(partie::passerAuJoueurSuivant);
    }

    @Test
    void le_plus_jeune_joueur_designe_commence() {
        var partie = Partie.creer(personnes(3));
        var chloe = personnes(3).get(2);

        partie.designerLePlusJeune(chloe);

        assertThat(partie.joueurCourant().personne()).isEqualTo(chloe);
    }

    @Test
    void les_tours_s_enchainent_dans_l_ordre_de_declaration_a_partir_du_plus_jeune() {
        var personnes = personnes(3);
        var partie = Partie.creer(personnes);
        partie.designerLePlusJeune(personnes.get(1));

        assertThat(partie.passerAuJoueurSuivant().personne()).isEqualTo(personnes.get(2));
        assertThat(partie.passerAuJoueurSuivant().personne()).isEqualTo(personnes.get(0));
        assertThat(partie.passerAuJoueurSuivant().personne()).isEqualTo(personnes.get(1));
        assertThat(partie.joueurCourant().personne()).isEqualTo(personnes.get(1));
    }

    @Test
    void designer_une_personne_inconnue_est_refuse() {
        var partie = Partie.creer(personnes(2));

        assertThatIllegalArgumentException().isThrownBy(() -> partie.designerLePlusJeune(new Personne("Inconnue")));
    }

    @Test
    void le_plus_jeune_ne_peut_etre_designe_qu_une_fois() {
        var personnes = personnes(2);
        var partie = Partie.creer(personnes);
        partie.designerLePlusJeune(personnes.get(0));

        assertThatIllegalStateException().isThrownBy(() -> partie.designerLePlusJeune(personnes.get(1)));
    }

    @Test
    void choisir_et_poser_retire_le_domino_de_la_riviere_et_le_pose_sur_le_plateau_du_joueur_courant() {
        var personnes = personnes(2);
        var partie = Partie.creer(personnes);
        partie.designerLePlusJeune(personnes.get(1));
        var choisi = partie.riviere().getDominos().get(2);

        partie.choisirEtPoser(choisi, new Position(1, 0), new Position(1, 1));

        assertThat(partie.riviere().getDominos()).hasSize(3).doesNotContain(choisi);
        assertThat(partie.joueurCourant().plateau().dominos()).containsExactly(Domino.DE_DEPART, choisi);
        assertThat(partie.joueurDe(personnes.get(0)).plateau().dominos()).containsExactly(Domino.DE_DEPART);
    }

    @Test
    void choisir_un_domino_hors_de_la_riviere_est_refuse_sans_toucher_au_plateau() {
        var personnes = personnes(2);
        var partie = Partie.creer(personnes);
        partie.designerLePlusJeune(personnes.get(0));
        var horsRiviere = new Domino(Terrain.VOLCAN, Terrain.NEIGE);

        assertThatIllegalArgumentException()
                .isThrownBy(() -> partie.choisirEtPoser(horsRiviere, new Position(1, 0), new Position(1, 1)));
        assertThat(partie.joueurCourant().plateau().dominos()).containsExactly(Domino.DE_DEPART);
        assertThat(partie.riviere().getDominos()).hasSize(4);
    }

    @Test
    void une_pose_refusee_laisse_le_domino_dans_la_riviere() {
        var personnes = personnes(2);
        var partie = Partie.creer(personnes);
        partie.designerLePlusJeune(personnes.get(0));
        var choisi = partie.riviere().getDominos().get(0);

        assertThatIllegalArgumentException()
                .isThrownBy(() -> partie.choisirEtPoser(choisi, new Position(0, 0), new Position(0, 1)));
        assertThat(partie.riviere().getDominos()).hasSize(4).contains(choisi);
        assertThat(partie.joueurCourant().plateau().dominos()).containsExactly(Domino.DE_DEPART);
    }

    @Test
    void choisir_et_poser_avant_la_designation_du_plus_jeune_est_refuse() {
        var partie = Partie.creer(personnes(2));
        var choisi = partie.riviere().getDominos().get(0);

        assertThatIllegalStateException()
                .isThrownBy(() -> partie.choisirEtPoser(choisi, new Position(1, 0), new Position(1, 1)));
    }

    private static void jouerLeTourDuJoueurCourant(Partie partie) {
        var domino = partie.riviere().getDominos().get(0);
        var ligne = partie.joueurCourant().plateau().dominos().size();
        partie.choisirEtPoser(domino, new Position(ligne, 0), new Position(ligne, 1));
    }

    @ParameterizedTest
    @ValueSource(ints = {2, 3, 4})
    void la_riviere_garde_ses_dominos_tant_que_tous_les_joueurs_n_ont_pas_pris_le_leur(int nombreDeJoueurs) {
        var personnes = personnes(nombreDeJoueurs);
        var partie = Partie.creer(personnes);
        partie.designerLePlusJeune(personnes.get(0));

        for (int i = 1; i < nombreDeJoueurs; i++) {
            jouerLeTourDuJoueurCourant(partie);
            partie.passerAuJoueurSuivant();
            assertThat(partie.riviere().getDominos()).hasSize(4 - i);
        }
    }

    @ParameterizedTest
    @ValueSource(ints = {2, 3, 4})
    void quand_le_dernier_joueur_a_pris_son_domino_la_riviere_est_videe(int nombreDeJoueurs) {
        var personnes = personnes(nombreDeJoueurs);
        var partie = Partie.creer(personnes);
        partie.designerLePlusJeune(personnes.get(0));

        for (int i = 0; i < nombreDeJoueurs; i++) {
            jouerLeTourDuJoueurCourant(partie);
            partie.passerAuJoueurSuivant();
        }

        assertThat(partie.riviere().getDominos()).isEmpty();
        assertThat(partie.joueurs()).allSatisfy(joueur -> assertThat(joueur.plateau().dominos()).hasSize(2));
    }

    @Test
    void les_dominos_jetes_ne_retournent_ni_dans_la_riviere_ni_dans_la_boite() {
        var personnes = personnes(2);
        var partie = Partie.creer(personnes);
        partie.designerLePlusJeune(personnes.get(0));
        var dominosDeLaRiviere = List.copyOf(partie.riviere().getDominos());

        jouerLeTourDuJoueurCourant(partie);
        partie.passerAuJoueurSuivant();
        jouerLeTourDuJoueurCourant(partie);

        var jetes = dominosDeLaRiviere.subList(2, 4);
        assertThat(partie.riviere().getDominos()).doesNotContainAnyElementsOf(jetes);
        assertThat(partie.boiteDominos().restants()).isEqualTo(24);
        assertThat(partie.joueurs()).allSatisfy(joueur -> assertThat(joueur.plateau().dominos())
                .doesNotContainAnyElementsOf(jetes));
    }

    @Test
    void on_ne_peut_plus_prendre_de_domino_une_fois_la_manche_terminee() {
        var personnes = personnes(2);
        var partie = Partie.creer(personnes);
        partie.designerLePlusJeune(personnes.get(0));
        var restant = partie.riviere().getDominos().get(3);
        jouerLeTourDuJoueurCourant(partie);
        partie.passerAuJoueurSuivant();
        jouerLeTourDuJoueurCourant(partie);
        partie.passerAuJoueurSuivant();

        assertThatIllegalArgumentException()
                .isThrownBy(() -> partie.choisirEtPoser(restant, new Position(2, 0), new Position(2, 1)));
    }
}
