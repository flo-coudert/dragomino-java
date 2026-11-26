package io.shodo.dragomino.domaine.partie;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;

import java.util.List;
import java.util.stream.IntStream;

import io.shodo.dragomino.domaine.common.Domino;
import io.shodo.dragomino.domaine.personne.Personne;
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
}
