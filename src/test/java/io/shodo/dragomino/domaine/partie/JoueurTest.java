package io.shodo.dragomino.domaine.partie;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;

import io.shodo.dragomino.domaine.common.Domino;
import io.shodo.dragomino.domaine.personne.Personne;
import org.junit.jupiter.api.Test;

class JoueurTest {

    @Test
    void un_joueur_est_associe_a_une_personne() {
        var alice = new Personne("Alice");

        assertThat(Joueur.pour(alice).personne()).isEqualTo(alice);
    }

    @Test
    void un_joueur_demarre_avec_un_plateau_initial() {
        assertThat(Joueur.pour(new Personne("Alice")).plateau().dominos()).containsExactly(Domino.DE_DEPART);
    }

    @Test
    void deux_joueurs_ne_partagent_pas_leur_plateau() {
        var premier = Joueur.pour(new Personne("Alice"));
        var second = Joueur.pour(new Personne("Bob"));

        assertThat(premier.plateau()).isNotSameAs(second.plateau());
    }

    @Test
    void un_joueur_sans_personne_est_refuse() {
        assertThatNullPointerException().isThrownBy(() -> Joueur.pour(null));
    }
}
